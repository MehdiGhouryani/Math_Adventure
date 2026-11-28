# گزارش QA — v0.35.0

## خروجی کنترل‌ها

| کنترل | نتیجه | دامنه |
|---|---|---|
| Contract validation | PASS | ۴۱ Activity، ۴۹ Stage، ۳۵ پیوند فعالیتی |
| Curriculum map | PASS | ۵ جهان، ۲۵ بخش، ۵۲ مهارت |
| Lesson stage maps | PASS | Stage Map و schema مرجع |
| Stage content | PASS | ۷ درس، ۴۹ محتوای Draft، ۴۱ Activity |
| Android foundation static | PASS | ساختار local-first/Room و فایل‌های asset |
| SQLite migrations | PASS | زنجیره v1 تا v5 و حفاظت داده |
| Visual assets | PASS | ۱۱ تصویر WebP و آیکون PNG |
| Android Doctor tests | PASS | ۵ تست از ۵ |
| Domain/Interaction engines | PASS | evaluator، hint، feedback، adaptive، pairing/tally/object/shape/sort/state machine |
| Counting browser prototype | PASS | مسیر هفت‌مرحله‌ای و 320/360/390px |
| Stage UX refresh prototype | PASS | story collapse، count tap order، Undo، gating، feedback، visual pattern، 320/360/375/390/411px |
| JSON validation | PASS | سه Pilot Pack |
| Android compile | NOT RUN | Wrapper/SDK unavailable؛ parser-only probe compile نیست |
| Compose/Room instrumentation | NOT RUN | Android SDK/Emulator unavailable |
| Android Runtime | NOT RUN | APK وجود ندارد |

## مشاهده UX
- Journey strip واحد جای نمایش‌های تکراری را گرفت؛ ۷ marker معنایی و وضعیت Stage جاری دیده می‌شود.
- روایت/Hint از حالت متن حجیم پیش‌فرض به بخش بازشونده تبدیل شد.
- گزینه‌های Pattern دارای Glyph/شماره گزینه و متن‌اند؛ IDهای مرکب به‌شکل نادرست به drawable شکل تبدیل نمی‌شوند.
- شمارش بصری، نوبت شمارش را روی شیء نشان می‌دهد و از نظر تعاملی order-independent می‌ماند.
- CTA پایین صفحه ثابت و در حالت ناکامل disabled باقی می‌ماند؛ gating پاسخ حفظ شد.
- browser prototype در عرض‌های هدف overflow افقی نداشت.

## محدودیت و هشدار
- UI prototype screenshots، تصویر Compose یا runtime Android نیست.
- تست Playwright فقط prototype مستقل را اجرا می‌کند.
- Compose tests تازه تا زمان نصب SDK اجرا نشده‌اند.
- TalkBack، Font Scale، Reduce Motion، RTL focus و interaction keyboard/IME روی دستگاه بررسی نشده‌اند.
- تست کودک/والد/آموزگار وجود ندارد؛ جذابیت و usability از نظر کاربر واقعی هنوز تأیید نشده‌اند.
- Stage content همچنان Draft و نیازمند بازبینی آموزگار پایهٔ اول است.
- چرخه Skill Graph `MA-G1-CNT-006 ↔ MA-G1-NUM-008` حفظ و برای بازبینی متخصص علامت‌گذاری شده است.
