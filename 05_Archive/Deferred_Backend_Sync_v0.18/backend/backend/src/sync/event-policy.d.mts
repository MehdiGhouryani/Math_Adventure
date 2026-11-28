export type LearningEventType = 'session.started' | 'attempt.recorded' | 'hint.used' | 'activity.completed' | 'session.completed';
export interface LearningEventInput {
  eventId: string;
  idempotencyKey: string;
  eventType: LearningEventType;
  childId: string;
  occurredAt: string;
  payloadVersion: number;
  payload: Record<string, unknown>;
  parentId?: string;
}
export declare const LEARNING_EVENT_TYPES: readonly LearningEventType[];
export declare function isPlainObject(value: unknown): value is Record<string, unknown>;
export declare function stableJson(value: unknown): string;
export declare function eventFingerprint(event: LearningEventInput): string;
export declare function validateAttemptPayload(payload: Record<string, unknown>, idempotencyKey: string): string | null;
export declare function validateBatchBody(body: unknown): string | null;
export declare function classifyConflict(existingRows: Array<{event_id: string; parent_id: string; child_id: string; idempotency_key: string; payload_sha256: string}>, event: LearningEventInput, fingerprint: string): {status:'duplicate'} | {status:'rejected'; reason:string};
