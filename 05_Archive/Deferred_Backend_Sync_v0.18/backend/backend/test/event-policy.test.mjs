import test from 'node:test';
import assert from 'node:assert/strict';
import {
  validateBatchBody,
  validateAttemptPayload,
  eventFingerprint,
  stableJson,
  classifyConflict,
} from '../src/sync/event-policy.mjs';

const event = () => ({
  eventId: '3a0be6d4-5e9c-4d9a-8c61-9f7a8a0a1111',
  idempotencyKey: 'attempt:4a0be6d4-5e9c-4d9a-8c61-9f7a8a0a1111',
  eventType: 'attempt.recorded',
  childId: '5a0be6d4-5e9c-4d9a-8c61-9f7a8a0a1111',
  occurredAt: '2026-11-27T08:00:00.000Z',
  payloadVersion: 1,
  payload: {
    attemptId: '4a0be6d4-5e9c-4d9a-8c61-9f7a8a0a1111',
    sessionId: '6a0be6d4-5e9c-4d9a-8c61-9f7a8a0a1111',
    packId: 'g1-pilot-pack-01',
    contentReleaseId: 'pilot-pack-01-draft-001',
    contentSchemaVersion: '1.0',
    activityId: 'cnt-001',
    skillIds: ['MA-G1-CNT-001'],
    response: { type: 'numeric_value', value: 5 },
    evaluationResult: 'CORRECT',
    hintsUsed: 0,
    submittedAtEpochMillis: 1795766400000,
  },
});

test('accepts a well-formed batch envelope', () => {
  assert.equal(validateBatchBody({ events: [event()] }), null);
});

test('requires idempotency key and rejects duplicate identities in one batch', () => {
  const missing = event(); delete missing.idempotencyKey;
  assert.match(validateBatchBody({ events: [missing] }), /missing_idempotencyKey/);
  const timezoneMissing = event(); timezoneMissing.occurredAt = '2026-11-27T08:00:00';
  assert.equal(validateBatchBody({ events: [timezoneMissing] }), 'event_0_invalid_occurred_at');
  const one = event(); const two = event(); two.eventId = '7a0be6d4-5e9c-4d9a-8c61-9f7a8a0a1111';
  assert.match(validateBatchBody({ events: [one, two] }), /duplicate_idempotency_key/);
});

test('limits batch size, unknown fields, payload bytes and PII-like fields', () => {
  assert.equal(validateBatchBody({ events: Array.from({length: 101}, event) }), 'events_count_out_of_range');
  const extra = event(); extra.unexpected = true;
  assert.match(validateBatchBody({ events: [extra] }), /unknown_fields/);
  const privateData = event(); privateData.payload.phoneE164 = '+989000000000';
  assert.match(validateBatchBody({ events: [privateData] }), /restricted_data/);
  const mixedCasePrivateData = event(); mixedCasePrivateData.payload.PhoneE164 = '+989000000000';
  assert.match(validateBatchBody({ events: [mixedCasePrivateData] }), /restricted_data/);
  const large = event(); large.payload.note = 'x'.repeat(17000);
  assert.match(validateBatchBody({ events: [large] }), /payload_too_large/);
});

test('validates attempt identity against its stable idempotency key', () => {
  const current = event();
  assert.equal(validateAttemptPayload(current.payload, current.idempotencyKey), null);
  assert.equal(validateAttemptPayload(current.payload, 'attempt:other'), 'idempotency_key_mismatch');
  const unsafeResponse = {...current.payload, response: {type: 'exact_choice', value: 'child-private-name'}};
  // The token grammar rejects free-form text and keeps payloads data-only.
  unsafeResponse.response.value = 'name with spaces';
  assert.equal(validateAttemptPayload(unsafeResponse, current.idempotencyKey), 'payload_invalid_choice_response');
});

test('canonical JSON and fingerprint ignore object key order', () => {
  assert.equal(stableJson({b: 2, a: 1}), stableJson({a: 1, b: 2}));
  const current = event();
  const reordered = {...current, payload: Object.fromEntries(Object.entries(current.payload).reverse())};
  assert.equal(eventFingerprint(current), eventFingerprint(reordered));
});

test('classifies a matching replay as duplicate and key reuse as conflict', () => {
  const current = event();
  const fingerprint = eventFingerprint(current);
  const row = {
    event_id: current.eventId,
    parent_id: '8a0be6d4-5e9c-4d9a-8c61-9f7a8a0a1111',
    child_id: current.childId,
    idempotency_key: current.idempotencyKey,
    payload_sha256: fingerprint,
  };
  assert.deepEqual(classifyConflict([row], {...current, parentId: row.parent_id}, fingerprint), {status: 'duplicate'});
  assert.deepEqual(classifyConflict([row], {...current, parentId: row.parent_id}, 'f'.repeat(64)), {
    status: 'rejected', reason: 'idempotency_payload_conflict',
  });
});


test('only accepts the reviewed attempt.recorded ingestion contract', () => {
  const unsupported = event();
  unsupported.eventType = 'session.started';
  assert.equal(validateBatchBody({events: [unsupported]}), 'event_0_event_type_not_enabled_yet');

  const extraPayloadField = event();
  extraPayloadField.payload.childNickname = 'sample';
  assert.equal(validateBatchBody({events: [extraPayloadField]}), null);
  assert.equal(validateAttemptPayload(extraPayloadField.payload, extraPayloadField.idempotencyKey), 'payload_has_unknown_fields');

  const freeFormSkill = event();
  freeFormSkill.payload.skillIds = ['child name'];
  assert.equal(validateAttemptPayload(freeFormSkill.payload, freeFormSkill.idempotencyKey), 'payload_invalid_skill_ids');
});
