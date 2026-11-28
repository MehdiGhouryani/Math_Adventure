import { copyFile, mkdir } from 'node:fs/promises';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const scriptDirectory = dirname(fileURLToPath(import.meta.url));
const backendRoot = resolve(scriptDirectory, '..');

export async function copyRuntimeAssets({ sourceRoot = resolve(backendRoot, 'src'), outputRoot = resolve(backendRoot, 'dist') } = {}) {
  const assets = [
    ['sync/event-policy.mjs', 'sync/event-policy.mjs'],
  ];
  for (const [sourceRelative, outputRelative] of assets) {
    const source = resolve(sourceRoot, sourceRelative);
    const output = resolve(outputRoot, outputRelative);
    await mkdir(dirname(output), { recursive: true });
    await copyFile(source, output);
  }
}

if (process.argv[1] && resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  await copyRuntimeAssets();
  process.stdout.write('Runtime JavaScript assets copied to dist.\n');
}
