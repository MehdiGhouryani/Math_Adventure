# ADR-019 — مرز Content Pack برای کل برنامهٔ ریاضی پایهٔ اول

**وضعیت:** پذیرفته‌شده برای ادامهٔ توسعهٔ Draft؛ نه تأیید انتشار آموزشی  
**تاریخ:** 2026-12-01  
**مرتبط:** ADR-008، ADR-010، ADR-011، Room v5، `PilotContentRepository`، `PilotSessionViewModel`

## زمینه

در وضعیت فعلی:

- `PilotContentRepository` فقط یک فایل JSON با نام `pilot_pack_01.sample.json` را بارگذاری می‌کند.
- `PilotSessionViewModel` یک `PilotContentPack` و یک فهرست canonical از تمام Activityهای آن را مدیریت می‌کند.
- `PilotSessionEntity` موقعیت فعالیت را با `activeActivityIndex` ذخیره می‌کند؛ بنابراین ترتیب فهرست در کل یک Session معنا دارد.
- `packId`، `contentReleaseId` و `contentSchemaVersion` هویت Session را تعیین می‌کنند.
- نقشهٔ Curriculum پنج جهان و ۲۵ بخش دارد؛ World 1 شامل بخش‌های ۱ تا ۵ و World 2 شامل بخش‌های ۶ تا ۱۰ است.
- World 1 فعلی ۷ درس، ۴۱ Activity و ۴۹ Stage position دارد.
- World 2 هنوز درس و Activity اجرایی ندارد؛ اما ۵ بخش آن و Skill IDهای موردنیاز در نقشهٔ Curriculum تعریف شده‌اند.

ایجاد Pack مجزا برای World 2 بدون بازطراحی انتخاب Pack، resume، Home و Review در ViewModel فعلی، مسیر ناوبری را چندپاره می‌کند. در مقابل، یک Pack یکپارچه با ترتیب canonical موجود سازگار است.

## گزینه‌ها

| گزینه | مزیت | هزینه/ریسک |
|---|---|---|
| یک Pack مستقل برای هر جهان | Release و پیشرفت هر جهان مستقل | نیاز به انتخاب/تعویض Pack، resume بین Packها، تجمیع Review و پیشرفت سراسری |
| یک Pack یکپارچه برای کل پایهٔ اول | یک ترتیب فعالیت، یک Session flow، ناوبری یکنواخت بین جهان‌ها | هر تغییر محتوا Release جدید می‌خواهد؛ سیاست حفظ/انتقال داده باید روشن باشد |
| حفظ Pack فقط برای World 1 و افزودن loader چندبسته‌ای | کمترین تغییر در محتوای فعلی | معماری موقت و پیچیدگی انتخاب Pack؛ وابستگی Session به Pack همچنان باید در UI حل شود |

## تصمیم

برای مسیر اجرایی فعلی، **یک Content Pack تجمیعی برای کل پایهٔ اول** انتخاب می‌شود.

شناسه‌های هدف برای Release بعدی پس از تکمیل محتوای World 2:

- `packId`: `g1-grade-1-pack`
- `contentReleaseId`: `grade1-0.38.0-draft-001`
- `schemaVersion`: `1.1`، مگر اینکه واقعاً قرارداد JSON تغییر کند.
- دامنهٔ بخش‌ها: ۱ تا ۱۰.
- ترتیب درس‌ها: به‌ترتیب جهان، شمارهٔ بخش، ترتیب تألیف درس در همان بخش؛ ترتیب Activityهای هر درس از Stage Map canonical پیروی می‌کند.

این شناسه‌ها **هدف طراحی‌اند و هنوز در Runtime فعال نشده‌اند**. Release فعلی `world-1-0.37.0-draft-001` تا آماده‌شدن محتوای جدید بدون تغییر باقی می‌ماند.

## قواعد سازگاری و عدم شکست

