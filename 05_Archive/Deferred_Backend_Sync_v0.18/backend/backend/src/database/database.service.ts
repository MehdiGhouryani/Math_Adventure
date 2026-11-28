import { Injectable, OnApplicationShutdown } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import pg, { type Pool as PoolType, type PoolClient, type QueryResult, type QueryResultRow } from 'pg';
import type { AppEnvironment } from '../config/environment.js';

const { Pool } = pg;

@Injectable()
export class DatabaseService implements OnApplicationShutdown {
  private readonly pool: PoolType;

  constructor(config: ConfigService<AppEnvironment, true>) {
    this.pool = new Pool({
      connectionString: config.get('DATABASE_URL', { infer: true }),
      max: 12,
      idleTimeoutMillis: 30_000,
      connectionTimeoutMillis: 5_000,
      statement_timeout: 10_000,
      query_timeout: 12_000,
      application_name: 'math-adventure-api',
      ssl: config.get('DATABASE_SSL', { infer: true }) ? { rejectUnauthorized: true } : undefined,
    });
    this.pool.on('error', () => {
      // Never log connection strings or SQL parameters. Readiness reports DB health separately.
    });
  }

  query<T extends QueryResultRow = QueryResultRow>(text: string, values?: readonly unknown[]): Promise<QueryResult<T>> {
    return this.pool.query<T>(text, values as unknown[] | undefined);
  }

  async transaction<T>(work: (client: PoolClient) => Promise<T>): Promise<T> {
    const client = await this.pool.connect();
    try {
      await client.query('BEGIN');
      const result = await work(client);
      await client.query('COMMIT');
      return result;
    } catch (error) {
      try { await client.query('ROLLBACK'); } catch { /* Preserve the original failure. */ }
      throw error;
    } finally {
      client.release();
    }
  }

  async ping(): Promise<void> {
    await this.pool.query('SELECT 1');
  }

  async onApplicationShutdown(): Promise<void> {
    await this.pool.end();
  }
}
