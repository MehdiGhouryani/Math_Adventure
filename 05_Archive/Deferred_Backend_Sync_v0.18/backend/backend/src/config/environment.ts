export interface AppEnvironment {
  APP_ENV: 'local' | 'test' | 'production';
  PORT: number;
  DATABASE_URL: string;
  DATABASE_SSL: boolean;
  ACCESS_TOKEN_SECRET: string;
  JWT_ISSUER: string;
  JWT_AUDIENCE: string;
  CORS_ORIGINS: string;
}

export function validateEnvironment(raw: Record<string, unknown>): AppEnvironment {
  const appEnv = String(raw.APP_ENV ?? 'local');
  if (!['local', 'test', 'production'].includes(appEnv)) {
    throw new Error('APP_ENV must be local, test, or production');
  }
  const databaseUrl = String(raw.DATABASE_URL ?? '');
  if (!/^postgres(?:ql)?:\/\//i.test(databaseUrl)) {
    throw new Error('DATABASE_URL must be a PostgreSQL connection URL');
  }
  const accessTokenSecret = String(raw.ACCESS_TOKEN_SECRET ?? '');
  if (Buffer.byteLength(accessTokenSecret, 'utf8') < 32) {
    throw new Error('ACCESS_TOKEN_SECRET must contain at least 32 bytes');
  }
  const port = Number(raw.PORT ?? 3000);
  if (!Number.isInteger(port) || port < 1 || port > 65535) {
    throw new Error('PORT must be an integer between 1 and 65535');
  }
  return {
    APP_ENV: appEnv as AppEnvironment['APP_ENV'],
    PORT: port,
    DATABASE_URL: databaseUrl,
    DATABASE_SSL: String(raw.DATABASE_SSL ?? 'false').toLowerCase() === 'true',
    ACCESS_TOKEN_SECRET: accessTokenSecret,
    JWT_ISSUER: String(raw.JWT_ISSUER ?? 'math-adventure-auth'),
    JWT_AUDIENCE: String(raw.JWT_AUDIENCE ?? 'math-adventure-api'),
    CORS_ORIGINS: String(raw.CORS_ORIGINS ?? ''),
  };
}
