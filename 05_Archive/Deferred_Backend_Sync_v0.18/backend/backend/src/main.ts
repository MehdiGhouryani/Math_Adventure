import { createApp } from './app.factory.js';
import { ConfigService } from '@nestjs/config';
import type { AppEnvironment } from './config/environment.js';

const app = await createApp();
const config = app.get(ConfigService<AppEnvironment, true>);
const port = config.get('PORT', { infer: true });
await app.listen(port, '0.0.0.0');
process.stdout.write(`Math Adventure API listening on port ${port}\n`);
