# دفتر تصمیم‌های معماری — Math Adventure (خط مبنای فعال v0.37)

آخرین همگام‌سازی با خط مبنای کد: ۹ دسامبر ۲۰۲۶  
وضعیت: خط مبنای Local-First برای MVP قدیمی؛ ADR-023 مرجع مسیر جدید است.

| ADR | تصمیم | وضعیت فعلی | دلیل / پیامد |
|---|---|---|---|
| ADR-001 | Android Native با Kotlin، Jetpack Compose و Material 3 | مبنای تثبیت‌شده محصول | تجربه بومی Android و کنترل کامل بر تعامل کودک. |
| ADR-002 | یک ماژول Gradle در شروع؛ مرزبندی در packageهای core/data/presentation/ui | فعال | build ساده و قابلیت استخراج ماژول در صورت نیاز واقعی. |
| ADR-003 | SQLite از طریق Room به‌عنوان دیتابیس اصلی MVP | فعال | بدون سرور، مناسب حالت آفلاین و ساده برای Pilot. Room تنها مسیر مجاز دسترسی داده از UI/Domain به SQLite است. |
| ADR-004 | NestJS + PostgreSQL + CMS | Deferred | در MVP فعلی نیاز محصولی تأییدشده ندارد؛ کد v0.18 در Archive است. |
| ADR-005 | REST/OpenAPI و API نسخه‌دار | Deferred | هیچ API شبکه‌ای در مسیر فعال یادگیری لازم نیست. قرارداد OpenAPI فقط در Archive حفظ شده است. |
| ADR-006 | Parent OTP / JWT / identity | Deferred | حساب والد و احراز هویت در اولویت MVP کودک‌محور نیست. |
| ADR-007 | شواهد یادگیری جدا از mastery | فعال؛ آستانه‌ها تصویب نشده‌اند | تلاش‌ها، پاسخ صحیح، فعالیت‌های دیده‌شده و راهنمایی ثبت می‌شوند؛ هیچ درصد یا سطح تسلط خودکار تولید نمی‌شود. |
| ADR-008 | Activity content به‌صورت data-only و Renderer whitelist | فعال | محتوای JSON نباید کد اجرایی، HTML/JS یا Renderer ناشناخته اجرا کند. |
| ADR-009 | کمینه‌سازی داده کودک | فعال | MVP اطلاعات هویتی، تاریخ تولد دقیق، مکان، مخاطبین، تصویر یا صدا جمع‌آوری نمی‌کند. |
| ADR-010 | Content release نسخه‌دار و immutable | فعال در مدل محتوا؛ tooling کامل انتشار آینده | نشست به pack/release/schema version متصل است؛ تغییر انتشار باید نشست مستقل ایجاد کند. |
| ADR-011 | Resume نشست با `(packId, contentReleaseId, contentSchemaVersion)` | فعال | از تفسیر index فعالیت نسخه قدیمی در انتشار جدید جلوگیری می‌کند. |
| ADR-012 | Outbox/at-least-once/WorkManager sync | Deferred | صف و Worker از Build فعال خارج و کد تاریخی در نسخه‌های پیشین Git قابل مشاهده است. در صورت نیاز آینده باید ADR مجزا و مسیر Migration داده تعریف شود. |
| ADR-013 | هویت والد از JWT و کنترل مالکیت کودک | Deferred | به‌دلیل کنارگذاشتن حساب/Backend از MVP فعلی. |
| ADR-014 | فقط `attempt.recorded` در API ingestion | Deferred همراه Backend | قرارداد تاریخی برای مراجعه در Archive باقی می‌ماند. |
| ADR-015 | سیاست JWT کوتاه‌عمر و claimهای امنیتی | Deferred همراه Backend/Auth | تا زمان تصمیم محصول و threat model شبکه‌ای فعال نمی‌شود. |
| ADR-016 | MVP باید Local-First و Child-First باشد؛ Parent/Auth/Backend/PostgreSQL/CMS در اولویت نیستند | فعال بر اساس تصمیم مالک محصول | سرمایه‌گذاری اصلی روی Learning Engine، Activity Engine، محتوا و تجربه کودک متمرکز می‌شود. |
| ADR-017 | چرخه‌های Skill Graph از منبع حذف/اصلاح خودکار نشوند | فعال | چرخه `CNT-006 ↔ NUM-008` در گراف منبعی باقی می‌ماند؛ مسیرهای وابسته هشدار می‌گیرند تا متخصص آموزش ویرایش منبع را تأیید کند. |
| ADR-018 | شواهد چند تلاش در سطح فعالیت تجمیع شود؛ snapshot راهنمایی برای هر فعالیت دوباره شمرده نشود | فعال | تعداد تلاش/پاسخ صحیح جمع می‌شود؛ راهنمایی برای هر activity برابر بیشترین snapshot ثبت‌شده همان فعالیت است. |

