# MA-05 — معماری Local-First برای MVP

نسخه: 0.1  
مبنای محصول: Math Adventure v0.37.0 — خط مبنای فعال  
دامنه: اپلیکیشن کودک، ریاضی پایه اول، Android Native

## 1. هدف معماری

MVP باید بدون اتصال اینترنت، حساب کاربری، Backend یا پنل والد بتواند فعالیت‌های آموزشی را اجرا کند، پاسخ‌ها را ارزیابی کند و شواهد یادگیری را روی همان دستگاه ذخیره کند. این معماری برای کاهش هزینه و ریسک شروع انتخاب شده است؛ قابلیت همگام‌سازی آینده نباید مدل دامنه را به شبکه وابسته کند.

## 2. تصمیم‌های پایه

- UI: Kotlin + Jetpack Compose.
- Navigation: Navigation Compose.
- State: ViewModel + StateFlow.
- Data: Room v5 روی SQLite؛ Migrationهای ۱→۲→۳→۴→۵ باید حفظ شوند.
- Content: JSON نسخه‌دار و data-only در assets.
- Skill Graph: JSON مستقل با ۵۲ مهارت و ۲۵ بخش.
- Renderer: Registry whitelist؛ ۲۴ شناسهٔ پایدار ثبت‌شده، که ۱۰ شناسه در Pilot Pack فعال v0.37 استفاده می‌شوند.
- Network: در مسیر فعال MVP وجود ندارد.

## 3. لایه‌ها

### Presentation

صفحات و Compose componentها فقط State را مشاهده و Event را به ViewModel ارسال می‌کنند. منطق آموزشی، query دیتابیس یا parsing JSON نباید در Composable نوشته شود.

### Application / ViewModel

جریان سناریو را مدیریت می‌کند: بارگذاری محتوای معتبر، شروع/ادامه نشست، ارسال پاسخ، دریافت راهنمایی، رفتن به فعالیت بعدی و درخواست پیشنهاد مرور. جریان نشست و شواهد باید با `flatMapLatest` محدود به session جاری بماند.

### Domain

- `ActivityAnswerEvaluator`: تعیین درست/نادرست/ناقص/نامعتبر.
- `ActivityRendererRegistry`: تعریف نوع‌های مجاز و response modeها.
- `LearningGraphAnalyzer`: اعتبارسنجی گراف، چرخه، پیش‌نیاز و ترتیب پیشنهادی.
- `SkillEvidenceAggregator`: تجمیع شواهد خام؛ بدون mastery یا درصد.

### Data

- `PilotContentRepository`: parsing و اعتبارسنجی Pilot Pack.
- `SkillGraphRepository`: parsing Skill Graph.
- `PilotProgressRepository`: تراکنش Room برای Session، Attempt و CompletedActivity.
- DAOها: تنها مسیر persistence برای لایه‌های بالاتر.

## 4. مدل داده محلی

| Entity | هدف |
|---|---|
| `pilot_sessions` | نشست جاری، release محتوا، index فعالیت و وضعیت |
| `completed_activities` | ثبت فعالیت‌هایی که پاسخ صحیح و تکمیل شده‌اند |
| `activity_attempts` | پاسخ خام، نتیجه evaluator، مهارت‌های مربوط، شمار راهنمایی و timestamp |
| `activity_drafts` | وضعیت ناقص Renderer؛ فعلاً توالی رخدادهای لمس CountSequence برای بازیابی draft، مستقل از ترتیب ارزیابی، محدود به نشست و فعالیت |

Room نسخه ۵ است. Migrationهای ۱→۲، ۲→۳، ۳→۴ و ۴→۵ به‌صورت زنجیره‌ای حفظ شده‌اند؛ ۲→۳ جدول Outbox قدیمی را حذف می‌کند، ۳→۴ جدول `activity_drafts` را اضافه می‌کند و ۴→۵ تاریخچه و draft مرور را در جداول مستقل ایجاد می‌کند. نشست‌ها، Attemptها و Completionهای مسیر اصلی حفظ می‌شوند.

## 5. رفتار نشست و محتوا

Resume فقط در صورت تطابق `packId`، `contentReleaseId` و `contentSchemaVersion` مجاز است. فعالیت قدیمی پس از advance نمی‌تواند پاسخ جدید ثبت کند. شناسه فعالیت‌ها در هر بسته باید یکتا باشند.

