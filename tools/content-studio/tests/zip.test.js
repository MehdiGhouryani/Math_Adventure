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

import { exportDraft, digest } from "../bundle.js";

test("duplicate filenames fail before writing", () => {
  assert.throws(() => createZip([{path:"x"}, {path:"X"}]), /Duplicate/);
});

test("deterministic Draft export checks reference, bytes, duration and identity", async () => {
  const assetId = "aud.example";
  const blob = new Blob([new Uint8Array(500)]);
  const textFa = "مهره را پیدا کن";
  const pack = {pack:{packId:"p",status:"draft"},contentReleaseId:"v1",lessons:[
    {lessonId:"l",activities:[{activityId:"a",instruction:{textFa,audioAssetId:assetId}}]}
  ]};
  const asset = {assetId,locale:"fa-IR",role:"activity_instruction",speakerId:"test",textFa,
    target:{type:"activity",activityId:"a",lessonId:"l"},format:"wav",mimeType:"audio/wav",
    filePath:"audio/aud.example.wav",sizeBytes:500,durationMs:500,sha256:await digest(blob),
    version:1,reviewStatus:"draft"};
  const manifest = {schemaVersion:"1.0.0",packId:"p",contentReleaseId:"v1",assets:[asset]};
  const run = () => exportDraft(pack,manifest,new Map([[assetId,blob]]),async()=>500);
  assert.deepEqual(await run(),await run());
  for (const change of [{sha256:"bad"},{durationMs:600},{textFa:"wrong"},{role:"stage_narration"},{reviewStatus:"retired"}]) {
    manifest.assets = [{...asset,...change}];
    await assert.rejects(run);
  }
  manifest.assets = [asset];
  manifest.contentReleaseId = "other";
  await assert.rejects(run);
});
