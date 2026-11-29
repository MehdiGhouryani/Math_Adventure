# گزارش یکپارچهٔ QA، Build و Runtime — Math Adventure v0.37.0

تاریخ ممیزی: 2026-11-29  
وضعیت: **بسته‌شدن فنی فاز ۲ — PASS**  
Baseline کد آزموده‌شده روی `main`: `4522dc09230861b10b86afff4ebc4ef5117f384f`

## نتیجهٔ قطعی CI

| Workflow / مرحله | نتیجه |
|---|---|
| Contracts و Repository Checks | PASS — [Run 46280245100](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46280245100) |
| Android JVM Unit Tests | PASS |
| AndroidTest Kotlin Compilation | PASS |
| Android Debug Build و APK | PASS |
| Emulator Instrumentation | **PASS — 35/35 تست** |
| Android Workflow (هر دو Job) | PASS — [Run 46280245128](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46280245128) |

خلاصهٔ رسمی AndroidJUnitRunner: `OK (35 tests)` و `ANDROID INSTRUMENTATION SUMMARY: OK (35 tests)`. تست‌ها روی Emulator با API 30، معماری x86_64 و TCG اجرا شدند. Artifact لاگ Instrumentation نیز با موفقیت ذخیره شد.

### وضعیت کامیت مبنا و اصلاحات CI

در کامیت درخواستی `432449fb`، Contracts موفق بود و Android Build/Unit Tests موفق بودند؛ اما از ۳۵ تست Instrumentation، دو تست شکست داشتند. دو ایراد ریشه‌ای عبارت بودند از:
- Fixture بازیابی Feedback، نشست را از Activity اول آغاز می‌کرد، درحالی‌که تست قصد ثبت پاسخ برای یک Activity بعدی را داشت.
- تست مرتب‌سازی چندآیتمی، دکمهٔ Submit را بدون اسکرول‌کردن به محدودهٔ قابل‌نمایش لمس می‌کرد.

Fixture با `startActivityIndex` صحیح اصلاح شد؛ تست Compose نیز داخل والد اسکرول‌پذیر اجرا می‌شود و پیش از کلیک، Submit را با `performScrollTo()` به viewport می‌آورد. import نامعتبر `onNode` نیز از مسیر تست حذف شد. نتیجهٔ نهایی روی `4522dc09` برابر ۳۵ از ۳۵ PASS است.

## Toolchain نهایی فاز ۲

| مؤلفه | نسخه / وضعیت |
|---|---|
| Android Gradle Plugin | 9.3.3 |
| Gradle Wrapper | 9.7.0 |
| Kotlin | 2.4.20 |
| KSP | 2.3.14 |
| JDK | 17 |
| Android SDK Platform | 37 |
| Android Build Tools | 36.0.0 |
| Room | 2.8.5 |
| Compose BOM | 2026.09.00 |

Wrapper JAR رسمی Gradle دریافت و SHA-256 آن بررسی می‌شود؛ launcher، مجوز اجرایی و اسکریپت Doctor با نسخهٔ Toolchain همگام شده‌اند. CI Emulator نیز به preflight مستقل، اجرای Instrumentation با ADB و تنظیم TCG برای Runnerهای میزبانی‌شده مجهز شده است.

## تجمیع تغییرات و اصلاحات فاز ۲

| حوزه | تغییرات اصلی |
|---|---|
| Toolchain و Build | پین‌کردن نسخه‌های منتشرشده و سازگار AGP/Gradle/Kotlin/KSP، همگام‌سازی Wrapper و checksum، رفع خطاهای Kotlin و حفظ مجوز اجرایی launcher |
| GitHub Actions | اصلاح مسیر SDK، Doctor محیط، preflight شبیه‌ساز، TCG fallback، ساخت APKهای Instrumentation پیش از Emulator و اجرای مستقیم AndroidJUnitRunner با ADB |
| Learning Engine | محافظت در برابر نتیجه‌های asynchronous دیررس در state machine، پشتیبانی از resume پس از Pause، محدودسازی Undo history به ۴۰ و event trace به ۱۰۰ مورد |
| Compose و Content | اصلاح lifecycle state بردهای Combine/Remove، اعتبارسنجی برچسب‌های Pattern و گزینه‌های Story، بهبود accessibility و تست تعامل بردها |
| Local Persistence | تثبیت Room v5 برای Session، Attempt، Completion، Interaction Draft و Review Draft؛ حفظ جداسازی Review از نشست اصلی |
| Regression Tests | افزودن/تکمیل تست‌های JUnit، تست‌های Migration و Instrumentation برای بازیابی Feedback، پیش‌نویس‌ها، Undo و تعامل‌های UI |

