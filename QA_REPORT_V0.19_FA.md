# گزارش QA — Math Adventure v0.19.0

تاریخ کنترل: ۲۰۲۶-۱۱-۲۷

## دامنه آزمون
MVP محلی و کودک‌محور: Pilot Pack، Skill Graph، Activity/Content Engine، Room/SQLite، جریان Session/Evidence و ساختار Android.

## نتیجه آزمون‌های اجراشده

| آزمون | نتیجه | توضیح |
|---|---|---|
| Contract validation | PASS | ۷ فعالیت، ۶ Renderer، ۷ Skill ID، ۵۲ مهارت و ۲۵ بخش |
| Kotlin domain checks | PASS | پاسخ‌دهی، Graph، Evidence، Hint snapshot و Registry |
| Content validator checks | PASS | ۷ prompt معتبر و ۱۲ محتوای نامعتبر |
| Android local-first static checks | PASS | Room v3، عدم وابستگی به Backend/WorkManager و جداسازی UI Renderer |
| SQLite migration exercise | PASS | DDL نسخه قدیمی اجرا شد؛ Outbox حذف شد و Session/Attempt باقی ماند |
| Active JSON/TOML parsing | PASS | همه فایل‌های JSON فعال و Version Catalog معتبر |
| Backlog dependency integrity | PASS | ۳۸ وظیفه و تمام Dependencyها حل‌شده |

## آزمون‌های تعریف‌شده ولی اجرا نشده

| آزمون | وضعیت | علت |
|---|---|---|
| ActivityContentValidator JUnit | تعریف شد؛ اجرا نشده | به Gradle Test نیاز دارد |
| Android Gradle Sync/Build | اجرا نشده | Android SDK/Gradle distribution در این محیط در دسترس نیست |
| assembleDebug/APK | اجرا نشده | نیازمند Android SDK و Gradle قابل اجرا |
| Room Instrumentation | اجرا نشده | نیازمند Emulator/دستگاه |
| Compose UI/TalkBack | اجرا نشده | نیازمند Android runtime و بازبینی دستی |

## یافته‌های مهم

1. اعتبارسنج محتوا حالا پاسخ مورد انتظار را با prompt بررسی می‌کند؛ صرف حضور پاسخ در گزینه‌ها کافی نیست.
2. `NumberNeighbor` پاسخ خارج از بازه ۰ تا ۲۰ را رد می‌کند.
3. `CombineGroups` و `RemoveObjects` جواب را از روی مقادیر prompt محاسبه و تطبیق می‌دهند.
4. `CompareSets` برابری/بیشتر بودن را از تعداد واقعی دو مجموعه استخراج می‌کند.
5. Rendererهای UI از Navigation shell جدا شدند و گزینه‌ها در عرض محدود می‌توانند به سطر بعد بروند.
6. Skill Graph چرخه منبعی CNT-006 ↔ NUM-008 را حفظ می‌کند؛ اصلاح خودکار آن ممنوع است.

## ریسک‌های باقیمانده

- کامپایل واقعی Compose و KSP هنوز تأیید نشده است.
- تست‌های Room v3 و رفتار تراکنش روی Android Runtime اجرا نشده‌اند.
- ورودی‌های ناقص چندمرحله‌ای/چندلمسی پس از بسته‌شدن اجباری برنامه ماندگار نیستند.
- محتوای Pilot تألیفی و draft است و نباید به‌عنوان محتوای نهایی/تأییدشده آموزشی منتشر شود.
- دسترس‌پذیری TalkBack، font scale و لمس کودک باید روی دستگاه واقعی آزمون شود.

## حکم QA
**PASS برای آزمون‌های مستقل و استاتیکِ قابل اجرا در این محیط؛ NOT VERIFIED برای Android Build و اجرای دستگاهی.** این گزارش تأیید APK یا آمادگی Production نیست.
