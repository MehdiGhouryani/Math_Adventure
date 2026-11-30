# گزارش جاری QA و Build — Math Adventure v0.37.0 / Phase 4

تاریخ ممیزی: 2026-11-30  
وضعیت: **پیاده‌سازی Phase 4 روی main ثبت شده؛ اجرای CI روی HEAD جدید هنوز در GitHub Actions ظاهر نشده است. تأیید نهایی فاز مشروط به Contracts، JUnit، Build و Emulator است.**

## Phase 4 — وضعیت واقعی روی main

- آخرین Commit کد/UI: `b888ca118ba5c13700ed58d52b858100bed0e78e`.
- Contracts: [Run 46351293856](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46351293856) — **PASS روی همین SHA**؛ هر ۱۴ کنترل قرارداد/محتوا/ساختار موفق شدند.
- Android: [Run 46351293731](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46351293731) — آخرین مشاهده در job اصلی: JUnit در حال اجرا؛ Build/APK/Emulator روی همین SHA هنوز pending.
- اجرای قبلی روی `08fd077aff5c745245c55a6cfdb9f25fa673cfe3`: [Run 46350987611](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46350987611)؛ job اصلی Android با JUnit، compile تست، Debug Build، SHA256، APK upload و KSP registration **PASS**؛ job جداگانهٔ `room-instrumentation` هنوز در assemble قبل از Emulator بود.
- اجرای Instrumentation تکمیلی روی SHA `32ef3e329904c98c816edd144e9b4dd8eeb757fa` شامل RTL، ۳۶۰dp، Font Scale=۱٫۵ و CTA حداقل ۵۶dp در source است؛ Android job آن Build/compile را PASS کرد، ولی Emulator هنوز در صف بود.
- در CI قبلی روی `4781fbf` یک missing import در `CurriculumMapScreen.kt` پیدا و اصلاح شد؛ سپس گیت Contracts روی SHAهای بعدی موفق شد.
- **وضعیت گیت روی آخرین SHA:** Contracts PASS؛ Android JUnit/Build/Emulator هنوز تأیید نهایی نشده‌اند. تا موفقیت jobهای Android و Emulator، فاز ۴ بستهٔ قطعی محسوب نمی‌شود.
- Sample pack: JSON parse شد؛ ۷ درس، ۴۱ فعالیت، ۴۹ Stage حفظ شده؛ ۴۰۱ فیلد کودک‌نما بررسی، حداکثر طول ۶۷ نویسه و ارقام ASCII صفر. validator حد ۸۰ نویسه، ارقام فارسی و پوشش را بررسی می‌کند.
- Room v5 و Migrationها در این فاز تغییر نکردند.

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

توجه: جدول و runهای Phase 3 در این فایل تاریخچهٔ گیت قبلی هستند؛ وضعیت جاری Phase 4 فقط در بخش بالای این گزارش و لینک‌های run همان SHA ثبت شده است.

# گزارش جاری QA و Build — Math Adventure v0.37.0 / Phase 5

تاریخ ممیزی: 2026-11-30

## گیت جاری روی main

- SHA کد مبنا: `7974680dd4d05abe9e5d9ccccca342dc30dcfad1` — [Commit](https://github.com/MehdiGhouryani/Math_Adventure/commit/7974680dd4d05abe9e5d9ccccca342dc30dcfad1).
- Contracts: **PASS** — [Run 46352122367](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46352122367).
- Android job: **PASS** — [Run 46352122365](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46352122365).
  - Gradle JUnit regression tests: PASS.
  - `:app:lintDebug` و `:app:lintRelease`: PASS.
  - `:app:compileDebugAndroidTestKotlin`: PASS.
  - `:app:assembleDebug` و `:app:assembleRelease`: PASS.
  - R8 minification و resource shrinking روی Release فعال و Build شده‌اند.
  - SHA-256 فایل‌های APK ساخته و Artifact با نام `math-adventure-android-apks` آپلود شد.
  - KSP Room schema registration: PASS.
- Android Emulator: job جداگانهٔ `room-instrumentation` در آخرین مشاهده هنوز در گام اجرای AndroidJUnitRunner بود؛ نتیجه و تعداد تست‌ها **تأیید نشده** است. گزارش نهایی فقط پس از پایان همین job ثبت می‌شود.
- Artifact: [math-adventure-android-apks](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46352122365) — شامل Debug APK و unsigned Release APK به همراه checksum.
- APK انتشار **unsigned** است؛ keystore، امضای Play و انتشار عمومی در این فاز انجام نشده‌اند.
- نسخهٔ فعلی: `versionName=0.37.0`، `versionCode=37`. محتوا همچنان Draft نیازمند تأیید آموزگار است.
- Tag `v1.0.0-mvp-rc1` تا PASS شدن Emulator و CI روی آخرین SHA ساخته نمی‌شود.

## اصلاحات تکمیلی در بازبینی

- راهنمای README از API 36/Google APIs به محیط واقعی CI یعنی API 30، target `default` و x86_64 اصلاح شد.
- اسکریپت instrumentation با `OK (0 tests)` دیگر نتیجهٔ موفق کاذب نمی‌دهد؛ تعداد تست باید عدد صحیح بزرگ‌تر از صفر باشد.
- نام stepهای workflow با اجرای واقعی Room، Compose و accessibility همگام شد.

## Phase 4 — پیاده‌سازی UX فارسی و Accessibility

- commit پیاده‌سازی کد/UI: `b888ca118ba5c13700ed58c9ccccca342dc30dcfad1`.
- محتوا: ۷ درس، ۴۱ Activity، ۴۹ Stage؛ حداکثر متن ۶۷ نویسه و ارقام ASCII صفر.
- semantics فارسی، کنترل لمسی حداقل ۴۸dp، CTA حداقل ۵۶dp، RTL و Font Scale=۱٫۵ در تست‌ها لحاظ شده‌اند.
- نتیجهٔ اجرای Emulator روی همین مجموعه هنوز باید از Run فوق تأیید شود؛ تست میدانی TalkBack/contrast/Reduce Motion نیز جداگانه باز است.

## Phase 5 — Release hardening

- Release build با `isMinifyEnabled=true` و `isShrinkResources=true`.
- ProGuard/R8 rules برای Room و annotationها اضافه شد؛ قواعد reflection serializer فقط در صورت اضافه شدن serializer واقعی باید افزوده شوند.
- Lint با `abortOnError=true` و `checkReleaseBuilds=true` اجرا می‌شود؛ warningها فعلاً error نیستند.
- Artifact CI: `math-adventure-android-apks`؛ checksum برای Debug و unsigned Release ساخته می‌شود.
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
