# قرارداد اجرایی A1/A2 — Flutter Foundation
دامنه: زیرساخت خنثی، فقط آماده‌سازی World 1؛ بدون شخصیت و مرحله نهایی. ADR-023 مقدم است. وضعیت جاری فقط در IMPLEMENTATION.md.
## A1 — محیط قابل بازتولید
1. CI نسخه Flutter و Dart را ثبت کند؛ pub get با Flame pin حل شود. lockfile واقعی از artifact/log همان SHA دریافت، checksum بررسی و روی main ثبت شود؛ بعد CI از --enforce-lockfile استفاده کند. lockfile دست‌ساز ممنوع.
2. Android/Web scaffold از SDK همان نسخه تولید، diff و شناسه موقت و permissionها بررسی و فایل‌های لازم ثبت شوند. فایل machine-specific، credential، cache و خروجی build ثبت نشود. Gradle wrapper طبق سیاست پروژه؛ نه APK.
3. flutter analyze، flutter test و Web release QA preview موفق شوند. اجرای browser smoke مجزا از build، screenshot واقعی در viewport موبایل و tablet، console errors و lifecycle بررسی شوند.
4. پس از اثبات، A1_WEB_FOUNDATION_VERIFIED ثبت شود. Android smoke فقط با مجوز مالک؛ اگر انجام نشد Android_UNVERIFIED صریح بماند. Web build یا widget test معادل Android/device QA نیست.
## A2 — آزمون اجزای مشترک (نه درس)
| زیرگیت | شواهد لازم |
|---|---|
| A2.1 | GameWidget/World/component lifecycle؛ ورود/خروج مکرر، pause/resume، پاکسازی listener/timer و input قدیمی؛ tap/drag/snap و semantic event |
| A2.2 | SpriteAnimation/Effects، idle/point/success، حرکت و particle محدود، reduce motion؛ دارایی مصنوعی با manifest/hash |
| A2.3 | Forge2D بعد از نمونه برخورد ساده؛ gravity/collision/reset؛ Web/Android compatibility، ارزیابی مستقل از timestep |
| A2.4 | Flame Audio با فایل تست مجاز؛ narration/SFX/music priority، pause/exit/ducking/mute، fallback، پخش واقعی و user gesture وب |
| A2.5 | video_player نمونه مصنوعی محلی، play/pause/replay/skip/caption/fallback/dispose/offline؛ codec و حجم؛ viewing != evidence |
| A2.6 | pure Dart domain + ports، registry whitelist، schema/data-only، seed/clock، parity fixture از قرارداد فعلی؛ duplicate/undo/invalid/idempotent completion |
| A2.7 | Riverpod فقط shell/DI، Drift local transaction/schema/version، fixture save/resume/rollback؛ Web in-memory یا WASM طبق اثبات، Room واقعی دست‌نخورده |
| A2.8 | 320dp و text scale 200%، RTL و math direction، hit target و tap alternative، keyboard/TalkBack، reduce motion، asset failure؛ Web/device QA جدا |
| A2.9 | CLI asset/voice/video pipeline: manifest/hash/license/size، reproducible export و screenshot/golden؛ sample مصنوعی، بودجه حجم/فریم بر اساس اندازه‌گیری |
برای هر زیرگیت: source/commit، command، expected/observed، log/artifact، نسخه، محدودیت و next action. وابستگی تدریجی و exact pin + lock؛ تغییر کوچک. بدون شواهد PASS اعلام نشود. اصلاح legacy فقط برای regression/حفظ تست، نه توسعه محتوا. از بازنویسی امکانات موتور Flame پرهیز.
## مرز قفل‌ها
- A1/A2 اثبات فنی خنثی، نه World 1 DESIGN_LOCKED. بدون مجوز Android محدودیت دستگاه حفظ و پیش از پذیرش بسته شود. گیت کامل نیازمند شواهد و تأیید مالک است.
- پیش‌تولید D01–D13 مستقل از A1/A2 طبق دستور مالک پیش می‌رود؛ D14/D15 نیازمند شواهد فنی و تأیید مالک است. mockup و دارایی آزمایشی در گیت طراحی مجاز، production/bulk ممنوع تا D15.
- D15 قفل طراحی ۴۹ Stage/۴۱ Activity یا crosswalk مصوب + تأیید مالک؛ سپس یک درس مرجع و ۱۰–۱۵ نمونه، آزمون کودک و داوری انسانی قبل از توسعه انبوه.
