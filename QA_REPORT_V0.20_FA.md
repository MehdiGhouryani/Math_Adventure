# گزارش QA — Math Adventure v0.20.0

تاریخ کنترل: ۲۰۲۶-۱۱-۲۷

## دامنه آزمون
Room/SQLite v4، نگهداری ورودی نیمه‌کاره CountSequence، رفتار reset/attempt/complete و سازگاری مسیر مهاجرت قدیمی.

## آزمون‌های اجراشده

| آزمون | نتیجه | توضیح |
|---|---|---|
| Contract validation | PASS | ۷ فعالیت، ۶ Renderer، ۷ Skill ID، ۵۲ مهارت و ۲۵ بخش |
| Canonical/runtime Pilot Pack parity | PASS | فایل قرارداد و asset اجرایی Android byte-for-byte یکسان‌اند |
| Kotlin domain/content checks | PASS | evaluator، graph، evidence، هفت renderer معتبر و ۱۲ مورد invalid |
| Android local-first static checks | PASS | Room v4 و اتصالات DAO/Repository/ViewModel؛ Backend/Sync فعال نیست |
| SQLite migration exercise | PASS | اجرای DDL تاریخی v1→v2→v3 و v3→v4 |
| Draft schema constraints | PASS | کلید مرکب و cascade حذف نشست |
| JSON/TOML parsing | PASS | قراردادهای فعال و Version Catalog |
| Backlog dependency integrity | PASS | ۳۸ وظیفه با وابستگی معتبر |

## سناریوهای Instrumentation اضافه‌شده ولی اجرا‌نشده
1. بازیابی ترتیب لمس CountSequence پس از بستن و بازکردن دیتابیس، بدون افزایش Attempt.
2. بازیابی انتخاب‌های پاسخ نادرست و بازخورد پس از بازگشایی دیتابیس.
3. حذف draft در همان تراکنش پاسخ صحیح و ثبت Completion.
4. رد شناسه شیء ناشناخته و نوشتن draft برای فعالیت قدیمی.
5. پاک‌سازی draft نشست قبلی با شروع نشست جدید، بدون حذف تلاش‌ها.
6. مهاجرت دیتابیس نسخه ۳ به ۴ و حفظ شواهد قبلی.
7. بازیابی state و feedback نادرست در ViewModel پس از بازگشایی دیتابیس.

## موارد اجرا‌نشده
- Android Gradle Build و تولید APK.
- Room Instrumentation روی Emulator/دستگاه.
- تست Compose UI، TalkBack، font scale و اندازه هدف لمسی.
- Force Stop واقعی برنامه در دستگاه.

## اصلاح‌های حاصل از بازبینی کد
- نوع draft در جریان `SessionObservation` به مدل درست `CountSequenceDraftState` تغییر کرد.
- مقادیر بازیابی‌شده در `startOrResume` با مقدار پیش‌فرض بعدی overwrite نمی‌شوند.
- فایل Pilot Pack داخل Android با قرارداد canonical هفت فعالیتی همگام شد و اعتبارسنج drift به هر دو مسیر اضافه شد.

## حکم QA
**PASS برای اعتبارسنجی مستقل Kotlin/قراردادها/SQLite DDL و برابری قرارداد/Runtime؛ NOT VERIFIED برای Android Build و اجرای دستگاهی.** این گزارش تأیید APK یا آمادگی انتشار نیست.
