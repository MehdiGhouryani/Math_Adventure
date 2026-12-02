import test from "node:test";
import assert from "node:assert/strict";
import { createZip, crc32 } from "../zip.js";
test("CRC32 standard vector", () => assert.equal(crc32(new TextEncoder().encode("123456789")), 0xcbf43926));
test("ZIP contains valid UTF-8 local entries and EOCD", () => {
  const z = createZip([{path:"pack.json",data:"{}"},{path:"audio/a.mp3",data:new Uint8Array([1,2,3])},{path:"گزارش/report.json",data:"{}"}]);
  const v = new DataView(z.buffer, z.byteOffset, z.byteLength);
  assert.equal(v.getUint32(z.length - 22, true), 0x06054b50);
  assert.equal(v.getUint16(z.length - 12, true), 3);
  const names = [];
  let p = 0;
  while (v.getUint32(p, true) === 0x04034b50) {
    const n = v.getUint16(p + 26, true), e = v.getUint16(p + 28, true), s = v.getUint32(p + 18, true);
    names.push(new TextDecoder().decode(z.subarray(p + 30, p + 30 + n)));
    p += 30 + n + e + s;
  }
  assert.deepEqual(names, ["pack.json", "audio/a.mp3", "گزارش/report.json"]);
});
test("ZIP refuses path traversal", () => assert.throws(() => createZip([{path:"../x",data:"x"}]), /Unsafe ZIP path/));
