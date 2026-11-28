import 'reflect-metadata';
import { randomUUID } from 'node:crypto';
import { NestFactory } from '@nestjs/core';
import { ConfigService } from '@nestjs/config';
import helmet from 'helmet';
import express, { type Request, type Response, type NextFunction } from 'express';
import { AppModule } from './app.module.js';
import { ApiExceptionFilter } from './common/api-exception.filter.js';
import type { AppEnvironment } from './config/environment.js';

export async function createApp() {
  const app = await NestFactory.create(AppModule, { bodyParser: false, bufferLogs: true });
  app.use(helmet());
  // Attach correlation ID before parsers so rejected JSON bodies still receive it.
  app.use((request: Request & { traceId?: string }, response: Response, next: NextFunction) => {
    const traceId = randomUUID();
    request.traceId = traceId;
    response.setHeader('X-Trace-Id', traceId);
    next();
  });
  app.use(express.json({ limit: '512kb', strict: true }));
  app.use(express.urlencoded({ extended: false, limit: '32kb' }));
  app.setGlobalPrefix('v1');
  app.useGlobalFilters(new ApiExceptionFilter());
  const config = app.get(ConfigService<AppEnvironment, true>);
  const origins = config.get('CORS_ORIGINS', { infer: true }).split(',').map((item) => item.trim()).filter(Boolean);
  if (origins.length) app.enableCors({ origin: origins, methods: ['GET', 'POST', 'PATCH', 'DELETE'], allowedHeaders: ['Authorization', 'Content-Type', 'X-Trace-Id'] });
  app.enableShutdownHooks();
  return app;
}
