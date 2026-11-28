package com.mathadventure.app.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

fun interface OutboxSyncScheduler {
    fun scheduleIfConfigured()
}

class WorkManagerOutboxSyncScheduler(
    context: Context,
    private val gateway: OutboxDeliveryGateway,
) : OutboxSyncScheduler {
    private val appContext = context.applicationContext

    override fun scheduleIfConfigured() {
        if (!gateway.isConfigured) return
        val request = OneTimeWorkRequestBuilder<OutboxSyncWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build(),
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(appContext).enqueueUniqueWork(
            UNIQUE_WORK_NAME,
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            request,
        )
    }

    companion object {
        const val UNIQUE_WORK_NAME = "math-adventure-outbox-sync"
    }
}
