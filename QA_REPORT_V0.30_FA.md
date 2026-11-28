# گزارش QA — Math Adventure v0.30.0

## دامنه
مبنای QA سورس استخراج‌شده از `MathAdventure_v0.29.0.zip` است. نسخه محصول به 0.30.0 تغییر یافته است. تست‌های زیر در محیط authoring اجرا شده‌اند؛ تست Static/Python/Kotlin خالص معادل Compile اندروید یا اجرای UI روی دستگاه نیستند.

## نتایج PASS اجراشده

| آزمون | نتیجه واقعی | توضیح |
|---|---|---|
| `android/scripts/test-domain.sh` | PASS | دسترس‌پذیری متنی، ۱۷ سناریوی Evaluator، ۱۴ محتوای معتبر و ۱۴ نامعتبر، Learning Trail، Feedback، Adaptive و Interactive Engines |
| `scripts/validate_contracts.py` | PASS | ۲۷ فعالیت، ۱۰ Renderer، تمام ۱۸ Skill ID هدف و قراردادهای پاسخ/محتوا |
| `scripts/validate_grade1_curriculum_map.py` | PASS | ۵ جهان، ۲۵ بخش و ۵۲ مهارت؛ Traceهای Pilot سازگار |
| `scripts/validate_lesson_stage_maps.py` | PASS | Stage Map هفت‌مرحله‌ای موجود در Vertical Slice |
| `scripts/validate_android_foundation.py` | PASS | اتصال ایستای Local-First، ۲۷ فعالیت/۷ درس/۱۰ Renderer، Room v5 و تست‌های تازه |
| `scripts/test_local_sqlite_migrations.py` | PASS | زنجیره v1→v5 و حفظ Attemptها/تفکیک Draftهای Review |
| `scripts/test_visual_assets.py` | PASS | ۱۱ تصویر WebP بدون افت و PNG آیکون لانچر |
| `06_Prototype/test_g1_counting_vertical_slice.py` | PASS | تست محلی Python برای مسیر هفت‌مرحله‌ای نمونه، شمارش مستقل از ترتیب و اندازه‌های Prototype |
| `scripts/test_android_doctor.py` | PASS | ۵ تست محیطی Python |
| Stage Status UI static contract | PASS | اتصال LessonStageProgress به صفحه فعالیت و تمایز Stage بدون Activity در Static Foundation validator |
| `bash -n android/scripts/bootstrap-gradle-wrapper.sh` | PASS | Syntax اسکریپت bootstrap |
| GitHub Actions YAML parse | PASS | YAML ساختار Workflow parse شد؛ به معنی اجرای jobها نیست |
| Kotlin UI source parser inspection | PASS محدود | پس از یکپارچه‌سازی declarationهای تکراری `toPersianDigits`، parser diagnostics نحوی برای چهار فایل UI دیده نشد؛ Android/Compose classpath موجود نبود و Compile محسوب نمی‌شود |
| `zip -T` و SHA-256 بسته | در زمان بسته‌بندی ثبت می‌شود | اعتبار ساختار و تمامیت فایل تحویلی |

هشدار از پیش موجود Skill Graph بدون تغییر محفوظ است: `MA-G1-CNT-006 → MA-G1-NUM-008 → MA-G1-CNT-006`. این چرخه به تصمیم متخصص نیاز دارد و خودکار اصلاح نشده است.

## تست‌های تعریف‌شده ولی اجرا‌نشده

| آزمون | وضعیت |
|---|---|
| `:app:testDebugUnitTest` از طریق Gradle | NOT RUN؛ Gradle/Wrapper/SDK محلی کامل نیست |
| ۵ تست جدید Compose UI در `DomainActivityBoardsTest` | NOT RUN؛ به APK/Emulator نیاز دارد |
| ۲۳ تست موجود/توسعه‌یافته Room Instrumentation در `PilotProgressPersistenceTest` | NOT RUN؛ منبع تست موجود است اما Emulator اجرا نشده |
| `:app:connectedDebugAndroidTest` | NOT RUN |
| `assembleDebug` | BLOCKED |
| نصب و اجرای APK | NOT RUN؛ APK ساخته نشده |
| TalkBack و Focus Navigation واقعی | NOT RUN |
| Font Scale 1.0/1.3/1.6 و عرض‌های 320/360/375/411dp در دستگاه | NOT RUN؛ تست UI واقعی در این محیط ممکن نبود |
| Screenshot مسیر Home تا Result | NOT RUN؛ هیچ تصویر ساختگی به‌عنوان Screenshot ارائه نشده است |

## وضعیت پذیرش تعاملی
- Domain engineهای Pairing، Tally، Object manipulation و Shape selection با Kotlin CLI تست شده‌اند.
- تست‌های Compose UI برای پنج خانواده نوشته شده‌اند اما اجرا نشده‌اند؛ نوار Stage Status نیز از نظر Static اتصال/قرارداد بررسی شده و اجرای واقعی Compose ندارد؛ صحت نهایی layout، semantics و callbackها تا اجرای Emulator تأییدشده نیست.
- Tally گروه‌های پنج‌تایی را با چهار خط و خط مورب پنجم بازنمایی می‌کند.
- در Data Grid، تغییر شمارش دسته از طریق خانه‌ها و +/- انجام می‌شود؛ Drag و دسته‌بندی آزاد اشیای منفرد هنوز کامل نیست.

## نتیجه QA
**نتیجه کلی: PARTIAL — Domain و Static QA موفق؛ Android Compile/Runtime QA مسدود/تأییدنشده.**

هیچ PASSی برای Build، APK، Emulator، TalkBack یا Compose runtime اعلام نمی‌شود. موارد باز در `IMPLEMENTATION_STATUS_V0.30_FA.md` و `UPDATED_EXECUTION_BACKLOG_FA.csv` آمده‌اند.
