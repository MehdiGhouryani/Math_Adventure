import { createHash } from 'node:crypto';

export const LEARNING_EVENT_TYPES = Object.freeze([
  'session.started',
  'attempt.recorded',
  'hint.used',
  'activity.completed',
  'session.completed',
]);

// Only this event has a reviewed, strict payload contract in this server slice.
export const SUPPORTED_INGESTION_EVENT_TYPES = Object.freeze(['attempt.recorded']);

const UUID = /^[0-9a-f]{8}-[0-9a-f]{4}-[1-8][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i;
const IDEMPOTENCY = /^[A-Za-z0-9:._-]{1,200}$/;
const FORBIDDEN_KEYS = new Set([
  'phone', 'phonee164', 'email', 'displayname', 'childname', 'parentname',
  'accesstoken', 'refreshtoken', 'password', 'voice', 'audio', 'imagebase64',
  'latitude', 'longitude', 'preciselocation',
]);

export function isPlainObject(value) {
  return value !== null && typeof value === 'object' && !Array.isArray(value) && Object.getPrototypeOf(value) === Object.prototype;
}

export function stableJson(value) {
  if (Array.isArray(value)) return `[${value.map(stableJson).join(',')}]`;
  if (isPlainObject(value)) {
    return `{${Object.keys(value).sort().map((key) => `${JSON.stringify(key)}:${stableJson(value[key])}`).join(',')}}`;
  }
  return JSON.stringify(value);
}

export function eventFingerprint(event) {
  const canonical = stableJson({
    eventType: event.eventType,
    childId: event.childId.toLowerCase(),
    occurredAt: new Date(event.occurredAt).toISOString(),
    payloadVersion: event.payloadVersion,
    payload: event.payload,
  });
  return createHash('sha256').update(canonical, 'utf8').digest('hex');
}

function containsForbiddenKey(value, depth = 0) {
  if (depth > 8) return true;
  if (Array.isArray(value)) return value.some((item) => containsForbiddenKey(item, depth + 1));
  if (!isPlainObject(value)) return false;
  for (const [key, nested] of Object.entries(value)) {
    if (FORBIDDEN_KEYS.has(key.toLowerCase())) return true;
    if (containsForbiddenKey(nested, depth + 1)) return true;
  }
  return false;
}

export function validateAttemptPayload(payload, idempotencyKey) {
  const required = [
    'attemptId', 'sessionId', 'packId', 'contentReleaseId', 'contentSchemaVersion',
    'activityId', 'skillIds', 'response', 'evaluationResult', 'hintsUsed', 'submittedAtEpochMillis',
  ];
  for (const key of required) if (!(key in payload)) return `payload_missing_${key}`;
  const allowedPayloadKeys = new Set(required);
  if (Object.keys(payload).some((key) => !allowedPayloadKeys.has(key))) return 'payload_has_unknown_fields';
  if (!UUID.test(String(payload.attemptId)) || !UUID.test(String(payload.sessionId))) return 'payload_invalid_attempt_identity';
  if (idempotencyKey !== `attempt:${payload.attemptId}`) return 'idempotency_key_mismatch';
  const safeToken = /^[A-Za-z0-9._:-]{1,120}$/;
  for (const key of ['packId', 'contentReleaseId', 'contentSchemaVersion', 'activityId']) {
    if (typeof payload[key] !== 'string' || !safeToken.test(payload[key])) return `payload_invalid_${key}`;
  }
  if (!Array.isArray(payload.skillIds) || payload.skillIds.length < 1 || payload.skillIds.length > 20 ||
      payload.skillIds.some((id) => typeof id !== 'string' || !/^[A-Za-z0-9._:-]{1,40}$/.test(id)) ||
      new Set(payload.skillIds).size !== payload.skillIds.length) return 'payload_invalid_skill_ids';
  if (!isPlainObject(payload.response)) return 'payload_invalid_response';
  const response = payload.response;
  if (response.type === 'numeric_value') {
    if (Object.keys(response).some((key) => !['type', 'value'].includes(key))) return 'payload_invalid_numeric_response_fields';
    if (!Number.isInteger(response.value) || response.value < 0 || response.value > 100) return 'payload_invalid_numeric_response';
  } else if (response.type === 'exact_choice') {
    if (Object.keys(response).some((key) => !['type', 'value'].includes(key))) return 'payload_invalid_choice_response_fields';
    if (typeof response.value !== 'string' || !/^[A-Za-z0-9._:-]{1,120}$/.test(response.value)) return 'payload_invalid_choice_response';
  } else if (response.type === 'ordered_ids') {
    if (Object.keys(response).some((key) => !['type', 'values'].includes(key))) return 'payload_invalid_ordered_response_fields';
    if (!Array.isArray(response.values) || response.values.length < 1 || response.values.length > 40 ||
        response.values.some((value) => typeof value !== 'string' || !/^[A-Za-z0-9._:-]{1,120}$/.test(value)) ||
        new Set(response.values).size !== response.values.length) return 'payload_invalid_ordered_response';
  } else {
    return 'payload_unsupported_response_type';
  }
  if (!['CORRECT', 'INCORRECT'].includes(payload.evaluationResult)) return 'payload_invalid_evaluation';
  if (!Number.isInteger(payload.hintsUsed) || payload.hintsUsed < 0 || payload.hintsUsed > 50) return 'payload_invalid_hints';
  if (!Number.isSafeInteger(payload.submittedAtEpochMillis) || payload.submittedAtEpochMillis < 0) return 'payload_invalid_timestamp';
  return null;
}

export function validateBatchBody(body) {
  if (!isPlainObject(body) || Object.keys(body).length !== 1 || !Array.isArray(body.events)) return 'body_must_contain_only_events_array';
  if (body.events.length < 1 || body.events.length > 100) return 'events_count_out_of_range';
  const seenEventIds = new Set();
  const seenIdempotencyKeys = new Set();
  for (let index = 0; index < body.events.length; index += 1) {
    const event = body.events[index];
    if (!isPlainObject(event)) return `event_${index}_must_be_object`;
    const allowed = new Set(['eventId', 'idempotencyKey', 'eventType', 'childId', 'occurredAt', 'payloadVersion', 'payload']);
    if (Object.keys(event).some((key) => !allowed.has(key))) return `event_${index}_has_unknown_fields`;
    for (const key of allowed) if (!(key in event)) return `event_${index}_missing_${key}`;
    if (!UUID.test(event.eventId) || !UUID.test(event.childId)) return `event_${index}_invalid_uuid`;
    if (typeof event.idempotencyKey !== 'string' || !IDEMPOTENCY.test(event.idempotencyKey)) return `event_${index}_invalid_idempotency_key`;
    if (!LEARNING_EVENT_TYPES.includes(event.eventType)) return `event_${index}_unsupported_event_type`;
    if (!SUPPORTED_INGESTION_EVENT_TYPES.includes(event.eventType)) return `event_${index}_event_type_not_enabled_yet`;
    if (typeof event.occurredAt !== 'string' || !/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d{1,9})?(?:Z|[+-]\d{2}:\d{2})$/.test(event.occurredAt) || !Number.isFinite(Date.parse(event.occurredAt))) return `event_${index}_invalid_occurred_at`;
    if (!Number.isInteger(event.payloadVersion) || event.payloadVersion !== 1) return `event_${index}_unsupported_payload_version`;
    if (!isPlainObject(event.payload)) return `event_${index}_payload_must_be_object`;
    if (Object.keys(event.payload).length > 32) return `event_${index}_payload_has_too_many_fields`;
    if (Buffer.byteLength(stableJson(event.payload), 'utf8') > 16_384) return `event_${index}_payload_too_large`;
    if (containsForbiddenKey(event.payload)) return `event_${index}_payload_contains_restricted_data`;
    if (seenEventIds.has(event.eventId.toLowerCase())) return `event_${index}_duplicate_event_id_in_batch`;
    if (seenIdempotencyKeys.has(event.idempotencyKey)) return `event_${index}_duplicate_idempotency_key_in_batch`;
    seenEventIds.add(event.eventId.toLowerCase());
    seenIdempotencyKeys.add(event.idempotencyKey);
  }
  return null;
}

export function classifyConflict(existingRows, event, fingerprint) {
  const eventId = event.eventId.toLowerCase();
  const parentId = event.parentId.toLowerCase();
  const idem = existingRows.find((row) => row.parent_id === parentId && row.idempotency_key === event.idempotencyKey);
  const byEvent = existingRows.find((row) => row.event_id === eventId);
  if (idem && byEvent && idem.event_id === byEvent.event_id) {
    if (idem.child_id === event.childId.toLowerCase() && idem.payload_sha256.trim() === fingerprint) return { status: 'duplicate' };
    return { status: 'rejected', reason: 'idempotency_payload_conflict' };
  }
  if (idem) return { status: 'rejected', reason: 'idempotency_key_reused' };
  if (byEvent) return { status: 'rejected', reason: 'event_id_reused' };
  return { status: 'rejected', reason: 'identity_conflict_unresolved' };
}
