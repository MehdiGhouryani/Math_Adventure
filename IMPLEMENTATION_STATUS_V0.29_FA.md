# وضعیت پیاده‌سازی Math Adventure — v0.29.0

تاریخ: ۲۷ نوامبر ۲۰۲۶

## وضعیت کلی

این نسخه یک Major Implementation Milestone جزئی/قابل ادامه برای جهان اول است، نه اعلام تکمیل همه معیارهای پذیرش مأموریت. ۷ درس و ۲۷ فعالیت Runtime در پنج بخش کاری ۱ تا ۵ ایجاد شده‌اند و ۱۸ شناسه مهارت در سطح فعالیت پوشش دارند. همه محتوا Draft است و باید آموزگار بازبینی کند.

## Gate status

| Gate | وضعیت | شرح |
|---|---|---|
| Gate 0 — Baseline و قرارداد | PASS | ساختار، اسناد مرجع، محدودیت Wrapper/SDK، Room v5 و قراردادهای موجود بررسی شدند. |
| Gate 1 — رفع P0 و Reference Lesson | PASS با دامنه قابل تست | پرسش برابر بودن مجموعه‌ها، مصرف asset/layout شمارش، قرارداد ترتیب مستقل لمس، layout پراکنده و مختصات شبکه اصلاح شدند؛ Domain و Validator PASS. |
| Gate 2 — Shared Lesson Engine | PARTIAL | Shared components، TTS fallback، Hint/Feedback/Retry، Pause/Resume و Evidence UI افزوده/متصل شدند؛ Runtime Compose Compile و تست دستگاه هنوز اجرا نشده‌اند. |
| Gate 3 — محتوای جهان اول | PARTIAL | ۷ درس و ۲۷ فعالیت با پوشش ۱۸ مهارت و Trace ساخته شده‌اند؛ همه Draft هستند و چند خانواده تعامل هنوز کامل دست‌ورزی/تألیف آزاد نیستند. |
| Gate 4 — Progress، persistence، صدا و شواهد | PARTIAL | اتصال به Pack-level Room v5 progress/evidence و شروع درس از نقشه انجام شد؛ Schema حفظ شد. TTS وابسته به پشتیبانی فارسی دستگاه است؛ شواهد به معنی Mastery نیستند. |
| Gate 5 — QA و بسته‌بندی | PARTIAL | تست‌های Python/Domain/SQLite/Static/Assets PASS؛ Android Build و Runtime QA به‌علت پیش‌نیازهای محیطی انجام نشد. بسته سورس کامل تولید می‌شود، APK ندارد. |

## قابلیت‌های پیاده‌سازی‌شده

1. ۷ درس با `lessonId`های مستقل و ۲۷ Activity ID حفظ/افزوده‌شده.
2. ۱۸ Skill ID هدف در سطح فعالیت، با مهارت‌های قابل تفکیک در Attempt/Evidence mapping.
3. ۱۰ Renderer ثبت‌شده: شمارش، الگو، مقایسه، همسایه عددی، جمع عینی، تفریق عینی، جدول داده، شکل، مسئله داستانی و دسته‌بندی.
4. Stage Map هفت‌مرحله‌ای و Source Trace در هر درس؛ هر فعالیت به Stage مربوط نگاشت شده است.
5. UI معرفی درس، نقشه بخش‌های اول تا پنجم، جریان فعالیت و انتقال بین درس‌ها.
6. shared components برای عنوان/پیشرفت، ماسکات، صوت، hint، feedback، انتخاب معنایی، retry، pause/resume، نتیجه و evidence.
7. نمایش‌های تخصصی پنج‌خانه، انگشتان دو دست، شمارش پراکنده، تشخیص سریع، نقطه‌های ساخت شکل، pattern strip، جدول/چوب‌خط و دسته‌بندی.
8. Progress و شواهد سطح Pack از Room v5 خوانده می‌شوند؛ Review Mode مستقل باقی می‌ماند.
9. CSVهای بخش/مهارت و Curriculum Map با Runtime pack همگام شده‌اند.

## اصلاحات P0

- CompareSets برای مجموعه برابر دیگر پرسشی با پیش‌فرض «بیشتر/کمتر» در متن دستور ندارد؛ متن بی‌طرفانه و prompt قابل مقایسه است.
- CountTotal دارایی `leaf.token` و layoutVariant جدید را در Renderer مصرف می‌کند.
- CountSequence با انتخاب یکتای اشیا ارزیابی می‌شود؛ ترتیب لمس معیار پاسخ نیست.
- `scattered-not-overlapping` چیدمان پراکنده واقعی می‌گیرد، نه Grid ثابت دو ستونه.
- ShapeGridBuilder شناسه legacy نقاط مانند `p00` و نقاط فرمت جدید را می‌خواند.
- ورودی اشیای شمارش بعد از پاسخ درست غیرفعال می‌شود.

## معماری و داده

- Room همچنان version 5 است؛ Schema و Migration جدیدی افزوده نشده.
- Main Learning progress و Review attempts جدا هستند.
- Progress کامل‌شده و Evidence از Attemptهای ذخیره‌شده در Pack/Release جمع‌آوری می‌شوند.
- هیچ درصد/امتیاز/Rank یا Mastery threshold جدید ساخته نشده است.
- Skill Graph cycle موجود `CNT-006 ↔ NUM-008` حفظ شده تا آموزگار/مالک محتوا تصمیم بگیرد.

## موارد ناقص

- هر درس هفت Stage را در Stage Map دارد، ولی هنوز هفت تعامل مستقل برای تمام Stageها پیاده نشده است.
- `PairingBoard` نمایش دیداری جفت‌هاست؛ اتصال تعاملی جفت‌به‌جفت کامل نشده.
- DataGrid/Tally عمدتاً برای خواندن/تفسیر داده آماده‌اند؛ ابزار آزاد ساخت/ویرایش جدول و چوب‌خط کامل نشده.
- مدل جمع/تفریق نمایش عینی و پاسخ عددی دارد؛ جابه‌جایی آزاد اشیا روی صفحه هنوز وجود ندارد.
- تست Compose، Room instrumentation، APK install، TalkBack و چیدمان واقعی دستگاه انجام نشده‌اند.
- محتوا به بازبینی آموزگار نیاز دارد و منبع چاپی اولیه در ZIP موجود نیست.

## نسخه

`VERSION.txt`: `0.29.0` · Android `versionName=0.29.0`, `versionCode=29`.
