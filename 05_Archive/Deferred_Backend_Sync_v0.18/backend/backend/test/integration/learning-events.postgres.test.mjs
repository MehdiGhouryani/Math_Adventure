import test, { before, after } from 'node:test';
import assert from 'node:assert/strict';
import { randomUUID } from 'node:crypto';

const enabled = Boolean(process.env.DATABASE_URL_TEST);
let app;
let pool;
let baseUrl;
let parentId;
let childId;
let token;
const secret = 'integration-test-secret-at-least-32-bytes';

if (!enabled) {
  test('PostgreSQL integration suite (set DATABASE_URL_TEST to enable)', { skip: 'DATABASE_URL_TEST is not configured' }, () => {});
} else {
  before(async () => {
    process.env.APP_ENV = 'test';
    process.env.DATABASE_URL = process.env.DATABASE_URL_TEST;
    process.env.ACCESS_TOKEN_SECRET = secret;
    process.env.JWT_ISSUER = 'math-adventure-auth';
    process.env.JWT_AUDIENCE = 'math-adventure-api';
    const pg = await import('pg');
    pool = new pg.default.Pool({ connectionString: process.env.DATABASE_URL_TEST });
    parentId = randomUUID();
    childId = randomUUID();
    await pool.query('INSERT INTO parents(parent_id, phone_e164) VALUES ($1, $2)', [parentId, `+1999${Date.now().toString().slice(-7)}`]);
    await pool.query(
      'INSERT INTO child_profiles(child_id, parent_id, display_name, avatar_key, grade) VALUES ($1, $2, $3, $4, 1)',
      [childId, parentId, 'Test Child', 'avatar-test'],
    );
    const jose = await import('jose');
    token = await new jose.SignJWT({ token_use: 'access' })
      .setProtectedHeader({ alg: 'HS256' }).setSubject(parentId)
      .setIssuer('math-adventure-auth').setAudience('math-adventure-api')
      .setJti(randomUUID()).setIssuedAt().setExpirationTime('5m').sign(new TextEncoder().encode(secret));
    const { createApp } = await import('../../dist/app.factory.js');
    app = await createApp();
    await app.listen(0, '127.0.0.1');
    const address = app.getHttpServer().address();
    baseUrl = `http://127.0.0.1:${address.port}`;
  });

  after(async () => {
    if (app) await app.close();
    if (pool && parentId) await pool.query('DELETE FROM parents WHERE parent_id = $1', [parentId]);
    if (pool) await pool.end();
  });

  test('ingests a learning event once, acknowledges replay, and rejects changed replay', async () => {
    const attemptId = randomUUID();
    const payload = {
      attemptId,
      sessionId: randomUUID(),
      packId: 'g1-pilot-pack-01',
      contentReleaseId: 'pilot-pack-01-draft-001',
      contentSchemaVersion: '1.0',
      activityId: 'cnt-001',
      skillIds: ['MA-G1-CNT-001'],
      response: { type: 'numeric_value', value: 5 },
      evaluationResult: 'CORRECT',
      hintsUsed: 0,
      submittedAtEpochMillis: Date.now(),
    };
    const event = {
      eventId: randomUUID(), idempotencyKey: `attempt:${attemptId}`, eventType: 'attempt.recorded',
      childId, occurredAt: new Date().toISOString(), payloadVersion: 1, payload,
    };
    const send = (events) => fetch(`${baseUrl}/v1/sync/events:batch`, {
      method: 'POST', headers: { 'content-type': 'application/json', authorization: `Bearer ${token}` },
      body: JSON.stringify({ events }),
    });
    const first = await send([event]);
    assert.equal(first.status, 200);
    const firstBody = await first.json();
    assert.equal(firstBody.acceptedCount, 1);
    const replay = await send([event]);
    const replayBody = await replay.json();
    assert.equal(replayBody.duplicateCount, 1);
    const changed = {...event, payload: {...payload, evaluationResult: 'INCORRECT'}};
    const conflict = await send([changed]);
    const conflictBody = await conflict.json();
    assert.equal(conflictBody.rejectedCount, 1);
    assert.equal(conflictBody.results[0].reason, 'idempotency_payload_conflict');
    const count = await pool.query('SELECT count(*)::int AS count FROM learning_events WHERE parent_id = $1 AND idempotency_key = $2', [parentId, event.idempotencyKey]);
    assert.equal(count.rows[0].count, 1);
  });

  test('rejects events for a child owned by another parent', async () => {
    const otherChild = randomUUID();
    const event = {
      eventId: randomUUID(), idempotencyKey: `attempt:${randomUUID()}`, eventType: 'attempt.recorded',
      childId: otherChild, occurredAt: new Date().toISOString(), payloadVersion: 1,
      payload: {attemptId: randomUUID()},
    };
    const response = await fetch(`${baseUrl}/v1/sync/events:batch`, {
      method: 'POST', headers: { 'content-type': 'application/json', authorization: `Bearer ${token}` },
      body: JSON.stringify({events: [event]}),
    });
    const body = await response.json();
    assert.equal(body.rejectedCount, 1);
    assert.equal(body.results[0].reason, 'child_not_owned');
  });

  test('rejects requests without a valid parent access token', async () => {
    const response = await fetch(`${baseUrl}/v1/sync/events:batch`, {
      method: 'POST', headers: {'content-type':'application/json'}, body: JSON.stringify({events: []}),
    });
    assert.equal(response.status, 401);
  });

  test('rejects access tokens without jti or with lifetime above 15 minutes', async () => {
    const jose = await import('jose');
    const sendWithToken = async (candidate) => fetch(`${baseUrl}/v1/sync/events:batch`, {
      method: 'POST', headers: { 'content-type': 'application/json', authorization: `Bearer ${candidate}` },
      body: JSON.stringify({ events: [] }),
    });
    const missingJti = await new jose.SignJWT({ token_use: 'access' })
      .setProtectedHeader({ alg: 'HS256' }).setSubject(parentId)
      .setIssuer('math-adventure-auth').setAudience('math-adventure-api')
      .setIssuedAt().setExpirationTime('5m').sign(new TextEncoder().encode(secret));
    const noJtiResponse = await sendWithToken(missingJti);
    assert.equal(noJtiResponse.status, 401);

    const longLived = await new jose.SignJWT({ token_use: 'access' })
      .setProtectedHeader({ alg: 'HS256' }).setSubject(parentId).setJti(randomUUID())
      .setIssuer('math-adventure-auth').setAudience('math-adventure-api')
      .setIssuedAt().setExpirationTime('30m').sign(new TextEncoder().encode(secret));
    const longLivedResponse = await sendWithToken(longLived);
    assert.equal(longLivedResponse.status, 401);
  });

  test('rejects event types without an approved payload schema', async () => {
    const event = {
      eventId: randomUUID(), idempotencyKey: `session:${randomUUID()}`, eventType: 'session.started',
      childId, occurredAt: new Date().toISOString(), payloadVersion: 1, payload: {},
    };
    const response = await fetch(`${baseUrl}/v1/sync/events:batch`, {
      method: 'POST', headers: { 'content-type': 'application/json', authorization: `Bearer ${token}` },
      body: JSON.stringify({ events: [event] }),
    });
    assert.equal(response.status, 400);
  });
}
