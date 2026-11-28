package com.mathadventure.app.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.mathadventure.app.MathAdventureApplication
import com.mathadventure.app.data.progress.RetryDisposition
import kotlinx.coroutines.CancellationException

/**
 * Delivers a leased batch. Delivery is at-least-once; the remote endpoint must enforce
 * idempotency using the stable idempotencyKey contained in every event.
 */
class OutboxSyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as? MathAdventureApplication ?: return Result.failure()
        val container = app.container
        val gateway = container.outboxDeliveryGateway
        if (!gateway.isConfigured) return Result.success() // Keep pending rows; do not spin while backend is absent.

        val owner = id.toString()
        val outbox = container.outboxRepository
        var totalProcessed = 0

        while (totalProcessed < MAX_EVENTS_PER_RUN) {
            val events = try {
                outbox.claimBatch(owner, limit = BATCH_SIZE)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                return Result.retry()
            }

            if (events.isEmpty()) {
                return if (outbox.hasUndeliveredEvents()) Result.retry() else Result.success()
            }

            var retryRequired = false
            for (event in events) {
                if (isStopped) return Result.retry() // Lease expires and is reclaimable after interruption.
                val outcome = try {
                    gateway.deliver(event)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    OutboxDeliveryOutcome.RetryableFailure(
                        code = "TRANSPORT_EXCEPTION",
                        safeMessage = "ارتباط با سرور ناموفق بود.",
                    )
                }

                when (outcome) {
                    OutboxDeliveryOutcome.Delivered -> {
                        outbox.markDelivered(event.eventId, owner)
                    }
                    is OutboxDeliveryOutcome.RetryableFailure -> {
                        val disposition = outbox.markRetryableFailure(
                            eventId = event.eventId,
                            leaseOwner = owner,
                            errorCode = outcome.code,
                            errorMessage = outcome.safeMessage,
                        )
                        if (disposition == RetryDisposition.RETRY) {
                            retryRequired = true
                        }
                    }
                    is OutboxDeliveryOutcome.PermanentFailure -> {
                        outbox.markPermanentFailure(
                            eventId = event.eventId,
                            leaseOwner = owner,
                            errorCode = outcome.code,
                            errorMessage = outcome.safeMessage,
                        )
                    }
                }
                totalProcessed += 1
            }

            if (retryRequired) return Result.retry()
        }

        // More rows remain than the per-run safety bound; continue with WorkManager backoff.
        return if (outbox.hasUndeliveredEvents()) Result.retry() else Result.success()
    }

    companion object {
        const val BATCH_SIZE = 20
        const val MAX_EVENTS_PER_RUN = 100
    }
}
