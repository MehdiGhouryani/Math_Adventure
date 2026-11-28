import { ArgumentsHost, Catch, ExceptionFilter, HttpException, HttpStatus } from '@nestjs/common';
import type { Response } from 'express';
import type { AuthenticatedRequest } from '../auth/access-token.guard.js';

@Catch()
export class ApiExceptionFilter implements ExceptionFilter {
  catch(exception: unknown, host: ArgumentsHost): void {
    const context = host.switchToHttp();
    const request = context.getRequest<AuthenticatedRequest>();
    const response = context.getResponse<Response>();
    const rawError = exception as { status?: number; statusCode?: number; type?: string } | null;
    const parserStatus = rawError?.type === 'entity.parse.failed' ? HttpStatus.BAD_REQUEST
      : rawError?.type === 'entity.too.large' ? HttpStatus.PAYLOAD_TOO_LARGE : undefined;
    const status = exception instanceof HttpException ? exception.getStatus()
      : parserStatus ?? HttpStatus.INTERNAL_SERVER_ERROR;
    const body = exception instanceof HttpException ? exception.getResponse() : undefined;
    const supplied = typeof body === 'object' && body !== null ? body as Record<string, unknown> : {};
    const code = typeof supplied.code === 'string'
      ? supplied.code
      : status === 401 ? 'unauthorized'
        : status === 400 ? 'bad_request'
          : status === 429 ? 'rate_limited'
            : status >= 500 ? 'internal_error' : 'request_failed';
    const message = status >= 500
      ? 'در پردازش درخواست خطایی رخ داد.'
      : typeof supplied.message === 'string'
        ? supplied.message.slice(0, 300)
        : 'درخواست معتبر نیست.';
    response.status(status).json({ code, message, traceId: request.traceId ?? 'unavailable' });
  }
}
