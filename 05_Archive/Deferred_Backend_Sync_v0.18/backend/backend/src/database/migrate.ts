import dotenv from 'dotenv';
import { createHash } from 'node:crypto';
import { readFile, readdir } from 'node:fs/promises';
import { resolve } from 'node:path';
import pg from 'pg';

const { Pool } = pg;
dotenv.config({ path: resolve(process.cwd(), '../.env') });
const databaseUrl = process.env.DATABASE_URL;
if (!databaseUrl) throw new Error('DATABASE_URL is required');

const pool = new Pool({
  connectionString: databaseUrl,
  max: 1,
  connectionTimeoutMillis: 5_000,
  statement_timeout: 30_000,
  application_name: 'math-adventure-migrator',
  ssl: String(process.env.DATABASE_SSL ?? 'false').toLowerCase() === 'true'
    ? { rejectUnauthorized: true } : undefined,
});
const migrationDirectory = resolve(process.cwd(), 'migrations');
const adoptBaseline = process.argv.includes('--adopt-v001');
const lockKey = '731905184';

async function main(): Promise<void> {
  const client = await pool.connect();
  let locked = false;
  try {
    await client.query('SELECT pg_advisory_lock($1::bigint)', [lockKey]);
    locked = true;
    await client.query(`
      CREATE TABLE IF NOT EXISTS schema_migrations (
        migration_name VARCHAR(180) PRIMARY KEY,
        checksum_sha256 CHAR(64) NOT NULL,
        applied_at TIMESTAMPTZ NOT NULL DEFAULT now()
      )
    `);

    const files = (await readdir(migrationDirectory))
      .filter((name) => /^\d{4}_[a-z0-9_]+\.sql$/.test(name))
      .sort();

    if (adoptBaseline) {
      const baseline = files.find((name) => name.startsWith('0001_'));
      if (!baseline) throw new Error('Initial baseline migration is missing');
      const existing = await client.query('SELECT migration_name FROM schema_migrations WHERE migration_name = $1', [baseline]);
      if (existing.rowCount === 0) {
        const requiredTables = [
          'parents', 'child_profiles', 'auth_challenges', 'refresh_sessions',
          'curriculum_versions', 'curriculum_sections', 'skills', 'skill_prerequisites',
          'lessons', 'lesson_versions', 'activity_versions', 'assets', 'content_releases',
          'learning_sessions', 'learning_events', 'skill_evidence', 'skill_status_snapshots',
          'admin_users', 'content_reviews', 'admin_roles', 'audit_logs',
        ];
        const found = await client.query(
          `SELECT table_name FROM information_schema.tables WHERE table_schema = 'public' AND table_name = ANY($1::text[])`,
          [requiredTables],
        );
        if (found.rowCount !== requiredTables.length) {
          throw new Error('Cannot adopt baseline: expected v001 tables are not all present');
        }
        const columnCheck = await client.query(`
          SELECT count(*)::int AS count
          FROM information_schema.columns
          WHERE table_schema = 'public' AND (
            (table_name = 'parents' AND column_name IN ('parent_id', 'status')) OR
            (table_name = 'child_profiles' AND column_name IN ('child_id', 'parent_id', 'deleted_at')) OR
            (table_name = 'learning_events' AND column_name IN (
              'event_id', 'parent_id', 'child_id', 'event_type', 'payload_version',
              'occurred_at', 'received_at', 'payload'
            )) OR
            (table_name = 'skills' AND column_name = 'skill_id')
          )
        `);
        if (columnCheck.rows[0]?.count !== 14) {
          throw new Error('Cannot adopt baseline: key v001 columns are missing');
        }
        const extension = await client.query(`SELECT 1 FROM pg_extension WHERE extname = 'pgcrypto'`);
        if (extension.rowCount !== 1) throw new Error('Cannot adopt baseline: pgcrypto extension is missing');
        const baselineText = await readFile(resolve(migrationDirectory, baseline), 'utf8');
        const checksum = createHash('sha256').update(baselineText).digest('hex');
        await client.query(
          'INSERT INTO schema_migrations (migration_name, checksum_sha256) VALUES ($1, $2)',
          [baseline, checksum],
        );
        process.stdout.write(`Adopted existing schema baseline: ${baseline}\n`);
      }
    }

    for (const name of files) {
      const sql = await readFile(resolve(migrationDirectory, name), 'utf8');
      const checksum = createHash('sha256').update(sql).digest('hex');
      const existing = await client.query(
        'SELECT checksum_sha256 FROM schema_migrations WHERE migration_name = $1', [name],
      );
      if (existing.rowCount) {
        if (existing.rows[0]?.checksum_sha256.trim() !== checksum) {
          throw new Error(`Applied migration checksum changed: ${name}`);
        }
        continue;
      }
      await client.query('BEGIN');
      try {
        await client.query(sql);
        await client.query(
          'INSERT INTO schema_migrations (migration_name, checksum_sha256) VALUES ($1, $2)',
          [name, checksum],
        );
        await client.query('COMMIT');
        process.stdout.write(`Applied migration: ${name}\n`);
      } catch (error) {
        await client.query('ROLLBACK');
        throw error;
      }
    }
    process.stdout.write('Database migrations are up to date.\n');
  } finally {
    if (locked) {
      try { await client.query('SELECT pg_advisory_unlock($1::bigint)', [lockKey]); } catch { /* connection closing */ }
    }
    client.release();
    await pool.end();
  }
}

main().catch((error: unknown) => {
  process.stderr.write(`Migration failed: ${error instanceof Error ? error.message : 'unknown error'}\n`);
  process.exitCode = 1;
});
