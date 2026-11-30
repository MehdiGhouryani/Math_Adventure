# گزارش جاری QA و Build — Math Adventure v0.37.0 / Phase 5

تاریخ ممیزی: 2026-11-30

## وضعیت فعلی Release Candidate

- آخرین commit قبل از اصلاح validator: `f6f47027cd7a43116fa44886e0297624c0a1ed2f`.
- Contracts [Run 46353689525](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46353689525): **FAIL** در `validate_android_foundation.py`؛ علت، انتظار ثابت `gradle/actions/setup-gradle@v4` پس از ارتقای صحیح به v6 بود. validator با بررسی major نسخه اصلاح شده؛ نتیجهٔ جدید روی آخرین SHA در حال انتظار است.
- Android [Run 46353689624](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46353689624): در آخرین مشاهده در Gradle JUnit بود؛ نتیجهٔ نهایی هنوز ثبت نشده.
- Android job پایهٔ Release روی SHA `7974680dd4d05abe9e5d9ccccca342dc30dcfad1`: PASS؛ JUnit، Lint Debug/Release، AndroidTest compile، Debug/Release APK با R8، checksum، Artifact upload و KSP.
- Contracts روی SHA پایهٔ Release: PASS — [Run 46352122367](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46352122367).
- Emulator روی SHA قدیمی‌تر `2c2ab47b3ba3a3e1b5f380c9ef0ed2f0323dcc71`: **PASS — 36/36** در [Run 46351500882](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46351500882). اجرای Emulator روی آخرین SHA همچنان لازم است.
- Artifact پایه: [math-adventure-android-apks](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46352122365) — Debug APK و unsigned Release APK با checksum.
- Release APK **unsigned** است؛ signing/Play publishing انجام نشده. نسخه `0.37.0`, versionCode `37`; ۷ درس، ۴۱ Activity و ۴۹ Stage هنوز نیازمند تأیید آموزگارند.
- Tag `v1.0.0-mvp-rc1` تا PASS شدن Contracts، JUnit، Lint، Debug/Release Build و Emulator روی آخرین SHA ساخته نمی‌شود.
## اصلاحات تکمیلی

- README با تنظیم CI واقعی Emulator (API 30، default، x86_64) همگام شد.
- اسکریپت Emulator خروجی `OK (0 tests)` را رد می‌کند و exit code واقعی نصب APK را از pipeline ثبت می‌کند.
- اکشن‌های checkout، setup-java، setup-python، upload-artifact و setup-gradle به نسخه‌های رسمی Node 24 ارتقا یافتند. static validator نیز از hard-code شدن نسخهٔ قبلی setup-gradle اصلاح می‌شود.
- نام commit فاز ۴ با GitHub تأیید شد: `b888ca118ba5c13700ed58d52b858100bed0e78e`.
## Phase 4 — UX فارسی و Accessibility

- commit پیاده‌سازی کد/UI: `b888ca118ba5c13700ed58d52b858100bed0e78e`.
- Pilot sample: ۷ درس، ۴۱ Activity و ۴۹ Stage؛ حداکثر متن ۶۷ نویسه و رقم ASCII صفر.
- semantics فارسی، کنترل‌های لمسی حداقل ۴۸dp، CTA حداقل ۵۶dp، RTL و Font Scale=۱٫۵ در تست‌ها لحاظ شده‌اند.
- تأیید اجرای Emulator و بررسی میدانی TalkBack/contrast/Reduce Motion همچنان باز است.

## Phase 5 — Release hardening

- Release build با `isMinifyEnabled=true` و `isShrinkResources=true`.
- ProGuard/R8 rules برای Room و annotationها اضافه شده؛ قواعد serializer reflection بدون وابستگی واقعی اضافه نشدند.
- Lint با `abortOnError=true` و `checkReleaseBuilds=true` اجرا می‌شود؛ Warningها فعلاً error نیستند.
- Artifact CI: `math-adventure-android-apks`؛ checksum برای Debug و unsigned Release تولید می‌شود.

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
