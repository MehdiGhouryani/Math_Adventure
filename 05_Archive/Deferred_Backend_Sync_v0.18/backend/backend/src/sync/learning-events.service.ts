import { Injectable } from '@nestjs/common';
import type { PoolClient } from 'pg';
import { DatabaseService } from '../database/database.service.js';
import {
  classifyConflict,
  eventFingerprint,
  validateAttemptPayload,
  type LearningEventInput,
} from './event-policy.mjs';

export interface EventResult {
  eventId: string;
  status: 'accepted' | 'duplicate' | 'rejected';
  reason?: string;
}

export interface BatchResult {
  results: EventResult[];
  acceptedCount: number;
  duplicateCount: number;
  rejectedCount: number;
}

interface ExistingEventRow {
  event_id: string;
  parent_id: string;
  child_id: string;
  idempotency_key: string;
  payload_sha256: string;
}

@Injectable()
export class LearningEventsService {
  constructor(private readonly database: DatabaseService) {}

  async ingestBatch(parentId: string, events: LearningEventInput[]): Promise<BatchResult> {
    const results = await this.database.transaction(async (client) => {
      const output: EventResult[] = [];
      const ownership = new Map<string, boolean>();
      for (const event of events) {
        const childId = event.childId.toLowerCase();
        let ownsChild = ownership.get(childId);
        if (ownsChild === undefined) {
          const child = await client.query(
            `SELECT child_id FROM child_profiles
             WHERE child_id = $1::uuid AND parent_id = $2::uuid AND deleted_at IS NULL
             FOR SHARE`,
            [childId, parentId],
          );
          ownsChild = child.rowCount === 1;
          ownership.set(childId, ownsChild);
        }
        if (!ownsChild) {
          output.push({ eventId: event.eventId, status: 'rejected', reason: 'child_not_owned' });
          continue;
        }

        if (event.eventType === 'attempt.recorded') {
          const payloadError = validateAttemptPayload(event.payload, event.idempotencyKey);
          if (payloadError) {
            output.push({ eventId: event.eventId, status: 'rejected', reason: payloadError });
            continue;
          }
        }

        const fingerprint = eventFingerprint(event);
        const inserted = await client.query(
          `INSERT INTO learning_events (
             event_id, parent_id, child_id, event_type, payload_version,
             occurred_at, payload, idempotency_key, payload_sha256
           ) VALUES ($1::uuid, $2::uuid, $3::uuid, $4, $5, $6::timestamptz, $7::jsonb, $8, $9)
           ON CONFLICT DO NOTHING
           RETURNING event_id::text`,
          [event.eventId, parentId, childId, event.eventType, event.payloadVersion,
            event.occurredAt, JSON.stringify(event.payload), event.idempotencyKey, fingerprint],
        );
        if (inserted.rowCount === 1) {
          output.push({ eventId: event.eventId, status: 'accepted' });
          continue;
        }

        const conflicts = await client.query<ExistingEventRow>(
          `SELECT event_id::text, parent_id::text, child_id::text, idempotency_key, payload_sha256
           FROM learning_events
           WHERE event_id = $1::uuid
              OR (parent_id = $2::uuid AND idempotency_key = $3)
           LIMIT 2`,
          [event.eventId, parentId, event.idempotencyKey],
        );
        const classification = classifyConflict(conflicts.rows, { ...event, parentId }, fingerprint);
        output.push(classification.status === 'duplicate'
          ? { eventId: event.eventId, status: 'duplicate' }
          : { eventId: event.eventId, status: 'rejected', reason: classification.reason });
      }
      return output;
    });

    const acceptedCount = results.filter((item) => item.status === 'accepted').length;
    const duplicateCount = results.filter((item) => item.status === 'duplicate').length;
    const rejectedCount = results.length - acceptedCount - duplicateCount;
    return { results, acceptedCount, duplicateCount, rejectedCount };
  }
}