1. **Release immutable است.** محتوای v0.37 درجا تغییر نمی‌کند؛ World 2 در Release مستقل بعدی اضافه می‌شود.
2. **۴۱ Activity فعلی World 1 ثابت می‌مانند.** تمام ۴۱ شناسه و ترتیب canonical حاصل از `stageMap.activityIds` باید دقیقاً به‌عنوان prefix فهرست Release جدید باقی بمانند. درج Activity جدید میان این ۴۱ مورد ممنوع است.
3. **شناسه‌های Activity جدید globally unique هستند.** هیچ Activity ID یا Skill ID موجود بازنویسی نمی‌شود.
4. **Pack جدید شامل sections 1..10 است.** Lesson و Activity هر بخش باید Source Trace و Skill ID مطابق نقشه داشته باشند.
5. **Sessionهای Release قبلی حذف یا بازنویسی نمی‌شوند.** طبق ADR-011، Release جدید Session جدید می‌سازد و انتقال پیشرفت خودکار انجام نمی‌شود. Session/Attemptهای قدیمی در Room تحت شناسه‌های قبلی باقی می‌مانند؛ نمایش آن‌ها در Release جدید به یک طرح Migration مستقل و آزموده‌شده نیاز دارد.
6. **هیچ Room schema migration در این گام لازم نیست.** ساختار فعلی Room v5 برای Session مستقلِ Release جدید کافی است.
7. **Skill Graph مشترک باقی می‌ماند.** هر ۵۲ Skill ID و نگاشت ۲۵ بخش از منبع حفظ می‌شود؛ چرخه‌های منبعی بدون تأیید متخصص آموزش اصلاح نمی‌شوند.
8. **Rendererهای موجود فقط در صورت انطباق معنایی بازاستفاده می‌شوند.** تقارن، اندازه‌گیری، تطبیق مقدار/نماد یا نوشتن عدد نباید به‌زور در Renderer نامرتبط قرار گیرد. اگر مدل تعامل جدید لازم باشد، یک vertical slice کامل شامل schema، prompt model، evaluator، Compose renderer، persistence و تست ایجاد می‌شود.

## اثر بر validatorها و CI

- `validate_grade1_curriculum_map.py` باید نگاشت تمام پنج جهان/۲۵ بخش را حفظ کند و برای Activityهای جدید نیز Trace را بررسی کند.
- `scripts/test_world1_release_prefix.py` ترتیب canonical فعلی ۴۱ Activity World 1 را به‌عنوان prefix ثابت کنترل می‌کند و به Contracts Workflow متصل است.
- `validate_contracts.py` باید اعتبارسنجی عمومی کل Pack را انجام دهد؛ شمارهای ۴۱ Activity/۷ درس/۴۹ Stage به validator مستقل World 1 منتقل یا در همان validator به‌صورت World 1 subset کنترل شوند.
- `validate_world1_stage_content.py` باید به‌عنوان گیت دقیق World 1 باقی بماند؛ یک validator مستقل برای Stageهای World 2 ساخته شود.
- `validate_student_text_density.py` باید تعداد کل درس‌ها را از داده بخواند و هم‌زمان invariantهای World 1 را حفظ کند.
- تست Android Asset Integration باید تعداد و ترتیب همهٔ درس‌های هر دو جهان را بررسی کند.
- Build، Compose/Instrumentation و Emulator باید روی SHA نهایی جدید اجرا شوند؛ PASS اجراهای قدیمی جایگزین این گیت نیست.

## گیت پذیرش این تصمیم

این ADR زمانی از نظر فنی تکمیل‌شده محسوب می‌شود که:

- Pack جدید شامل World 1 و World 2 باشد و Release ID جدید داشته باشد.
- ۴۱ Activity قدیمی در prefix دقیق و بدون تغییر باقی بمانند.
- Activity IDها و Skill IDها یکتا و Traceable باشند.
- همهٔ Stageهای ضروری هر درس Activity معتبر داشته باشند؛ Story/Evidence همچنان unscored بمانند.
- تست‌های Pack parser، ordering، evaluator، Compose، Room و navigation پاس شوند.
- مستندات صریحاً اعلام کنند که داده‌های Release قدیمی حذف نشده‌اند و انتقال خودکار انجام نشده است.

## خارج از دامنه

- ساخت Packهای مستقل برای هر جهان.
- Sync، Backend، CMS یا دانلود محتوا از شبکه.
- تغییر Room v5 یا افزودن mastery/score/lock.
- تأیید آموزشی نهایی یا اعلام آمادگی انتشار.
