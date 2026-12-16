const enc = new TextEncoder();
const bytes = (v) => typeof v === "string" ? enc.encode(v) : v instanceof Uint8Array ? v : new Uint8Array(v);
const join = (parts) => {
  const out = new Uint8Array(parts.reduce((n, p) => n + p.length, 0));
  let at = 0;
  for (const p of parts) { out.set(p, at); at += p.length; }
  return out;
};
export function crc32(data) {
  let c = 0xffffffff;
  for (const b of bytes(data)) {
    c ^= b;
    for (let i = 0; i < 8; i++) c = (c >>> 1) ^ ((c & 1) ? 0xedb88320 : 0);
  }
  return (c ^ 0xffffffff) >>> 0;
}
export function createZip(files, date = new Date()) {
  if (!Array.isArray(files) || !files.length || files.length > 65535) throw new Error("ZIP entries invalid");
  const time = (date.getHours() << 11) | (date.getMinutes() << 5) | Math.floor(date.getSeconds() / 2);
  const day = (Math.max(1980, date.getFullYear()) - 1980) << 9 | (date.getMonth() + 1) << 5 | date.getDate();
  const paths = new Set();
  const local = [], central = [];
  let offset = 0;
  for (const file of files) {
    const path = String(file.path || "");
    if (paths.has(path.toLowerCase())) throw new Error("Duplicate ZIP path");
    paths.add(path.toLowerCase());
    if (!path || path.startsWith("/") || path.includes("..") || path.includes("\\")) throw new Error("Unsafe ZIP path: " + path);
    const name = enc.encode(path), data = bytes(file.data);
    if (name.length > 65535 || data.length > 0xffffffff) throw new Error("ZIP64 not supported");
    const sum = crc32(data);
    const l = new Uint8Array(30 + name.length), lv = new DataView(l.buffer);
    lv.setUint32(0, 0x04034b50, true); lv.setUint16(4, 20, true); lv.setUint16(6, 0x0800, true);
    lv.setUint16(8, 0, true); lv.setUint16(10, time, true); lv.setUint16(12, day, true);
    lv.setUint32(14, sum, true); lv.setUint32(18, data.length, true); lv.setUint32(22, data.length, true);
    lv.setUint16(26, name.length, true); lv.setUint16(28, 0, true); l.set(name, 30);
    local.push(l, data);
    const h = new Uint8Array(46 + name.length), hv = new DataView(h.buffer);
    hv.setUint32(0, 0x02014b50, true); hv.setUint16(4, 20, true); hv.setUint16(6, 20, true);
    hv.setUint16(8, 0x0800, true); hv.setUint16(10, 0, true); hv.setUint16(12, time, true); hv.setUint16(14, day, true);
    hv.setUint32(16, sum, true); hv.setUint32(20, data.length, true); hv.setUint32(24, data.length, true);
    hv.setUint16(28, name.length, true); hv.setUint16(30, 0, true); hv.setUint16(32, 0, true);
    hv.setUint16(34, 0, true); hv.setUint16(36, 0, true); hv.setUint32(38, 0, true); hv.setUint32(42, offset, true);
    h.set(name, 46); central.push(h); offset += l.length + data.length;
  }
  const cd = join(central), end = new Uint8Array(22), ev = new DataView(end.buffer);
  ev.setUint32(0, 0x06054b50, true); ev.setUint16(4, 0, true); ev.setUint16(6, 0, true);
  ev.setUint16(8, files.length, true); ev.setUint16(10, files.length, true);
  ev.setUint32(12, cd.length, true); ev.setUint32(16, offset, true); ev.setUint16(20, 0, true);
  return join([...local, cd, end]);
}