هر Content Release باید immutable تلقی شود. تغییر prompt/answer/renderer یا ترتیب فعالیت‌ها نیازمند release جدید است، نه ویرایش درجا روی release نصب‌شده.

## 6. Skill Graph و پیش‌نیاز

گراف در زمان بارگذاری از نظر شناسه تکراری، مهارت مفقود، نگاشت بخش ناقص و چرخه بررسی می‌شود. چرخه‌های منبعی به شکل خودکار حذف نمی‌شوند. اگر چرخه در closure یک مهارت هدف باشد، برنامه‌ریزی پیش‌نیاز آن شاخه هشدار می‌دهد؛ شاخه‌های مستقل مسدود نمی‌شوند.

در گراف فعلی چرخه `MA-G1-CNT-006 ↔ MA-G1-NUM-008` وجود دارد و بر مسیر وابسته `MA-G1-PAT-004` اثر می‌گذارد. این مورد نیازمند تأیید متخصص آموزش است.

## 7. شواهد یادگیری

در این نسخه موارد زیر نگهداری می‌شوند:
- تعداد تلاش‌ها.
- تعداد تلاش‌های درست.
- فعالیت‌های دیده‌شده.
- تعداد راهنمایی‌های ثبت‌شده در سطح فعالیت.

فیلد `hintsUsed` داخل هر Attempt snapshot تعداد راهنمایی همان فعالیت است. در aggregation، برای هر activity بیشترین snapshot گرفته و سپس بین فعالیت‌های متمایز جمع می‌شود؛ در غیر این صورت با دو بار تلاش، راهنمایی یکسان دوبار شمرده می‌شد.

هیچ percentage، score composite، mastery status، قفل سطح یا تصمیم برگشت‌ناپذیر از این شواهد تولید نمی‌شود. پیشنهاد مرور اختیاری است و نباید راه یادگیری را ببندد.

## 8. Activity Engine

۱۰ Renderer ID در Pilot Pack فعال v0.37:
1. `count_objects`
2. `continue_pattern`
3. `compare_sets`
4. `number_neighbor`
5. `combine_groups`
6. `remove_objects`
7. `data_grid`
8. `category_sort`
9. `shape_question`
10. `story_choice`

Registry دامنهٔ وسیع‌تری با ۲۴ شناسهٔ whitelist شده دارد؛ «شناسهٔ ثبت‌شده در Registry» به معنی «استفاده در Pilot Pack» یا «تأیید آموزشی» نیست. فهرست کد، مرجع دقیق شناسه‌هاست.

هر فعالیت باید به lesson، skill، section، renderer، response mode و expected answer متصل باشد. Validator باید قبل از فعال‌سازی محتوا، سازگاری پاسخ مورد انتظار با گزینه‌های قابل انتخاب را کنترل کند. Renderer ناشناخته fail-closed است.

## 9. Offline و پایداری

تمام عملیات MVP روی Room انجام می‌شوند. وجود Backend، Outbox یا Worker لازم نیست. نصب/به‌روزرسانی برنامه نباید به اینترنت در زمان اجرای فعالیت وابسته باشد. بسته محتوایی draft از assets بارگذاری می‌شود.

ورودی نیمه‌کاره CountSequence در Room ذخیره می‌شود. هر لمس به‌صورت state ناقص و نه Attempt ثبت می‌شود. پاسخ نادرست کامل‌شده، انتخاب‌ها و نتیجه INCORRECT را نگه می‌دارد؛ پاسخ صحیح، draft را در همان تراکنش حذف می‌کند. ذخیره‌سازی و بازیابی دیگر به حساب یا شبکه وابسته نیست.

## 10. امنیت و حریم خصوصی

MVP هویت یا داده شخصی کودک را جمع‌آوری نمی‌کند. داده محلی به شناسه‌های تصادفی/محتوایی و شواهد فعالیت محدود است. چون Room به‌صورت پیش‌فرض رمزنگاری‌شده نیست، افزودن حساب/همگام‌سازی/داده شخصی نیازمند threat model، encryption at rest، retention/deletion و تصمیم حقوقی جداگانه خواهد بود.

## 11. موارد خارج از محدوده

NestJS، PostgreSQL، CMS، OTP، JWT، Parent Profile، Child Profile، Outbox، WorkManager و Remote Sync در v0.37 فعال نیستند. کد تاریخی آن‌ها در آرشیو نگهداری می‌شود.
