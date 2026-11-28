# وضعیت پیاده‌سازی v0.37.0 — Stage-canonical Activity Flow

## محدوده

این بسته اولین بستهٔ اجرایی از برنامهٔ تثبیت پایهٔ اول است. دامنه به اصلاح جریان Stage/Activity و جلوگیری از مزاحمت بصری صحنهٔ داستان در محیط Activity محدود مانده است؛ گسترش محتوای پایهٔ اول و بازطراحی گستردهٔ UI/UX در بسته‌های بعدی انجام می‌شود.

## تغییرات واقعی سورس

1. `LessonActivityOrdering.kt` اضافه شد. `stageMap` و ترتیب `activityIds` داخل هر مرحله منبع canonical ترتیب اجرا هستند.
2. `PilotContentRepository.loadPack()` اکنون ابتدا Activityهای هر درس را Decode می‌کند، سپس با ترتیب هفت Stage آن‌ها را مرتب می‌کند. برای درس‌های بدون StageMap ترتیب قبلی حفظ می‌شود.
3. `ActivityContentValidator` پوشش کامل و بدون تکرار Activityها در StageMap، تطابق `stageId`، و برابری ترتیب `LessonContent.activityIds` با توالی StageMap را بررسی می‌کند.
4. `EarlyStageScene` از Activity canvas حذف شد. صحنهٔ داستانی در Lesson Intro و Story Card همچنان وجود دارد.
5. `LessonActivityOrderingTest`، آزمون asset integration و `scripts/test_stage_activity_order.py` افزوده شدند. تست Python به GitHub Actions اضافه شد.
6. نسخه Android و Content Release به 0.37.0 ارتقا یافتند.

## علت تغییر ترتیب

شش درس از هفت درس در JSON خام ترتیب‌هایی داشتند که با توالی مرحله‌ای MA-02 سازگار نبودند. نمونهٔ روشن، درس `g1-pattern-001` بود که در آرایهٔ منبع با `learning_transfer` آغاز می‌شد. ترتیب جدید از StageMap تولید می‌شود و در هر درس یک توالی یکتا می‌سازد.

## تست‌های اجراشده

| بررسی | نتیجه |
|---|---|
| `validate_contracts.py` | PASS — 41 فعالیت، 49 رکورد مرحله |
| `validate_world1_stage_content.py` | PASS — 7 درس، 49 مرحله |
| `validate_student_text_density.py` | PASS |
| `validate_grade1_curriculum_map.py` | PASS — 25 بخش، 52 مهارت |
| `test_android_doctor.py` | PASS — 5 تست |
| `test_local_sqlite_migrations.py` | PASS |
| `test_visual_assets.py` | PASS — 11 دارایی اصلی و 8 صحنه |
| `test_stage_activity_order.py` | PASS — پوشش دقیق 7 درس / 41 فعالیت |
| `validate_android_foundation.py` | PASS پس از همگام‌سازی VERSION.txt با 0.37.0 |
| Gradle / Compose build | NOT RUN / محیط ساخت ناقص |

## محدودیت‌ها و موارد باز

- تست‌های JUnit/Android Instrumentation در این محیط اجرا نشدند؛ تست‌های مربوطه به سورس اضافه شده‌اند.
- Gradle Wrapper JAR و Android SDK در محیط بارگذاری‌شده فراهم نیستند؛ APK تولید نشده است.
- محتوای تمام فعالیت‌ها و 49 Stage همچنان Draft و نیازمند بازبینی آموزگار است.
- صحنه‌های داستانی هنوز برای نمایش داستان/معرفی‌اند؛ این بسته ادعای تولید تصاویر اختصاصی برای تک‌تک 41 فعالیت ندارد.
- Sessionهای قبلی v0.36 در Room حذف نمی‌شوند، اما release جدید آن‌ها را به‌صورت خودکار resume نمی‌کند؛ شناسهٔ release جدید جلوی جابه‌جایی index و نمایش فعالیت اشتباه را می‌گیرد.

## معیار خروج

- [x] ترتیب هر فعالیت از StageMap استخراج می‌شود.
- [x] هر فعالیت دقیقاً یک پیوند مرحله‌ای دارد.
- [x] فعالیت با Stage ناسازگار رد می‌شود.
- [x] تست خودکار پوشش و ترتیب به CI افزوده شده است.
- [x] تصویر صحنه از Activity canvas حذف شده است.
- [ ] اجرای واقعی Gradle/Compose و Android instrumentation روی محیط دارای SDK.
- [ ] QA روی دستگاه واقعی و بازبینی آموزگار.
