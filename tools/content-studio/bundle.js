import { createZip } from "./zip.js";

export const MIME = { mp3:"audio/mpeg", ogg:"audio/ogg", wav:"audio/wav" };

export async function digest(blob) {
  if (!crypto.subtle) throw new Error("برای checksum ابزار را با localhost اجرا کن.");
  const hash = await crypto.subtle.digest("SHA-256", await blob.arrayBuffer());
  return Array.from(new Uint8Array(hash), x => x.toString(16).padStart(2,"0")).join("");
}

export async function exportDraft(pack, manifest, blobs, duration) {
  const {packId, contentReleaseId, schemaVersion} = manifest;
  if (!["draft", "draft_requires_educator_review"].includes(pack.pack.status) ||
      !packId || !contentReleaseId || schemaVersion !== "1.0.0" ||
      packId !== pack.pack.packId || contentReleaseId !== pack.contentReleaseId)
    throw new Error("شناسه یا نسخهٔ بستهٔ پیش‌نویس معتبر نیست.");
  const assets = [], ids = new Set(), owners = new Set();
  function link(lessonId, type, id, ref, text) {
    const key = type === "stage" ? "stageId" : "activityId";
    const owner = JSON.stringify([type, type === "stage" ? lessonId : null, id]);
    if (!id || !lessonId || owners.has(owner)) throw new Error("هدف تکراری یا ناقص است.");
    owners.add(owner);
    if (ref == null) return;
    const matches = manifest.assets.filter(a => a.assetId === ref);
    const a = matches[0];
    if (!/^aud\.[a-z0-9][a-z0-9._-]{2,90}$/.test(ref) || ids.has(ref) || matches.length !== 1 ||
        a.target.type !== type || a.target.lessonId !== lessonId || a.target[key] !== id ||
        Object.keys(a.target).length !== 3 || a.textFa !== text || text.length < 4 || text.length > 300 ||
        a.role !== (type === "stage" ? "stage_narration" : "activity_instruction") ||
        !["draft","reviewed","approved","published"].includes(a.reviewStatus) ||
        a.locale !== "fa-IR" || !/^[a-z0-9][a-z0-9._-]{1,40}$/.test(a.speakerId) ||
        !Number.isInteger(a.version) || a.version < 1)
      throw new Error("اتصال یا مشخصات صوت نامعتبر است " + ref);
    ids.add(ref);
    assets.push(a);
  }
  for (const lesson of pack.lessons) {
    for (const s of lesson.stageMap || []) link(lesson.lessonId,"stage",s.stageId,s.audioAssetId,s.audioScriptFa);
    for (const a of lesson.activities || []) link(lesson.lessonId,"activity",a.activityId,a.instruction?.audioAssetId,a.instruction?.textFa);
  }
  if (assets.length > 200) throw new Error("تعداد فایل‌ها بیش از حد مجاز است.");
  const files = [];
  let total = 0;
  function add(path, data, limit) {
    if (typeof data === "string") data = new TextEncoder().encode(data);
    total += data.length;
    if (data.length > limit || total > 70 * 1024 * 1024) throw new Error("حجم بسته بیش از حد مجاز است.");
    files.push({path,data});
  }
  add("content-pack.json", JSON.stringify(pack,null,2), 5*1024*1024);
  add("audio-manifest.json", JSON.stringify({schemaVersion,packId,contentReleaseId,assets},null,2), 512*1024);
  for (const a of assets) {
    const file = blobs.get(a.assetId);
    if (!file || file.size !== a.sizeBytes || file.size < 128 || file.size > 10485760 ||
        !Object.hasOwn(MIME,a.format) || MIME[a.format] !== a.mimeType ||
        a.filePath !== "audio/"+a.assetId+"."+a.format || !Number.isInteger(a.durationMs) ||
        a.durationMs < 250 || a.durationMs > 30000 || await duration(file) !== a.durationMs ||
        await digest(file) !== a.sha256) throw new Error("فایل صوتی نامعتبر است " + a.assetId);
    add(a.filePath, new Uint8Array(await file.arrayBuffer()), 10485760);
  }
  add("bundle-report.json",JSON.stringify({
    bundleType:"local-audio-authoring-draft",packId,contentReleaseId,linkedAudioCount:assets.length,
    pendingApproval:assets.filter(a=>!["approved","published"].includes(a.reviewStatus)).map(a=>a.assetId),
    releaseReady:false
  },null,2),256*1024);
  return createZip(files,new Date(2000,0,1));
}
