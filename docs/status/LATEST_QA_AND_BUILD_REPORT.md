# گزارش جاری QA و Build — Math Adventure v0.37.0 / Phase 5

تاریخ ممیزی: 2026-11-30

## نتیجهٔ تأییدشدهٔ CI

- Commit تأییدشده: `735c731139992547b039e8325a3540b326b8402c`.
- Contracts: **PASS** — [Run 46353992540](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46353992540).
- Android: **PASS** — در [Run 46353992546](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46353992546):
  - Gradle JUnit regression tests: PASS.
  - Android Lint: Debug و Release PASS.
  - `compileDebugAndroidTestKotlin`: PASS.
  - `assembleDebug` و `assembleRelease`: PASS؛ Release با R8 minification و resource shrinking.
  - SHA-256 هر دو APK ساخته شد؛ Artifact با نام `math-adventure-android-apks` آپلود شد.
  - KSP Room schema registration: PASS؛ Snapshot با وضعیت موجود یکسان بود.
- Android Emulator: **PASS — 36/36 تست** با AndroidJUnitRunner. اجرای Room persistence، Migrationها، Compose board interactions و سناریوهای Accessibility/RTL/Font Scale موفق بود.
- Instrumentation artifact: `math-adventure-instrumentation-results` در همان Run.
- Android APK artifact: [دانلود از GitHub Actions](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46353992546)؛ شامل Debug APK و unsigned Release APK با checksum.
- Tag `v1.0.0-mvp-rc1` هنوز ساخته نشده؛ cleanup جدید Lint پس از commit باید دوباره در CI تأیید شود.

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
