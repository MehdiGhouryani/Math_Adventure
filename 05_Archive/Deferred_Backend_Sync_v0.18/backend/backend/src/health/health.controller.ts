import { Controller, Get, HttpException, HttpStatus } from '@nestjs/common';
import { DatabaseService } from '../database/database.service.js';

@Controller()
export class HealthController {
  constructor(private readonly database: DatabaseService) {}

  @Get('healthz')
  liveness() {
    return { status: 'ok' };
  }

  @Get('readyz')
  async readiness() {
    try {
      await this.database.ping();
      return { status: 'ready', checks: { database: 'ok' } };
    } catch {
      throw new HttpException(
        { code: 'dependency_unavailable', message: 'A required dependency is unavailable' },
        HttpStatus.SERVICE_UNAVAILABLE,
      );
    }
  }
}
