# ترتیب اجرایی شروع پیاده‌سازی — Math Adventure v0.14

این سند، مسیر شروع را از اولین مخزن تا اولین Pilot قابل اجرا مشخص می‌کند. موارد این سند برنامه‌اند؛ به‌معنای وجود کد یا سرویس آماده در بسته نیستند.

## قبل از اولین PR
1. برگه `TECHNICAL_DECISION_SIGNOFF_FA.md` تکمیل و ADRهای لازم تأیید شوند.
2. نام مخزن، شناسه package اندروید، مالکیت repository و branch strategy ثبت شوند.
3. secrets و متغیرهای محیطی فقط از secret manager یا فایل محلی خارج از Git خوانده شوند.
4. منبع پایه‌ای مجاز Pilot و assetهای تألیفی در manifest ثبت شوند؛ PDF کتاب و تصویر/متن عین کتاب به assets کپی نشود.

## ترتیب PRهای پیشنهادی

| PR | محدوده | خروجی قابل بازبینی | معیار پذیرش |
|---|---|---|---|
| PR-001 | Repository foundation | پوشه‌های `android/`, `backend/`, `cms/`, `contracts/`, `ops/`، README، CODEOWNERS، PR template، `.gitignore` | clone تازه و راه‌اندازی مستند؛ هیچ secret یا فایل build وارد Git نیست |
| PR-002 | Toolchain and quality | Gradle Version Catalog، JDK/SDK pin، Node lockfile، format/lint/test commands | اجرای محلی و CI با نسخه‌های یکسان و بدون `latest` پویا |
| PR-003 | Contract gate | اتصال OpenAPI و Activity JSON Schema به CI و اجرای `scripts/validate_contracts.py` | تغییر ناسازگار در schema یا قرارداد در CI شکست می‌خورد |
| PR-004 | Backend foundation | NestJS skeleton، health endpoint، config validation، PostgreSQL connection، migration framework | health check و migration روی DB موقت/CI پاس شوند؛ fake OTP فقط local/test |
| PR-005 | Android foundation | یک `:app` با Compose، theme/token، Navigation، DI، Room اولیه، loading/error/offline state | build تمیز، launch در emulator، Room migration test و UI smoke test |
| PR-006 | Identity and profiles | challenge/verify adapter، session handling، child profile CRUD و Parent Gate | ownership/IDOR، expiry، rate limit و logout/refresh تست شوند |
| PR-007 | Learning runtime | Activity Registry whitelist، `count_objects` و `continue_pattern`، answer evaluator، hint و local session | سه نمونه فعالیت Pilot در دو renderer اجرا شوند؛ ناشناخته‌ها fail-safe باشند |
| PR-008 | Local-first and sync | transaction پاسخ+Outbox، WorkManager، batch API، idempotency | force-stop/offline/reconnect باعث از دست‌رفتن یا دوباره‌شماری پاسخ نشود |
| PR-009 | Parent evidence view | projection شواهد و گزارش موقت والد | فقط فرزند متعلق به والد نمایش داده شود؛ هیچ mastery قطعی بدون policy مصوب |

## حدود Pilot Slice
سه نمونه فعالیت برای سه مهارت زیر ساخته می‌شوند:
- `MA-G1-CNT-001` — شمارش یک‌به‌یک اشیای تألیفی.
- `MA-G1-CNT-002` — تشخیص تعداد کل در چیدمان/مثال تازه.
- `MA-G1-PAT-001` — ادامه الگوی تکرارشونده.

برای اولین برش فقط دو renderer پایه لازم است: `count_objects` و `continue_pattern`. مهارت‌های CNT-001 و CNT-002 می‌توانند از renderer شمارش استفاده کنند؛ مهارت PAT-001 از renderer الگو. سایر typeهای schema برای آینده‌اند و نباید در Pilot اولیه بی‌دلیل پیاده شوند.

