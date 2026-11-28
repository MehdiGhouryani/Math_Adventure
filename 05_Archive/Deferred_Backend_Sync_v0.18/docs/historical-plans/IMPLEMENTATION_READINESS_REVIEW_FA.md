# بازبینی آمادگی ورود به پیاده‌سازی — Math Adventure v0.14

تاریخ: ۲۷ نوامبر ۲۰۲۶  
مبنای بازبینی: بسته v0.13، PDF ریاضی اول کد ۱۰۵ چاپ شانزدهم ۱۴۰۵، MA-01 تا MA-04 جاری، MA-05/MA-06 و قراردادهای افزوده‌شده.

## تصمیم اجرایی

**GO مشروط برای شروع کدنویسی Foundation و Pilot Slice محلی؛ NO-GO برای انتشار عمومی/Production و اعلام MVP کامل.**

این یعنی تیم می‌تواند از ساخت مخزن، CI، Android shell، Backend skeleton، migration، احراز هویت آزمایشی و سه نمونه Activity اصیل Pilot با دو renderer پایه شروع کند. اما تولید انبوه محتوا، برچسب قطعی تسلط، OTP واقعی، میزبانی Production و Release عمومی باید تا عبور از دروازه‌های آموزشی، حقوقی و عملیاتی متوقف بماند.

## چرا شروع فنی اکنون ممکن است؟

- محدوده MVP و خارج از محدوده در MA-01 مشخص است.
- MA-02 پیش‌نویس منبع‌محور با ۲۵ بخش و ۵۲ شناسه مهارت از PDF دریافت‌شده وجود دارد؛ Pilot فنی به CNT-001، CNT-002 و PAT-001 محدود می‌شود.
- MA-03/MA-04 جریان UX و طراحی پایه را تعریف کرده‌اند؛ موارد High-Fidelity و ماسکات هنوز بازند، بنابراین UI می‌تواند با token و placeholder اصیل آغاز شود.
- MA-05 معماری، مرزهای لایه‌ای، Room/Outbox/WorkManager، API، داده و امنیت را مشخص می‌کند.
- MA-06 بک‌لاگ، DoD، QA matrix و release gates را فراهم می‌کند.
- قرارداد OpenAPI، JSON Schema، نمونه Pilot، مدل SQL پایه و validator قابل اجرا در بسته هستند.

## وضعیت تصمیم‌ها

| موضوع | خط مبنا | وضعیت تصمیم |
|---|---|---|
| Android / Kotlin / Compose | انتخاب محصول | تثبیت‌شده از MA-01 |
| One Gradle module initially | ساده‌سازی MVP | پیشنهاد فنی؛ ADR-002 |
| Room local-first | حفظ پاسخ و session | پیشنهاد فنی؛ ADR-003 |
| WorkManager + Outbox | همگام‌سازی پایدار و idempotent | پیشنهاد فنی؛ ADR-003 |
| NestJS Modular Monolith | Backend واحد با مرز دامنه | پیشنهاد فنی؛ ADR-004 |
| PostgreSQL | دیتابیس رابطه‌ای | پیشنهاد فنی؛ ADR-004 |
| Next.js CMS | ابزار داخلی محتوا | پیشنهاد فنی؛ ADR-004 |
| REST/OpenAPI | قرارداد مشترک | پیشنهاد فنی؛ ADR-005 |
| OTP provider/host region | بسته به بازار و مقررات | باز؛ ADR-006 و پیش از Production |
| Mastery policy | فقط evidence در Pilot | تأیید آموزشی لازم |
| Mascot / High-Fidelity | قابل آغاز با placeholder | بازبینی طراحی لازم پیش از freeze |

## ترتیب شروع

1. مالک فنی و مالک محصول ADRهای پیشنهادی را ثبت/تأیید یا جایگزین کنند.
2. مخزن و CI ایجاد شوند؛ secret scanning، lint، unit test و contract validation روشن شوند.
3. PostgreSQL dev محلی، migrationها، Backend modular skeleton و Fake OTP فقط برای local/test آماده شوند.
4. Android `:app` با Compose theme، Navigation، Room، Repository و empty/loading/error/offline states ساخته شود.
5. Activity Registry محدود به `count_objects` و `continue_pattern` در Pilot؛ پاسخ‌سنج و Hint flow در Domain unit-test شوند.
6. سومین activity مهارت PAT-001 و دو فعالیت CNT-001/CNT-002 در bundle اصیل اجرا شوند.
7. Attempt + Outbox در یک Room transaction ذخیره و با WorkManager در حالت قطع/وصل شبکه sync شوند.
8. Parent report فقط از evidence ساخته شود؛ تا تصویب policy از labelهای قطعی mastery خودداری شود.

## دروازه‌های مسدودکننده

| دروازه | لازم برای | وضعیت |
|---|---|---|
| راهنمای تدریس/منابع مکمل و مرز جلدها | ادعای پوشش کامل پایه اول | دریافت نشده / باز |
| تأیید آموزگار روی skill map و Pilot | تأیید آموزشی و تولید انبوه | باز |
| تأیید حقوق رسانه/متن/صوت | انتشار محتوا | هر asset باید جداگانه ثبت شود |
| بازار هدف، میزبانی، OTP و سیاست داده | Production | باز |
| مالکیت و نقش‌های CMS / MFA | CMS Production | قابل تعریف؛ تنظیم نهایی باز |
| آزمون با کودک/والد | تصمیم UX و Pilot واقعی | انجام نشده |
| ماسکات و High-Fidelity | قفل UI نهایی | باز |

## تعریف «آماده شروع کدنویسی»

تمام قراردادهای نمونه با `python scripts/validate_contracts.py` اعتبارسنجی می‌شوند؛ backlog dependencyها resolve است؛ migrationها در PostgreSQL dev تست می‌شوند؛ ابزارهای stable در Version Catalog/lockfile pin می‌شوند؛ و حداقل یک CI green build روی branch اولیه موجود است. این موارد bootstrap هستند و با تأیید نهایی ADRها تکمیل می‌شوند.

## تعریف «آماده انتشار»

محتوای کل محدوده رسمی پایه اول با منابع کامل تطبیق و توسط آموزگار بازبینی شده باشد؛ retention/deletion و consent تصویب شده باشد؛ OTP و منطقه میزبانی عملیاتی باشند؛ امنیت، backup/restore، accessibility و user study پاس شوند؛ release و rollback قابل اثبات باشد.

## محدودیت این سند

این بازبینی کد Android/Backend را تولید یا اجرا نکرده است. این بسته، قراردادها و برنامه آماده شروع پیاده‌سازی را تحویل می‌دهد؛ صحت runtime تنها بعد از ساخت repository و اجرای تست روی emulator/device و سرویس واقعی قابل تأیید است.


## جزئیات Pilot Runtime
سه نمونه فعالیت Pilot به سه مهارت `MA-G1-CNT-001`، `MA-G1-CNT-002` و `MA-G1-PAT-001` متصل‌اند؛ برای اجرای آن‌ها در اولین برش فقط دو renderer پایه `count_objects` و `continue_pattern` لازم است. سایر Activity typeهای registry در این Pilot پیاده‌سازی نمی‌شوند.
