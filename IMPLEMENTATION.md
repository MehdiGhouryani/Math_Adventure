# Math Adventure — Implementation Control Center

**آخرین به‌روزرسانی:** ۱۵ دسامبر ۲۰۲۶  
**مبنای شروع:** `main` · `aa75c20cb0a4ebc6dabfa722d3fd487315de86a2`  
**شاخه آماده‌سازی:** `chore/ai-ready-handoff`  
**نسخه Runtime:** 0.37 · **Pilot Pack:** `world-1-0.37.0-draft-001` · **Room:** v5

## هدف
آماده‌سازی ریپو برای واگذاری به مدل AI تا اپلیکیشن را اصولی، کامل و با UX کودک‌محور توسعه دهد. APK و Emulator خروجی روزمره توسعه نیستند.

## وضعیت واقعی
| حوزه | خط مبنا |
|---|---|
| Runtime | ۷ درس · ۴۱ Activity · ۴۹ Stage · ۱۸ Skill دارای Trace |
| Curriculum Map | ۵ جهان · ۲۵ بخش · ۵۲ Skill |
| Android | Kotlin · Jetpack Compose · Room/SQLite |
| محتوا | تمام Pilotها Draft؛ تأیید آموزشی نهایی ثبت نشده |
| منبع | ۴۱ Activity هنوز تطبیق نهایی با PDF چاپ ۱۴۰۵–۱۴۰۶ ندارند |
| Audio | هیچ Audio Asset به Activityهای Pilot متصل نیست |
| Candidateها | QA-only؛ خارج از Pilot Pack فعال |

## فاز جاری: M0 — آماده‌سازی برای AI
- [x] شاخه مستقل برای آماده‌سازی ایجاد شد.
- [x] قوانین AI در `AGENTS.md` تدوین شد.
- [x] نقشه راه در `docs/ai/IMPLEMENTATION_PLAN_FA.md` ایجاد شد.
- [x] ممیزی UX/محتوا در `docs/ai/UX_AND_CONTENT_AUDIT_FA.md` تجمیع شد.
- [x] تاریخچه طولانی Control Center آرشیو شد.
- [x] Android Build و Emulator از اجرای خودکار به اجرای دستی منتقل شدند.
- [x] ایجاد Draft PR شماره ۴: [AI handoff](https://github.com/MehdiGhouryani/Math_Adventure/pull/4).
- [x] Contracts CI روی تغییر Workflow و Validator موفق شد: [Run 49424728496](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/49424728496) · SHA `25624222ddc1a05a0ab58279c9e0b7220ecdd7d6`. تغییرات بعدی فقط مستندات AI/triage بوده‌اند.
- [x] ثبت ریشه‌یابی ۶ شکست Emulator در `docs/ai/CI_FAILURE_TRIAGE_FA.md`.
- [ ] بازبینی مالک و ادغام PR؛ بدون تأیید مالک ادغام نشود.

## CI و بدهی فنی باز
آخرین Contracts CI شاخه آماده‌سازی: [Run 49423892755](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/49423892755) — PASS. آخرین شاهد Android/Emulator روی main: [Run 49021942354](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/49021942354) روی SHA `aa75c20`.
- Android build / Lint / Domain JUnit: PASS.
- Emulator instrumentation: **FAIL — ۶ از ۲۱۹ تست**.
- شکست‌ها: خلاصه پایان درس، دسترسی/پیمایش خانه برد الگو، و چهار مورد نمایش خانه در پیش‌نمایش‌های شبکه عددی/آینه‌ای.
- اجرای Android و Emulator از این پس خودکار نیست؛ فقط با درخواست مالک یا Gate تأییدشده.

## اولویت‌های بعدی
1. **M0:** بازبینی تغییرات handoff و workflow؛ آماده‌سازی PR.
2. **M1:** رفع شش شکست Emulator و بررسی جداسازی State بردها بر اساس Activity ID.
3. **M2:** تکمیل ممیزی/بهبود همه صفحات: Home، Map، Intro، Activity، Feedback/Hint، Completion، Review، Loading/Error و Navigation.
4. **M3:** تکمیل یک Vertical Slice پیوسته برای درس شمارش.
5. **M4:** اصلاح و تأییدپذیر کردن ۷ درس/۴۱ فعالیت جهان اول.
6. **M5:** تکمیل بخش‌های ۶ تا ۲۵ به ترتیب منبع.
7. **M6–M7:** QA، بازبینی کودک/آموزگار و انتشار نهایی.

## قوانین اجرایی
- مرجع قوانین: `AGENTS.md`.
- مرجع فازها: `docs/ai/IMPLEMENTATION_PLAN_FA.md`.
- مرجع ممیزی: `docs/ai/UX_AND_CONTENT_AUDIT_FA.md`.
- Build/APK/Emulator: فقط دستی؛ هیچ Build در Push/PR عادی اجرا نمی‌شود.
- حفظ Room v5، شناسه‌ها، ترتیب فعالیت‌ها، Progress، Resume و مرز Candidate/Pilot الزامی است.
- تست حذف یا تضعیف نمی‌شود تا CI سبز شود.
- وضعیت تست فقط برای SHAای که واقعاً بررسی شده گزارش می‌شود.

## گزارش هر چرخه
فقط این موارد را ثبت کن: **SHA مبنا، تغییرات، فایل‌های اصلی، تست واقعاً اجراشده و نتیجه، ریسک باز، Next Action.** تاریخچه تفصیلی در [آرشیو Control Center](docs/history/IMPLEMENTATION_CONTROL_CENTER_2026-12-12_ARCHIVE.md) نگهداری می‌شود.