## معیار پایان Pilot
- کودک می‌تواند با داده تألیفی درس را از ابتدا تا نتیجه طی کند.
- پاسخ و رویداد Outbox در یک تراکنش محلی ثبت می‌شوند.
- پس از force-stop و restart، session قابل بازیابی است.
- با قطع شبکه، تجربه اصلی ادامه می‌یابد؛ پس از بازگشت شبکه eventها idempotent sync می‌شوند.
- والد فقط evidence و وضعیت موقت/توضیح‌پذیر فرزند خود را می‌بیند.
- آزمون‌های domain، repository، contract، API ownership، Compose و E2E سبز هستند.
- هیچ کتابخانه/تصویر/متن/صدای دارای حق نشر بدون مجوز وارد build نشده است.

## کارهایی که عمداً به بعد موکول می‌شوند
- production OTP، ارسال پیامک واقعی و هر کلید سرویس.
- انتخاب hosting region، object storage نهایی، backup و retention production.
- ادعای پوشش کامل پایه اول تا دریافت منابع مکمل/راهنمای تدریس و تأیید آموزگار.
- mastery threshold عددی و برچسب‌های «مسلط/پایدار» تا تصویب آموزشی.
- فریز Mascot و High-Fidelity نهایی تا بسته طراحی تأیید شود.
- میکروسرویس، real-time socket، موتور AI، تحلیل‌های پیچیده و ابزار CMS فراتر از چرخه موردنیاز Pilot.

## خروجی پایان هر PR
- لینک PR و commit SHA.
- فرمان‌های build/test و خروجی CI.
- migration و schema/API تغییرکرده، در صورت وجود.
- اسکرین‌شات یا ویدئوی QA فقط از داده و asset مجاز.
- فهرست تصمیم‌های باز و ریسک‌های تازه.
- به‌روزرسانی وضعیت task در `IMPLEMENTATION_BACKLOG.csv`.

---

## پیشرفت محلی در v0.15

- `PR-001` — ساختار monorepo، قواعد مشارکت، PR template، CI پایه و ignore rules اضافه شده‌اند؛ remote repository/owners هنوز معرفی نشده‌اند.
- `PR-002` — toolchainهای اصلی pin شده‌اند؛ اجرای Gradle/Android در میزبان توسعه واقعی و CI باید تأیید شود.
- `PR-003` — contract validation در workflow و script ریشه اضافه شده است.
- `ANDROID-001` — پوسته Compose و مسیر آزمایشی محلی ایجاد شده؛ Navigation production، ViewModel، loading/error و Room هنوز باز هستند.
- `LEARN-001/002/003` — دو renderer Pilot و domain evaluator اولیه شروع شده‌اند؛ persistence، telemetry/evidence persistence و accessibility QA کامل نیست.

**Next:** اجرای Gradle Sync/Build در میزبان Android، سپس PR-004 Backend foundation و تکمیل Room/session persistence قبل از Outbox/WorkManager.


## وضعیت اجرایی v0.16
- PR-002: Navigation Compose و ViewModel پیاده‌سازی شده‌اند.
- PR-003/PR-004: Room، session/attempt persistence و release-aware resume پیاده‌سازی شده‌اند.
- Build و Instrumentation هنوز در محیط Android SDK دار باید اجرا شوند.
- گام بعدی: اجرای Sync/Build/connected tests و سپس DataStore + Outbox/WorkManager.


## تکمیل v0.18 — Backend first slice
- NestJS 12 service، health/readiness و PostgreSQL migrations افزوده شده‌اند.
- Endpoint `/v1/sync/events:batch` فقط `attempt.recorded` را می‌پذیرد و idempotency سمت سرور دارد.
- برای رفع ابهام امنیتی، payload typeهای فاقد schema در این release رد می‌شوند.
- قبل از فعال‌سازی Android Gateway، Auth issuer/OTP، parent/child CRUD و E2E باید تکمیل شوند.
- Nest build/PostgreSQL CI در محیط شبکه‌دار، gate بعدی است.