کامیت‌های شاخص تجمیعی شامل `15e253cb`، `0144cc4f`، `063adf47`، `f4346ddb`، `a7d66e75`، `55f305b0`، `576a2101`، `37fda1b6` و اصلاح CI در `432449fb` هستند. اصلاحات نهایی تست در `d709d60d`، `4cb6fd4d`، `d5b0cdee` و `4522dc09` ثبت شده‌اند.

## ممیزی data/local و PilotProgressRepository

**نتیجه: باگ واقعی در لایهٔ Production که نیازمند تغییر این ممیزی باشد پیدا نشد.**

- عملیات چندجدولی و مسیرهای read-modify-write در Repository با `database.withTransaction` انجام می‌شوند؛ از جمله `startOrResume`، `normalizeLatestSession`، `startNewSession`، `recordAttempt`، `recordReviewAttempt` و تغییرات Draft/Session.
- ثبت Attempt، Completion، حذف/ثبت Draft و به‌روزرسانی Session در یک تراکنش انجام می‌شود. شمارندهٔ Completion فقط در صورت درج جدید رکورد افزایش می‌یابد.
- کلیدهای اصلی مرکب در `completed_activities` و `activity_drafts` و Foreign Keyهای Cascade، از تکثیر Completion و باقی‌ماندن دادهٔ وابسته به Session حذف‌شده جلوگیری می‌کنند.
- `review_attempts` و `review_drafts` عمداً از Session اصلی جدا هستند.
- زنجیرهٔ Migration از v1 تا v5 پیوسته است: v1→v2→v3→v4→v5. تست‌های Instrumentation مهاجرت نسخه‌های ۱، ۲، ۳ و ۴ به v5 و حفظ Attemptها را بررسی می‌کنند؛ تست SQLite مستقل CI نیز PASS است.
- بازیابی پس از بستن و بازکردن دیتابیس، از جمله Draft و Feedback در ViewModel، تست شده است. آزمون اختصاصی force-stop سیستم‌عامل به‌صورت جداگانه اجرا نشده است.

## ممیزی Source Set تست‌ها

- ۱۰ فایل قدیمی `*Checks.kt` در ریشهٔ `src/test/` وجود دارد؛ این فایل‌ها کلاس JUnit یا annotation از نوع `@Test` ندارند و harness قدیمی/مستقل هستند.
- ۹ فایل تست JUnit در مسیر استاندارد `src/test/java/...` قرار دارند.
- تداخل یا کشف تکراری JUnit/Gradle مشاهده نشد. حذف یا ادغام فایل‌های قدیمی ریسک فاز ۲ ندارد، اما چون لازم نیست و harness جداگانه‌ای دارد، پاک‌سازی ساختاری به فاز ۳ موکول می‌شود.

## APK نهایی

Artifact: `math-adventure-debug-apk` در [Android Actions Run](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/46280245128)  
SHA-256 فایل APK:

```
1da9a1015dc9756eb974235760ed9e7acf0ccfc14cf1815f24da22adc5416cc0
```

این مقدار با checksum داخل Artifact تطبیق داده شد.

## موارد باز، خارج از شرط PASS فاز ۲

1. پوشهٔ `android/app/schemas/` فعلاً فقط README دارد و Snapshotهای JSON نسخه‌دار Room در مخزن نیستند. تست Migration فعلی موفق است، اما تولید و بازبینی Snapshot نسخهٔ v5 و حفظ تاریخچهٔ Schema باید پیش از تغییرات بعدی دیتابیس در فاز ۳ انجام شود.
2. ۴۱ Activity و ۴۹ Stage محتوای World 1 هنوز Draft هستند و به بازبینی آموزگار نیاز دارند.
3. TalkBack، Font Scale، RTL focus، Reduce Motion و عملکرد روی دستگاه Android واقعی هنوز تأیید میدانی نشده‌اند.

**جمع‌بندی:** معیارهای فنی Build، Unit Tests، Contracts و ۳۵ تست Emulator فاز ۲ روی baseline فوق همگی PASS هستند. این اعلام، بسته‌شدن فنی فاز ۲ است و به‌معنای تأیید انتشار نهایی محصول یا محتوای آموزشی نیست.
