import { CanActivate, ExecutionContext, Injectable, ServiceUnavailableException, UnauthorizedException } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { jwtVerify } from 'jose';
import type { Request } from 'express';
import type { AppEnvironment } from '../config/environment.js';
import { DatabaseService } from '../database/database.service.js';

export interface AuthenticatedRequest extends Request {
  auth?: { parentId: string; tokenId?: string };
  traceId?: string;
}

const UUID_PATTERN = /^[0-9a-f]{8}-[0-9a-f]{4}-[1-8][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i;

@Injectable()
export class AccessTokenGuard implements CanActivate {
  constructor(
    private readonly config: ConfigService<AppEnvironment, true>,
    private readonly database: DatabaseService,
  ) {}

  async canActivate(context: ExecutionContext): Promise<boolean> {
    const request = context.switchToHttp().getRequest<AuthenticatedRequest>();
    const authorization = request.headers.authorization;
    if (typeof authorization !== 'string' || !authorization.startsWith('Bearer ')) {
      throw new UnauthorizedException('access_token_required');
    }
    const token = authorization.slice(7).trim();
    if (!token || token.length > 8_192) throw new UnauthorizedException('invalid_access_token');

    let parentId: string;
    let tokenId: string | undefined;
    try {
      const secret = this.config.get('ACCESS_TOKEN_SECRET', { infer: true });
      const { payload } = await jwtVerify(token, new TextEncoder().encode(secret), {
        algorithms: ['HS256'],
        issuer: this.config.get('JWT_ISSUER', { infer: true }),
        audience: this.config.get('JWT_AUDIENCE', { infer: true }),
        clockTolerance: 5,
        maxTokenAge: '15m',
      });
      const now = Math.floor(Date.now() / 1000);
      if (typeof payload.sub !== 'string' || !UUID_PATTERN.test(payload.sub) || payload.token_use !== 'access' ||
          !Number.isSafeInteger(payload.iat) || !Number.isSafeInteger(payload.exp) ||
          (payload.exp as number) <= (payload.iat as number) ||
          (payload.exp as number) - (payload.iat as number) > 900 ||
          (payload.iat as number) > now + 5 ||
          typeof payload.jti !== 'string' || !UUID_PATTERN.test(payload.jti)) {
        throw new Error('wrong token claims');
      }
      parentId = payload.sub;
      tokenId = payload.jti;
    } catch {
      throw new UnauthorizedException('invalid_access_token');
    }

    let isActiveParent: boolean;
    try {
      const activeParent = await this.database.query<{ parent_id: string }>(
        `SELECT parent_id FROM parents WHERE parent_id = $1::uuid AND status = 'active'`,
        [parentId],
      );
      isActiveParent = activeParent.rowCount === 1;
    } catch {
      throw new ServiceUnavailableException('parent_status_unavailable');
    }
    if (!isActiveParent) throw new UnauthorizedException('parent_inactive');
    request.auth = { parentId, ...(tokenId ? { tokenId } : {}) };
    return true;
  }
}