| ADR-019 | یک Content Pack تجمیعی برای کل پایهٔ اول؛ World 2 در Release مستقل بعدی و پس از prefix ثابت ۴۱ Activity فعلی World 1 | پذیرفته‌شده برای ادامهٔ توسعهٔ Draft؛ اجرای Runtime هنوز باز است | معماری فعلی یک PilotContentPack/یک فهرست canonical Session را مدیریت می‌کند؛ Packهای مستقل نیازمند بازطراحی resume و مرور هستند. Release جدید immutable می‌ماند و انتقال پیشرفت خودکار ندارد. |
| ADR-020 | ابزار محلی Web برای مدیریت Asset صوتی؛ بدون CMS/Backend/حساب و با خروجی بستهٔ نسخه‌دار | پذیرفته‌شده برای مرحلهٔ تألیف محلی؛ Runtime playback و انتشار هنوز باز است | ابزار روی localhost و IndexedDB کار می‌کند؛ فایل صوتی را به Stage/Activity وصل می‌کند و ZIP قابل اعتبارسنجی خروجی می‌دهد. اپ کودک همچنان آفلاین و بدون دریافت شبکه‌ای صوت باقی می‌ماند. چندادمینی/هاست عمومی خارج از تصمیم است. |
| ADR-021 | پاداش/مأموریت/نشان مشتق‌شده از Completion یکتای محلی | پذیرفته‌شده برای نسخهٔ اول Engagement | یک ستاره برای هر Activity یکتا، مأموریت سه Activity و نشان تکمیل Lesson؛ بدون سکهٔ قابل‌خرج، بدون جریمه و بدون Migration Room. |
| ADR-022 | [ژست ایستا و گذار محدود Compose](../../design/P3_GUIDE_FA.md#adr-022) | انتخاب فنی P3 برای نمونه | استفاده از دارایی موجود و LocalReduceMotion، بدون موتور جدید یا حلقهٔ تزئینی. |

| ADR-023 | [Flutter + Dart + Flame، معماری AI-first](ADR-023-FLUTTER-FLAME-AI-FIRST-FA.md) | جهت معماری جدید پذیرفته و قفل شد؛ اثبات عملی باز | ADR-001/002/003/022 فقط برای مسیر Kotlin قدیمی؛ قواعد یادگیری، حفظ داده و Local-first همچنان برقرار. |

## محدوده MVP قدیمی (مرجع مهاجرت)

1. اپ Android بومی.
2. SQLite/Room برای محتوای نصب‌شده و پیشرفت محلی.
3. Learning Graph و تحلیل پیش‌نیاز.
4. Activity Rendererهای whitelist شده.
5. ثبت تلاش و شواهد یادگیری.
6. UX کودک، RTL، دسترس‌پذیری و محتوای پایه اول.

## موارد خارج از مسیر فعال

Backend، PostgreSQL، CMS، حساب والد، OTP/JWT، Child Profile، Outbox، WorkManager و Remote Sync. هیچ‌کدام حذف تاریخی نشده‌اند؛ در `Git history (the deferred implementation is outside the active tree)` هستند. فعال‌سازی مجدد نیازمند تصمیم محصول و ADR جدید است.

