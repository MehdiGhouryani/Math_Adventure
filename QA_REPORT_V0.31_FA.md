# گزارش QA — Math Adventure v0.31.0

## محیط آزمون

- Baseline ZIP SHA-256: PASS؛ مقدار با SHA درخواست‌شده یکسان بود.
- ZIP integrity: PASS (`unzip -t`).
- Kotlin CLI: 1.9.0 روی JDK 21.0.12؛ فقط مجموعه تست Domain مستقل.
- Android SDK/Gradle Wrapper: در محیط حاضر موجود نیست؛ تست‌های Android قابل اجرا نبودند.

## نتایج اجراشده

| آزمون | نتیجه |
|---|---|
| `android/scripts/test-domain.sh` | PASS |
| Activity Evaluator | PASS؛ ۱۷ سناریو |
| Content Validator | PASS؛ ۱۴ محتوای معتبر و ۱۴ نامعتبر |
| Learning Trail | PASS؛ ۵ انتقال حالت |
| Feedback Engine | PASS؛ ۷ راهبرد بازخورد |
| Adaptive Learning | PASS؛ چرخه پیش‌نیاز موجود حفظ شد |
| Interactive Activity Engines | PASS؛ Pairing, Tally, Object transfer/remove, Undo/Reset, Shape, Data Sorting |
| Interaction State Machine | PASS؛ Pause/Resume, Hint, Retry, Validate, Completed |
| Learning Engine | PASS |
| `scripts/validate_contracts.py` | PASS؛ ۲۷ فعالیت، ۷ درس، ۱۸ مهارت، ۱۰ نوع Renderer، ۴۹ Stage slot |
| `scripts/validate_grade1_curriculum_map.py` | PASS؛ ۵ جهان، ۲۵ بخش، ۵۲ مهارت |
| `scripts/validate_lesson_stage_maps.py` | PASS؛ مرجع Vertical Slice، ۷ مرحله |
| `scripts/validate_android_foundation.py` | PASS؛ Static only |
| `scripts/test_local_sqlite_migrations.py` | PASS؛ مسیر v1 تا v5 |
| `scripts/test_visual_assets.py` | PASS؛ ۱۱ تصویر WebP و آیکون PNG |
| `scripts/validate_native_counting_preview.py` | PASS؛ Static only |
| `scripts/test_android_doctor.py` | PASS؛ ۵ تست واحد اسکریپت |

## وضعیت اجرا نشده

- `:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebug`: NOT RUN.
- `:app:connectedDebugAndroidTest`: NOT RUN.
- Compose UI: ۶ test method در سورس هست؛ اجرا نشده.
- Room Instrumentation: ۳۲ test method در سورس هست؛ اجرا نشده.
- Android Runtime, installation, navigation, Crash/ANR, TalkBack و screenshots: NOT RUN.

## Stage Acceptance

از ۴۹ جایگاه، ۲۱ مورد به فعالیت موجود متصل‌اند؛ ۷ مورد فقط زمینه‌سازی ورود، ۷ مورد مرور خلاصه Evidence و ۱۴ مورد هنوز فعالیت مستقل ندارند. فایل CSV تمام جایگاه‌ها را جداگانه ثبت می‌کند. این نتیجه معیار «هیچ Stage خالی نباشد» را پاس نمی‌کند.

## هشدار محفوظ

چرخه `MA-G1-CNT-006 -> MA-G1-NUM-008 -> MA-G1-CNT-006` در Skill Graph وجود دارد و به‌صورت خودکار تغییر داده نشد؛ نیازمند تصمیم متخصص است.

**وضعیت کلی QA: Domain/Contract Static PASS؛ Android Build و Runtime BLOCKED/NOT RUN.**
