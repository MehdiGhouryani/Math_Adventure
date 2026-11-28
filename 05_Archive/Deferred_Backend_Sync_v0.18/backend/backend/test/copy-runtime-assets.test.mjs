import test from 'node:test';
import assert from 'node:assert/strict';
import { mkdtemp, readFile, rm } from 'node:fs/promises';
import { tmpdir } from 'node:os';
import { resolve } from 'node:path';
import { copyRuntimeAssets } from '../scripts/copy-runtime-assets.mjs';

test('copies the shared event policy module into the runtime output tree', async () => {
  const outputRoot = await mkdtemp(resolve(tmpdir(), 'ma-backend-dist-'));
  try {
    await copyRuntimeAssets({ outputRoot });
    const copied = await readFile(resolve(outputRoot, 'sync/event-policy.mjs'), 'utf8');
    assert.match(copied, /SUPPORTED_INGESTION_EVENT_TYPES/);
  } finally {
    await rm(outputRoot, { recursive: true, force: true });
  }
});
