# گزارش یکپارچهٔ QA، Build و Refactor — Math Adventure v0.37.0

تاریخ ممیزی: 2026-11-29  
وضعیت: **Android/Emulator PASS روی اجرای مرتبط با Snapshot v5؛ Contracts PASS روی commit والد؛ اجرای نهایی هر دو Workflow روی HEAD پس از این گزارش لازم است.**

## خلاصهٔ گیت و commitها

| مورد | نتیجه |
|---|---|
| Branch | `main` |
| Commit کد مبنای CI | `601f97e0fe4cc407ab6462829e3095a62517373e` |
| Commit تولید Snapshot v5 | `2666648da61f070e8ac22eaa908040187e99e67f` |
| Contracts / Repository Checks | PASS — [Run 46288025017](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46288025017) |
| Android workflow | PASS، هر دو job — [Run 46288024969](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46288024969) |
| JVM Unit Tests | PASS — Gradle `:app:testDebugUnitTest` |
| AndroidTest Kotlin Compilation | PASS |
| Android Debug Build / APK | PASS |
| Room/Compose Emulator | **PASS — 35/35** |
| KSP/Room Schema registration | PASS — فایل JSON v5 تولید و در `main` commit شد |

### Android Job و Artifactها

- Job اصلی `android`: JUnit، `compileDebugAndroidTestKotlin`، `assembleDebug`، checksum و APK artifact همگی موفق شدند.
- KSP به‌صورت اجباری با `./gradlew --no-daemon --no-build-cache :app:kspDebugKotlin --rerun-tasks` اجرا شد؛ سپس فایل تولیدشده با commit مستقل به `main` اضافه شد.
- Job `room-instrumentation`: preflight، assemble، AndroidJUnitRunner و artifact upload موفق.
- لاگ runner: `OK (35 tests)` و `ANDROID INSTRUMENTATION SUMMARY: OK (35 tests)`.
- Artifact names: `math-adventure-debug-apk` و `math-adventure-instrumentation-results`.
- APK SHA-256:
  `0e5d874e0405943e08af8810b1335806055c6931b581f5b55e513c5702ec0267`.

توجه: Contracts و job اصلی Android در runهای 46288025017/46288024969 به commit کد `601f97e...` متصل بودند. Job دوم Android پس از ثبت Snapshot از `main` checkout کرد و ۳۵ تست را با Snapshot حاضر در HEAD `2666648...` اجرا کرد. چون push داخلی Workflow توسط `GITHUB_TOKEN` trigger جدید ایجاد نکرد، commit مستندات فعلی برای اجرای هر دو Workflow روی HEAD نهایی push می‌شود.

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
