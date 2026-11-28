import { Module } from '@nestjs/common';
import { AccessTokenGuard } from '../auth/access-token.guard.js';
import { LearningEventsService } from './learning-events.service.js';
import { SyncController } from './sync.controller.js';

@Module({ controllers: [SyncController], providers: [LearningEventsService, AccessTokenGuard] })
export class SyncModule {}
