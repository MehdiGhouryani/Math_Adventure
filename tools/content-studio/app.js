import { createZip } from "./zip.js";

const DB = "math-adventure-audio-studio";
const MAX_SIZE = 10 * 1024 * 1024;
const MAX_DURATION = 30000;
const MIME = { mp3:"audio/mpeg", ogg:"audio/ogg", wav:"audio/wav" };
let db, pack = null, manifest = null, selected = null, blobs = new Map(), previewUrl = null;
const $ = (id) => document.getElementById(id);
const notice = (msg, kind) => { $("notice").textContent = msg; $("notice").dataset.kind = kind || "info"; };

function openDb() {
  return new Promise((resolve, reject) => {
    const r = indexedDB.open(DB, 1);
    r.onupgradeneeded = () => {
      if (!r.result.objectStoreNames.contains("state")) r.result.createObjectStore("state", {keyPath:"id"});
      if (!r.result.objectStoreNames.contains("audio")) r.result.createObjectStore("audio", {keyPath:"id"});
    };
    r.onsuccess = () => resolve(r.result);
    r.onerror = () => reject(r.error);
  });
}
function req(r) { return new Promise((ok, no) => { r.onsuccess=()=>ok(r.result); r.onerror=()=>no(r.error); }); }
async function save() {
  if (!pack || !manifest) return;
  const tx=db.transaction("state","readwrite");
  tx.objectStore("state").put({id:"active",pack,manifest,selected});
  await new Promise((ok,no)=>{tx.oncomplete=ok;tx.onerror=()=>no(tx.error);});
  $("save-state").textContent="ذخیره شد در همین مرورگر";
}
function targets() {
  if (!pack) return [];
  const out=[];
  for (const l of pack.lessons || []) {
    for (const s of l.stageMap || []) if ((s.audioScriptFa || "").trim()) out.push({
      id:"stage:"+l.lessonId+":"+s.stageId,type:"stage",role:"stage_narration",
      lessonId:l.lessonId,lessonTitle:l.titleFa,stageId:s.stageId,title:s.titleFa,
      text:s.audioScriptFa,assetId:s.audioAssetId || null,
      target:{type:"stage",lessonId:l.lessonId,stageId:s.stageId},object:s
    });
    for (const a of l.activities || []) if (((a.instruction || {}).textFa || "").trim()) out.push({
      id:"activity:"+a.activityId,type:"activity",role:"activity_instruction",
      lessonId:l.lessonId,lessonTitle:l.titleFa,activityId:a.activityId,title:"دستور فعالیت",
      text:a.instruction.textFa,assetId:a.instruction.audioAssetId || null,
      target:{type:"activity",lessonId:l.lessonId,activityId:a.activityId},object:a.instruction
    });
  }
  return out;
}
function current() { return targets().find(x=>x.id===selected) || null; }
function currentAsset(t) { return t && t.assetId ? manifest.assets.find(a=>a.assetId===t.assetId) || null : null; }
function el(tag, cls, text) { const n=document.createElement(tag); if(cls)n.className=cls; if(text!=null)n.textContent=text; return n; }
function slug(v,n) { return String(v||"item").toLowerCase().replace(/[^a-z0-9]+/g,"-").replace(/^-|-$/g,"").slice(0,n||22)||"item"; }
function render() {
  $("target-list").replaceChildren();
  const ts=targets();
  $("target-count").textContent=ts.length.toLocaleString("fa-IR");
  for (const t of ts) {
    const b=el("button","target"+(t.id===selected?" selected":""));
    b.type="button";
    b.append(el("b","",t.title+" · "+t.lessonTitle),el("span","",t.type==="stage"?t.stageId:t.activityId),
      el("small",t.assetId?"linked":"",t.assetId?"صوت متصل":"بدون صوت"));
    b.onclick=()=>{selected=t.id;save().then(render);};
    $("target-list").append(b);
  }
  $("empty-editor").hidden=Boolean(current());
  $("editor").hidden=!current();
  const t=current(), a=currentAsset(t);
  if(t) {
    $("target-title").textContent=t.title;
    $("target-detail").textContent=t.lessonTitle+" · "+(t.stageId||t.activityId);
    $("script").textContent=t.text;
    $("asset-state").textContent=a?a.assetId+" · نسخه "+a.version:"صوتی متصل نشده";
    $("asset-state").dataset.kind=a?"success":"muted";
    $("speaker").value=a?a.speakerId:"narrator-default";
    $("review").value=a?a.reviewStatus:"draft";
    $("audio-meta").textContent=a?(a.format.toUpperCase()+" · "+Math.round(a.sizeBytes/1024)+" KB · "+(a.durationMs/1000).toFixed(1)+" ثانیه"):"";
    const player=$("player"); player.pause(); player.removeAttribute("src"); player.load();
    if(previewUrl){URL.revokeObjectURL(previewUrl);previewUrl=null;}
    const blob=a?blobs.get(a.assetId):null;
    if(blob){previewUrl=URL.createObjectURL(blob);player.src=previewUrl;}
    $("disconnect").disabled=!a;
  }
  $("pack-name").textContent=pack?pack.pack.titleFa:"بسته‌ای بارگذاری نشده";
  $("release").textContent=pack?pack.contentReleaseId:"—";
  $("stat-lessons").textContent=(pack?pack.lessons.length:0).toLocaleString("fa-IR");
  $("stat-targets").textContent=ts.length.toLocaleString("fa-IR");
  $("stat-linked").textContent=ts.filter(x=>x.assetId).length.toLocaleString("fa-IR");
  $("stat-assets").textContent=(manifest?manifest.assets.length:0).toLocaleString("fa-IR");
  $("export").disabled=!pack;
}
async function digest(blob) {
  if(!crypto.subtle) throw new Error("برای checksum، ابزار را با localhost اجرا کن.");
  const d=await crypto.subtle.digest("SHA-256",await blob.arrayBuffer());
  return Array.from(new Uint8Array(d)).map(x=>x.toString(16).padStart(2,"0")).join("");
}
function duration(file) {
  return new Promise((ok,no)=>{
    const url=URL.createObjectURL(file), audio=new Audio();
    audio.onloadedmetadata=()=>{const d=audio.duration;URL.revokeObjectURL(url);Number.isFinite(d)&&d>0?ok(Math.round(d*1000)):no(new Error("مدت صوت قابل تشخیص نیست."));};
    audio.onerror=()=>{URL.revokeObjectURL(url);no(new Error("فایل صوتی باز نشد."));};
    audio.src=url;
  });
}
async function upload(file) {
  const t=current();
  if(!t)throw new Error("ابتدا یک محتوا را انتخاب کن.");
  if(!file) return;
  if(file.size>MAX_SIZE)throw new Error("حجم فایل بیش از ۱۰ مگابایت است.");
  const ext=(file.name.split(".").pop()||"").toLowerCase();
  if(!MIME[ext])throw new Error("فقط MP3، OGG و WAV مجاز است.");
  if(file.type && file.type!==MIME[ext] && !(ext==="wav"&&file.type==="audio/x-wav"))throw new Error("نوع فایل با پسوند آن سازگار نیست.");
  const ms=await duration(file);
  if(ms<250||ms>MAX_DURATION)throw new Error("مدت فایل باید بین ۰٫۲۵ تا ۳۰ ثانیه باشد.");
  const version=1+Math.max(0,...manifest.assets.filter(x=>x.target.lessonId===t.lessonId &&
    (t.type==="stage"?x.target.stageId===t.stageId:x.target.activityId===t.activityId)).map(x=>x.version||0));
  const id="aud."+slug(t.lessonId,20)+"."+(t.type==="stage"?"stage."+slug(t.stageId,18):"act."+slug(t.activityId,24))+".v"+version;
  const asset={assetId:id,locale:"fa-IR",role:t.role,speakerId:$("speaker").value.trim()||"narrator-default",
    textFa:t.text,filePath:"audio/"+id+"."+ext,format:ext,mimeType:MIME[ext],sizeBytes:file.size,
    durationMs:ms,sha256:await digest(file),version,reviewStatus:"draft",target:t.target};
  manifest.assets.push(asset);t.object.audioAssetId=id;blobs.set(id,file);
  const tx=db.transaction("audio","readwrite");
  tx.objectStore("audio").put({id,blob:file});
  await new Promise((ok,no)=>{tx.oncomplete=ok;tx.onerror=()=>no(tx.error);});
  await save();render();
  notice("صوت ذخیره و متصل شد؛ وضعیت آن Draft است.","success");
}
async function setReview(value) {
  const t=current(),a=currentAsset(t);if(!a)return;a.reviewStatus=value;await save();render();
}
async function disconnect() {
  const t=current(),a=currentAsset(t);if(!t||!a)return;
  t.object.audioAssetId=null;a.reviewStatus="retired";await save();render();
  notice("اتصال قطع شد؛ نسخهٔ قبلی برای سابقه باقی ماند.","success");
}
async function exportBundle() {
  const refs=targets().filter(t=>t.assetId);
  const assets=refs.map(t=>manifest.assets.find(a=>a.assetId===t.assetId));
  if(assets.some(a=>!a||!blobs.has(a.assetId)))throw new Error("یک فایل صوتی متصل در مرورگر پیدا نشد.");
  const files=[
    {path:"content-pack.json",data:JSON.stringify(pack,null,2)},
    {path:"audio-manifest.json",data:JSON.stringify({schemaVersion:manifest.schemaVersion,packId:manifest.packId,contentReleaseId:manifest.contentReleaseId,assets},null,2)}
  ];
  for(const a of assets)files.push({path:a.filePath,data:new Uint8Array(await blobs.get(a.assetId).arrayBuffer())});
  const report={bundleType:"local-audio-authoring-draft",createdAt:new Date().toISOString(),packId:manifest.packId,
    contentReleaseId:manifest.contentReleaseId,linkedAudioCount:assets.length,
    pendingApproval:assets.filter(a=>!["approved","published"].includes(a.reviewStatus)).map(a=>a.assetId),
    releaseReady:false,noteFa:"خروجی Draft است؛ هنوز به Android Runtime منتشر نشده است."};
  files.push({path:"bundle-report.json",data:JSON.stringify(report,null,2)});
  const zip=createZip(files), url=URL.createObjectURL(new Blob([zip],{type:"application/zip"})),a=document.createElement("a");
  a.href=url;a.download=slug(pack.pack.packId,40)+"-audio-draft.zip";document.body.append(a);a.click();a.remove();setTimeout(()=>URL.revokeObjectURL(url),1000);
  notice("بستهٔ Draft ساخته شد. برای Release هنوز Validator، بازبینی و Importer لازم است.","success");
}
$("pack-file").onchange=async e=>{
  try{
    const f=e.target.files[0];if(!f)return;
    const p=JSON.parse(await f.text());
    if(!p.pack||!p.pack.packId||!p.contentReleaseId||!Array.isArray(p.lessons))throw new Error("فایل Pilot Pack معتبر نیست.");
    pack=p;manifest={schemaVersion:"1.0.0",packId:p.pack.packId,contentReleaseId:p.contentReleaseId,assets:[]};
    selected=targets()[0]?.id||null;blobs=new Map();
    const tx=db.transaction(["state","audio"],"readwrite");tx.objectStore("state").clear();tx.objectStore("audio").clear();
    await new Promise((ok,no)=>{tx.oncomplete=ok;tx.onerror=()=>no(tx.error);});await save();render();
    notice("Pilot Pack بارگذاری شد. فایل صوتی انتخابی فقط محلی ذخیره می‌شود.","success");
  }catch(err){notice(err.message,"error");}finally{e.target.value="";}
};
$("audio-file").onchange=async e=>{try{await upload(e.target.files[0]);}catch(err){notice(err.message,"error");}finally{e.target.value="";}};
$("review").onchange=e=>setReview(e.target.value).catch(err=>notice(err.message,"error"));
$("speaker").onchange=async()=>{const t=current(),a=currentAsset(t);if(a){a.speakerId=$("speaker").value.trim()||"narrator-default";await save();}};
$("disconnect").onclick=()=>disconnect().catch(err=>notice(err.message,"error"));
$("export").onclick=()=>exportBundle().catch(err=>notice(err.message,"error"));
$("clear").onclick=async()=>{
  if(!confirm("پروژه و فایل‌های این مرورگر پاک شوند؟"))return;
  const tx=db.transaction(["state","audio"],"readwrite");tx.objectStore("state").clear();tx.objectStore("audio").clear();
  await new Promise((ok,no)=>{tx.oncomplete=ok;tx.onerror=()=>no(tx.error);});
  pack=null;manifest=null;selected=null;blobs=new Map();render();notice("فضای کاری پاک شد.","success");
};
async function init(){
  try{
    db=await openDb();
    const tx=db.transaction(["state","audio"],"readonly");
    const stateRequest=tx.objectStore("state").get("active");
    const audioRequest=tx.objectStore("audio").getAll();
    const [state,items]=await Promise.all([req(stateRequest),req(audioRequest)]);
    if(state){pack=state.pack;manifest=state.manifest;selected=state.selected||null;blobs=new Map(items.map(x=>[x.id,x.blob]));}
    render();notice(state?"فضای کاری قبلی بازیابی شد.":"یک Pilot Pack را بارگذاری کن.","success");
  }catch(err){notice("ذخیره‌سازی محلی در دسترس نیست: "+err.message,"error");}
}
init();
