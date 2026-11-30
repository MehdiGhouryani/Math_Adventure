# گزارش جاری QA و Build — Math Adventure v0.37.0 / Phase 5

تاریخ ممیزی: 2026-11-30

## نتیجهٔ CI و QA — گام‌های ۱ و ۲

### گیت گام ۱ — Run #93
- Commit: `783c110ef6b4b2ee7c292a4646b5a251e735b21b`.
- Contracts: **PASS** — [Run 46426278812](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46426278812).
- Android + Room Instrumentation: **PASS** — [Run 46426278949](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46426278949).
- AndroidJUnitRunner: **38/38 تست PASS**؛ JUnit، Lint، کامپایل AndroidTest، Debug و unsigned Release APK، checksum و Room schema registration همگی موفق بودند.

### گام ۲ — آخرین Commit کد
- Commit: `a3a0590e85ee014aba6fb415dc526081ce2341d1` روی `main`.
- Contracts: **PASS** — [Run 46464924524](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46464924524).
- Android Job در [Run 46464924409](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46464924409): **PASS کامل** — JUnit، Lint، کامپایل AndroidTest، Debug/unsigned Release APK، SHA-256، Artifact و KSP Room schema registration موفق شدند.
- Gradle JUnit: **PASS**.
- Android Lint: **PASS**.
- کامپایل AndroidTest: **PASS**.
- Debug و unsigned Release APK: **PASS**؛ هر دو SHA-256 تولید و Artifact `math-adventure-android-apks` آپلود شد.
- KSP Room schema registration: **PASS**؛ نسخه و Snapshot Room v5 تغییر نکرد.
- Job دوم Room/Compose/Accessibility instrumentation روی Emulator هنوز **در حال اجرا** است؛ تعداد نهایی تست‌ها Pending باقی می‌ماند.
- چهار تست Compose برای Tap-to-Count مهره/برگ، پنج‌خانه در Reduce Motion، خوشه Subitizing با انتخاب عدد، و بررسی برگ بدون مصرف پاسخ افزوده شده‌اند.
- به علت Pending بودن Emulator، هنوز ادعای PASS برای تست‌های جدید Compose یا عدد نهایی instrumentation ارائه نمی‌شود. عدد تأییدشدهٔ قبلی 38/38 است.

### ممیزی رفتار مسیر تولیدی
- `a1` و `a5` از مسیر واقعی `ActivityPrompt.CountSequence` و همان `onTapObject` در Pilot استفاده می‌کنند؛ Tap برای تکمیل کافی است و سینی شمارش با ترتیب لمس فارسی پر می‌شود.
- `a2`، `a3` و `a4` از مسیر واقعی `ActivityPrompt.CountTotal` رندر می‌شوند؛ بوم بررسی برگ از انتخاب عدد مجزا است.
- گزینه‌های عددی حداقل 60dp هستند؛ Tokenها حداقل 48dp و برگ‌های باغچه 56dp حداقل دارند.
- Reduce Motion برای Five Frame پرشدن مستقیم دارد؛ Bounce و انیمیشن پله‌ای به حرکت اجباری تبدیل نمی‌شوند.
- پاسخ‌ها و semantics فارسی حفظ شده‌اند؛ Drag هیچ‌گاه جایگزین Tap نشده است.
- `ActivityAnswerEvaluator`، `ActivityRendererRegistry`، `contracts/` و Room v5 تغییر نکرده‌اند.

## Phase 5 — Release hardening

- Release با `isMinifyEnabled=true` و `isShrinkResources=true` ساخته شد.
- ProGuard/R8 برای Room و annotationها تنظیم شد؛ serializer reflection ناموجود فرض نشده است.
- Lint با `abortOnError=true` و `checkReleaseBuilds=true` فعال است. `xmlReport` و `htmlReport` به علت deprecated بودن گزینه‌ها حذف می‌شوند؛ Gradle Lint همچنان گزارش‌ها را به‌صورت پیش‌فرض تولید می‌کند.
- اکشن‌های GitHub به نسخه‌های سازگار با Node 24 ارتقا یافته‌اند.
- APK انتشار unsigned است و signing/Play publishing هنوز انجام نشده است.

## Phase 4 — UX فارسی و Accessibility

- commit پیاده‌سازی کد/UI: `b888ca118ba5c13700ed58d52b858100bed0e78e`.
- ۷ درس، ۴۱ Activity، ۴۹ Stage؛ حداکثر متن کودک‌نما ۶۷ نویسه و ارقام ASCII صفر.
- semantics فارسی، کنترل لمسی حداقل ۴۸dp، CTA حداقل ۵۶dp، RTL و Font Scale=۱٫۵.
- Emulator suite روی commit `735c731...`: ۳۶/۳۶ PASS. آزمون میدانی با کاربر TalkBack/contrast/Reduce Motion همچنان جداگانه توصیه می‌شود.

---
## سوابق تاریخی QA و Room
## Room Schema v5

