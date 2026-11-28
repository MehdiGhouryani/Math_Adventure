import { BadRequestException, Body, Controller, HttpCode, HttpStatus, Post, Req, UseGuards } from '@nestjs/common';
import type { AuthenticatedRequest } from '../auth/access-token.guard.js';
import { AccessTokenGuard } from '../auth/access-token.guard.js';
import { validateBatchBody } from './event-policy.mjs';
import { LearningEventsService } from './learning-events.service.js';
import type { LearningEventInput } from './event-policy.mjs';

@Controller('sync')
export class SyncController {
  constructor(private readonly events: LearningEventsService) {}

  @Post('events\\:batch')
  @HttpCode(HttpStatus.OK)
  @UseGuards(AccessTokenGuard)
  async uploadBatch(@Req() request: AuthenticatedRequest, @Body() body: unknown) {
    const validationError = validateBatchBody(body);
    if (validationError) {
      throw new BadRequestException({ code: 'invalid_event_batch', message: validationError });
    }
    if (!request.auth?.parentId) {
      throw new BadRequestException({ code: 'parent_context_missing', message: 'Authenticated parent context is required' });
    }
    return this.events.ingestBatch(request.auth.parentId, (body as { events: LearningEventInput[] }).events);
  }
}