مسیر ثبت‌شده:
`android/app/schemas/com.mathadventure.app.data.local.MathAdventureDatabase/5.json`

- database version: 5
- identity hash: `a51351fb0e2bc45f5fb5b079b01ee3f6`
- شش Entity: `pilot_sessions`, `completed_activities`, `activity_attempts`, `activity_drafts`, `review_attempts`, `review_drafts`.
- هیچ تغییر نسخه یا ساختار پایگاه داده ایجاد نشد؛ Snapshot از Room/KSP واقعی تولید شد.
- Schema JSONهای v1-v4 در history فعلی Git وجود نداشتند. آن‌ها به‌صورت دستی یا تخمینی ساخته نشدند. Migrationهای قدیمی همچنان با تست‌های SQLite/Instrumentation بررسی می‌شوند.

## تست‌ها و Source Set

- ۱۹ فایل `*Test.kt` در مسیر استاندارد `src/test/java/...` وجود دارد.
- مجموع ۳۸ annotation از نوع `@Test` در این فایل‌ها شمارش شد.
- ۱۰ فایل `*Checks.kt` حذف و توابع legacy آن‌ها در wrapperهای JUnit منتقل شدند.
- هیچ `Checks.kt` قدیمی در مخزن باقی نمانده است.
- `android/scripts/test-domain.sh` اجرای استاندارد Gradle JUnit را فراخوانی می‌کند.
- AndroidTest source set: ۳۵ تست؛ ۲ کاتالوگ محتوا، ۲۵ Progress/Room/Migration/Review و ۸ برد تعاملی Compose.

## Refactor انجام‌شده

| فایل قدیمی | خروجی ساختاری |
|---|---|
| `ui/MathAdventureApp.kt` | wrapper پایدار + `ui/navigation/MathAdventureNavigation.kt` + شش Screen/Component زیر `ui/screens/` |
| `ui/DomainActivityRenderers.kt` | ۸ Renderer تخصصی زیر `ui/activities/` |
| `ui/CountingVerticalSliceScreen.kt` | `CountingVerticalSliceScreen.kt`، `CountingVerticalSliceStages.kt`، `CountingVerticalSliceBoards.kt` |
| `presentation/pilot/PilotSessionViewModel.kt` | `PilotAppUiState.kt` استخراج شد؛ ViewModel باقی‌مانده ~۷۷۹ خط و نیازمند استخراج UseCase/Coordinator بیشتر است |
| `data/progress/PilotProgressRepository.kt` | `ProgressDraftModels.kt`، `ProgressPersistenceMappers.kt`، `ProgressEvidenceMapper.kt`؛ Repository باقی‌مانده ~۶۹۶ خط و نیازمند تفکیک بیشتر است |
| `data/content/ActivityContentValidator.kt` | `ActivityAnswerOptionsValidator.kt` و `ActivityPromptStructureValidator.kt` |

### Data / I/O و Compose

- Pilot content pack و Skill Graph پس از parse cache می‌شوند؛ فراخوانی اولیه همچنان در مسیر IO است.
- Room query/transactionهای suspend در مسیرهای فعلی IO حفظ شده‌اند.
- `database.withTransaction` در عملیات چندجدولی Repository حذف یا تضعیف نشده است.
- `HomeScreen` مدل مشتق‌شدهٔ Learning Trail را با `remember` نگه می‌دارد.
- بهینه‌سازی جامع `@Immutable`/`@Stable`، Lazy keys و Stability هنوز کامل نشده و در Backlog باقی است.

## موارد باز و محدودیت‌های QA

1. تکمیل extraction در `PilotSessionViewModel` و `PilotProgressRepository`.
2. بررسی خطر نشست‌های قدیمی index-based و طراحی مهاجرت به Activity ID پایدار بدون حذف تاریخچه.
3. اجرای TalkBack، RTL focus، Font Scale بزرگ، contrast، Reduce Motion و آزمایش واقعی 360dp روی دستگاه.
4. بازبینی آموزگار برای ۴۱ Activity و ۴۹ Stage؛ همهٔ محتواها Draft باقی مانده‌اند.
5. بررسی چرخهٔ Skill Graph `MA-G1-CNT-006 ↔ MA-G1-NUM-008` با متخصص آموزش؛ چرخه عمداً دست‌کاری نشده است.
6. آزمون force-stop/process-death واقعی روی دستگاه مستقل از تست بازگشایی DB.

**گیت Phase 3:** Android/Emulator و Contracts در commitهای ثبت‌شده PASS هستند؛ اجرای مجدد هر دو Workflow روی HEAD نهایی که شامل Snapshot و گزارش وضعیت است، شرط آخر قبل از تأیید نهایی و ورود به فاز ۴ خواهد بود.

- Push نهایی مستندات از مسیر GitHub Contents API ثبت شد تا رویداد عادی push روی main نیز فعال شود؛ نتیجهٔ Workflow پس از این commit بررسی می‌شود.
