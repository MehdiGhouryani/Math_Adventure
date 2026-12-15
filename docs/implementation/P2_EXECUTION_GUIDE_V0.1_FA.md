# دستورالعمل اجرایی P2 — زیرساخت مشترک Runtime و تولید محتوا

نسخه ۰.۱ · ۱۶ دسامبر ۲۰۲۶  
مبنای آماده‌سازی: `main` در `ac43196` · وضعیت: آماده اجرا پس از تأیید مالک

## ۱. مأموریت

P2 باید زیرساخت موجود را به یک مسیر قابل اتکا تبدیل کند تا هر درس پایه اول از یک قرارداد واحد عبور کند:

`Content Pack → Validation → Stage/Activity → Renderer → Interaction/Evaluation → Persistence → Evidence → Resume`

**P2 فاز تولید انبوه درس یا طراحی دوباره ظاهر اپ نیست.** هدف، تکمیل Runtime و ابزار محلی تألیف است؛ محتوای فعلی همچنان Draft می‌ماند.

## ۲. خط مبنای واقعی مخزن

این موارد از کد و تست‌های موجود استخراج شده‌اند؛ P2.0 باید آن‌ها را روی HEAD روز اجرا دوباره تأیید کند:

| حوزه | وضعیت موجود |
|---|---|
| محصول | Kotlin، Jetpack Compose، Local-First |
| محتوا | ۷ درس، ۴۱ Activity، ۴۹ Stage، ۱۸ Skill دارای Activity Trace |
| Renderer | ۲۴ تعریف در Registry؛ ۱۰ نوع در Pilot فعال |
| Stage | مدل `LessonStageContent`، Stage Map و نوار پیشرفت موجود است |
| تعامل | `ActivityInteractionStateMachine`، Evaluator و Feedback Engine موجودند |
| ذخیره‌سازی | Room v5؛ Session، Attempt، Completion، Draft و Review جداگانه |
| Resume | تطبیق Pack/Release/Schema، نرمال‌سازی فعالیت تکمیل‌شده و محافظت از callback قدیمی موجود است |
| صوت | Manifest schema، Parser، `MediaPlayer`، TTS فارسی و دکمهٔ پخش/خاموشی موجودند |
| حرکت | `LocalReduceMotion`، سیاست حرکت و کنترل حرکت ماسکات موجودند |
| تصویر | نگاشت Asset ID در `KidFriendlyIllustrations.kt` و Validator تصویری موجود است |
| Content Studio | ابزار محلی وب برای تألیف صوت، IndexedDB و خروجی ZIP؛ بدون CMS یا Backend |
| اعتبارسنجی صوت | JSON Schema، ZIP Validator و Staging امن موجودند |

### شکاف‌های قطعی یا نیازمند ممیزی

1. فایل `audio-manifest.v1.json` و فایل‌های صوتی در Runtime assets فعلی دیده نمی‌شوند؛ مسیر TTS fallback باید حفظ و آزمایش شود.
2. Parser صوت در `BundledAudioPlayer.kt` داخل لایه UI قرار دارد و بخشی از قواعد Schema/Bundle را دوباره پیاده می‌کند؛ مرز مسئولیت و اعتبارسنجی یکپارچه باید بررسی شود.
3. Player فعلی مدیریت صریح Audio Focus ندارد؛ رفتار درست برای گفتار کوتاهِ foreground باید بر اساس مستندات Android تعیین شود.
4. وضعیت خاموش/روشن صوت در `AudioInstruction` محلی و `rememberSaveable` است؛ یکپارچگی ترجیح صوت در سطح اپ باید بررسی شود.
5. سیاست Reduce Motion وجود دارد، اما تست فعلی عمدتاً تابع تشخیص مقیاس صفر را می‌سنجد؛ همهٔ انیمیشن‌ها و مسیرهای بازگشت باید ممیزی شوند.
6. Assetهای تصویری با نگاشت Kotlin و تست فایل‌ها کنترل می‌شوند؛ وجود یا ضرورت یک Manifest تصویری مستقل هنوز اثبات نشده است.
7. Content Studio فعلی Audio Studio است؛ خروجی Draft را اعتبارسنجی و فقط در Staging قرار می‌دهد. Import مستقیم به Runtime وجود ندارد و نباید بی‌محابا اضافه شود.
8. Stage milestoneهای فعلی از شناسه‌های مصنوعی در `activity_drafts` استفاده می‌کنند؛ اثر آن‌ها بر Draft واقعی، Attempt و Evidence باید ممیزی شود.

**اصل مهم:** وجود کد به معنی تکمیل یا تأیید آن نیست. ابتدا رفتار واقعی، مالکیت State، تست و مسیر خطا بررسی شود؛ سپس فقط شکاف اثبات‌شده اصلاح شود.

## ۳. ترتیب زیرمرحله‌ها

| مرحله | مأموریت | خروجی قابل تحویل |
|---|---|---|
| P2.0 | تثبیت خط مبنا و ممیزی انتها‌به‌انتها | نقشهٔ کد، تست، شکاف و ریسک؛ بدون بازنویسی |
| P2.1 | قرارداد Stage و Activity Lifecycle | قرارداد روشن هفت نقش آموزشی و وضعیت‌های قابل ذخیره |
| P2.2 | Renderer و Interaction Contract | Registry/Renderer هم‌راستا، ارزیابی مستقل از UI و State Machine تست‌شده |
| P2.3 | Persistence، Draft، Attempt، Review و Resume | رفتار تراکنشی و قابل بازیابی، بدون از دست‌رفتن داده |
| P2.4 | Audio Runtime | پخش امن، TTS fallback، تنظیمات، توقف و مدیریت خطا |
| P2.5 | Motion و دسترس‌پذیری تعاملی | Reduce Motion سراسری، کنترل‌های قابل دسترس و تست‌پذیر |
| P2.6 | Asset Registry و Validation | منبع واحد یا تصمیم مستند برای حفظ نگاشت فعلی؛ کنترل فایل و نسخه |
| P2.7 | Content Studio و Bundle Pipeline | خروجی Draft قطعی، Validator و Staging امن |
| P2.8 | یکپارچه‌سازی و بستن Gate | Vertical Slice فنی، ماتریس تست و گزارش نهایی فشرده |

زیرمرحله‌ها با Commitهای کوچک و مستقل روی `main` پیش بروند. P2.4 تا P2.7 پس از تثبیت قراردادهای P2.1 تا P2.3 می‌توانند با رعایت وابستگی‌ها پیش بروند.

## ۴. دستور اجرای هر زیرمرحله

### P2.0 — Baseline Audit

- آخرین HEAD، وضعیت CI، فایل‌های تغییرکرده و تست‌های موجود را ثبت کن.
- جریان واقعی را از Asset/JSON و Schema تا Repository، Validator، ViewModel، Renderer، Room و تست دنبال کن.
- پوشش ۲۴ Renderer ثبت‌شده را از ۱۰ Renderer واقعاً استفاده‌شده در Pilot جدا نگه دار.
- تست‌های موجود را دوباره‌نویسی نکن؛ فقط شکاف واقعی و آزمون لازم را مشخص کن.
- نتیجه را در همین سند و `IMPLEMENTATION.md` خلاصه کن؛ سند وضعیت موازی نساز.

**معیار خروج:** هیچ تغییر معماری قبل از نقشهٔ مالکیت State، مسیر داده و تست‌های مرتبط شروع نشود.

### P2.1 — Stage / Activity Lifecycle

- ترتیب و نقش Stageها دقیقاً حفظ شود:
  `story_context`، `hands_on`، `visual_representation`، `language_symbol`، `guided_practice`، `learning_transfer`، `learning_evidence`.
- هفت Stage الزاماً هفت صفحه، هفت سؤال یا هفت Attempt نیستند. هر Stage می‌تواند روایت، دست‌ورزی، بازنمایی، راهنمایی یا بازتاب باشد و صفر یا چند Activity داشته باشد.
- `interactionMode`، `completionMode`، `runtimeStatus` و `activityIds` را با رفتار واقعی UI و Progress تطبیق بده.
- شروع، نمایش، مکث، خروج، Resume و پایان Stage را تعریف کن؛ فقط وضعیت‌هایی ذخیره شوند که واقعاً برای بازیابی لازم‌اند.
- milestoneهای مصنوعی `activity_drafts` را بررسی کن؛ نباید وارد Attempt، Completion، Skill Evidence یا شمارش Activity شوند.
- برای Stage محتوایی، Attempt یا امتیاز ساختگی ایجاد نکن.

**معیار خروج:** یک Stage محتوایی و یک Stage دارای Activity با رفتار قابل پیش‌بینی و بدون آلودگی شواهد تست شوند.

### P2.2 — Renderer و Interaction Contract

- `ActivityRendererRegistry`، `ActivityPromptRenderer`، Rendererهای تخصصی، `ActivityAnswerEvaluator` و Schema را با هم تطبیق بده.
- برای هر Renderer: شناسه، Response Mode، Expected Answer، Prompt Model، Draft Codec و مسیر خطا مشخص باشد.
- تعریف Renderer یا Response Mode ناشناخته باید fail-closed و قابل تشخیص باشد؛ نباید محتوای ناشناخته به پاسخ معتبر تبدیل شود.
- منطق پاسخ و اعتبارسنجی فقط در Domain باشد؛ Compose صرفاً State را نمایش دهد و Event بفرستد.
- چرخه‌های صحیح/نادرست/ناقص/نامعتبر، Hint، Retry، Undo، Reset، Pause، Resume و Advance را با تست جدولی پوشش بده.
- Undo و Reset باید State تعامل را اصلاح کنند؛ به‌تنهایی Attempt یا Completion نسازند.
- Retry نباید Attempt قبلی را حذف کند یا شمار شواهد را مخدوش کند.

**معیار خروج:** هر نوع فعال Pilot به قرارداد مشخص و تست‌شده متصل باشد و Renderer ناشناخته رد شود.

### P2.3 — Persistence و Resume

- Room v5 و Migrationهای ۱→۲→۳→۴→۵ را حفظ کن.
- Session، Draft، Attempt، Completion و Review باید مالکیت و محدودهٔ مشخص داشته باشند.
- ثبت پاسخ و Completion باید تراکنشی باشد؛ ارسال دوبارهٔ ناخواستهٔ یک رویداد، callback دیررس یا فعالیت قدیمی نتواند وضعیت جاری را خراب کند. تلاش مجدد واقعی باید به‌عنوان Attempt مستقل حفظ شود.
- Resume فقط با تطبیق `packId`، `contentReleaseId` و `contentSchemaVersion` انجام شود.
- Review باید از Session اصلی، Completion و Skill Evidence مستقل بماند.
- تست‌های بازگشایی Database، Draft، Attempt، Completion، stale callback، Retry، Release mismatch و Review isolation را تکمیل کن.
- پیش از هر تغییر Room، ضرورت را اثبات کن؛ در صورت ضرورت، ADR، Migration افزایشی و تست حفظ داده لازم است. حذف داده یا destructive migration ممنوع است.

**معیار خروج:** مسیر قطع/بازگشت، همان فعالیت و همان Draft/Feedback معتبر را بازیابی کند و هیچ Attempt/Completion تکراری نسازد.

### P2.4 — Audio Runtime

- فقط Asset دارای Manifest معتبر و وضعیت `approved` یا `published` قابل پخش باشد.
- اتصال دقیق Asset به Pack، Release، Stage/Activity، Role و متن دستور کنترل شود.
- نبود Manifest، نبود فایل، Hash/Format نامعتبر، TTS غیرقابل دسترس و خطای پخش باید به متن قابل استفاده و پیام کوتاه fallback کنند؛ تجربه نباید متوقف شود.
- پخش خودکار در ورود ممنوع؛ پخش با درخواست کودک باشد. صدا هنگام Mute، خروج، Pause، از دست‌رفتن Lifecycle یا خطای Player متوقف شود.
- Audio Focus و `AudioAttributes` را برای گفتار کوتاه foreground مطابق مستندات Android تعیین کن؛ اگر Focus درخواست می‌شود، فقط پس از دریافت مجوز پخش را آغاز کن و در صورت از دست‌دادن Focus رفتار توقف/مکث درست داشته باش.
- ترجیح صوت باید در سطح اپ یکپارچه باشد؛ ابتدا سازوکار محلی موجود را بررسی کن و برای افزودن Dependency جدید دلیل و ADR ارائه بده.
- TTS فارسی fallback است، نه جایگزین متن؛ متن و کنترل دستی همیشه موجود بمانند.
- صدای کودک ضبط یا ارسال نشود. SFX و گسترش Roleهای Manifest فقط با نیاز مشخص و تصمیم ثبت‌شده؛ Sound Bible و تولید هنری در P3 است.

**معیار خروج:** حالت صوت تأییدشده، خاموش، فاقد Asset، فایل خراب، TTS ناموجود، وقفه و بازگشت بدون خطا و بدون پخش ناخواسته کار کند.

### P2.5 — Motion و Accessibility

- تمام انیمیشن‌های Compose، Transitionها، Infinite Transitionها، Mascot و Navigation را از نظر اتصال به سیاست Reduce Motion ممیزی کن.
- هنگام Reduce Motion، حرکت تزئینی و بی‌پایان حذف یا به بازخورد ایستا تبدیل شود؛ انیمیشن کوتاه نباید تنها حامل اطلاعات باشد.
- تغییر State، انتخاب، خطا و موفقیت بدون انیمیشن نیز قابل درک باشد.
- در ۳۲۰dp، فونت ۲۰۰٪، RTL، TalkBack و Switch Access کنترل‌ها و ترتیب تمرکز را بررسی کن.
- هدف لمسی تعاملی حداقل ۴۸dp باشد؛ برای Drag، جایگزین غیر Drag وجود داشته باشد.
- انیمیشن جدید یا کتابخانه Lottie/Rive اضافه نکن؛ انتخاب فناوری و Motion Bible در P3 بررسی می‌شوند.

**معیار خروج:** تمام مسیرهای اصلی با Reduce Motion و بدون حرکت غیرضروری قابل استفاده باشند؛ آزمون‌های semantics و State Restoration نوشته شوند.

### P2.6 — Asset Registry و Validation

- نگاشت فعلی Asset ID به Drawable و `test_visual_assets.py` را بررسی کن.
- یک منبع حقیقت برای شناسه، مسیر، نوع، نسخه و وضعیت اعتبار انتخاب کن؛ فهرست تکراری نساز.
- اگر Manifest تصویری مستقل واقعاً لازم است، ابتدا نیاز و هزینه‌اش را مستند و Schema نسخه‌دار تعریف کن؛ در غیر این صورت نگاشت فعلی را با Validator کامل کن.
- فایل مفقود، شناسه ناشناخته، مسیر ناامن، فرمت/ابعاد نامعتبر، تکرار و Asset تأییدنشده باید پیش از Runtime/Release شناسایی شوند.
- منشأ و مجوز نامعلوم را حدس نزن؛ وضعیت نامعلوم را صریح ثبت کن.
- تولید Asset جدید، Character Bible و بازطراحی ماسکات در P3 است.

**معیار خروج:** همهٔ Assetهای Runtime قابل ردیابی و اعتبارسنجی باشند و Asset خراب/ناشناخته بی‌صدا جایگزین یا منتشر نشود.

### P2.7 — Content Studio و Bundle Pipeline

- ابزار فعلی `tools/content-studio` را به‌عنوان Audio Studio محلی حفظ کن؛ آن را به CMS، Backend یا ابزار چندکاربره تبدیل نکن.
- تطبیق دقیق Pack/Release، هدف Stage/Activity، متن، Role، شناسه یکتا، فایل، اندازه، مدت، MIME، Hash و وضعیت بازبینی در Export و Validator کنترل شود.
- ZIP در برابر Path Traversal، فایل تکراری، Symlink، فایل رمزدار، Compression Bomb و ورودی بیش‌ازحد مقاوم بماند.
- خروجی Draft باید گزارش صریح `releaseReady=false` داشته باشد.
- Staging باید مقصد تازه بسازد و هرگز Runtime assets را خودکار overwrite نکند.
- Import/Release نهایی، تغییر Pilot Pack و فعال‌سازی محتوا بدون Gate و تأیید مستقل ممنوع است.

**معیار خروج:** خروجی معتبر به Staging برسد؛ خروجی خراب با خطای تشخیصی و بدون تغییر فایل‌های Runtime رد شود.

### P2.8 — Integration و Closeout

یک مسیر فنی کامل با Fixture تستی و بدون انتشار محتوای جدید اجرا/اعتبارسنجی کن:

1. بارگذاری Content Pack و اعتبارسنجی Schema/Source/Renderer.
2. نمایش Stage و Activity درست.
3. ثبت تعامل و ارزیابی پاسخ.
4. مسیر پاسخ درست و نادرست، Hint، Retry، Undo و Reset.
5. ثبت Attempt و Completion در محدودهٔ صحیح.
6. بستن/بازگشایی نشست و Resume همان مقصد.
7. محاسبهٔ Evidence بدون ادعای Mastery.
8. اجرای مسیر صوت خاموش/مفقود/خراب و Reduce Motion.
9. رد Asset و Renderer نامعتبر.

در پایان `docs/implementation/P2_FINAL_REPORT_FA.md` را کوتاه بنویس: تغییرات، Commitها، تست‌های واقعاً اجراشده، موارد تأییدنشده، ریسک‌ها و تصمیم Gate. ماتریس‌های تخصصی را تکرار نکن؛ به آن‌ها لینک بده.

## ۵. Gate نهایی P2

- [ ] مسیر Content Pack تا Renderer و Evidence با Fixture معتبر کار می‌کند.
- [ ] قرارداد Stage/Activity و عدم امتیازدهی Stage محتوایی رعایت شده است.
- [ ] پاسخ صحیح/نادرست، Hint، Retry، Undo، Reset و Advance تست شده‌اند.
- [ ] Draft، Attempt، Completion، Review و Resume از هم جدا و قابل بازیابی‌اند.
- [ ] هیچ داده یا شناسه‌ای بی‌دلیل حذف یا بازنویسی نشده است.
- [ ] نبود/خاموشی/خرابی صوت و TTS fallback تجربه را نمی‌شکند.
- [ ] Reduce Motion و دسترس‌پذیری مسیر اصلی رعایت شده‌اند.
- [ ] Asset/Manifest خراب یا تأییدنشده وارد Release نمی‌شود.
- [ ] Content Studio خروجی Draft قابل اعتبارسنجی می‌دهد و Runtime را خودکار تغییر نمی‌دهد.
- [ ] تست‌ها و Validatorهای مرتبط اجرا شده‌اند و نتیجه واقعی ثبت شده است.
- [ ] هیچ محتوای Draft به Released تبدیل نشده است.

اگر همهٔ موارد فنی P2 آماده باشند ولی تست‌های وابسته به Emulator/دستگاه اجرا نشده باشند، وضعیت را صریحاً `P2_IMPLEMENTATION_COMPLETE_ANDROID_VERIFICATION_DEFERRED` ثبت کن؛ آن‌ها را PASS ننام. `P2_READY_FOR_P3` فقط وقتی مجاز است که هیچ Blocker فنی حل‌نشده‌ای باقی نمانده باشد. تأیید آموزگار انسانی و آزمون کودک همچنان Gateهای پذیرش/انتشار بعدی‌اند.

## ۶. تست و محدودیت Build

در طول P2:
- تست‌ها و Validatorهای مرتبط Python، JSON Schema و Node را اجرا کن؛ برای نمونه `validate_contracts.py`، `test_local_sqlite_migrations.py`، `validate_audio_bundle.py`، `test_visual_assets.py`، `validate_interaction_draft_owner.py` و تست‌های Content Studio.
- تست Android/JVM یا Instrumentation لازم را اضافه کن، اما نتیجهٔ اجرا نشده را موفق گزارش نکن.
- طبق تصمیم مالک، Gradle Build، Lint، Domain JUnit نهایی، Full Emulator و APK/AAB تا P8 اجرا نشوند. اجرای تست Android نیازمند Build/Emulator نیز به P8 منتقل شود، مگر مالک بعداً صریحاً اجازه دهد.
- هیچ APK، فایل امضاشده، داده شخصی یا خروجی موقت را Commit نکن.

## ۷. پژوهش و منابع رسمی

تحقیق فنی P2 باید به‌روز و مبتنی بر مستندات رسمی باشد؛ ادعای رقبا یا کتابخانه‌ها را جایگزین تست پروژه نکن.

- [Accessibility in Jetpack Compose](https://developer.android.com/codelabs/jetpack-compose-accessibility) — semantics، نام‌گذاری کنترل‌ها، TalkBack و حداقل ۴۸dp.
- [Make apps more accessible](https://developer.android.com/guide/topics/ui/accessibility/apps) — کنترل‌های ساده و هدف لمسی.
- [Testing in Jetpack Compose](https://developer.android.com/codelabs/jetpack-compose-testing) — تست Semantics و تعامل.
- [Compose testing common patterns](https://developer.android.com/develop/ui/compose/testing/common-patterns) — آزمون State Restoration.
- [Room migration guidance](https://developer.android.com/training/data-storage/room/migrating-db-versions) — Migration افزایشی و حفظ داده.
- [Test and debug your Room database](https://developer.android.com/training/data-storage/room/testing-db) — تست پایگاه داده و Migration.
- [Manage audio focus](https://developer.android.com/media/optimize/audio-focus) — Audio Focus، وقفه و رفتار پخش.
- [Compose animation quick guide](https://developer.android.com/develop/ui/compose/animation/quick-guide) — انتخاب API و کاهش کار در فاز انیمیشن.

## ۸. قواعد ثابت اجرا

1. `AGENTS.md`، `IMPLEMENTATION.md`، Playbook و این سند را پیش از شروع بخوان.
2. مستقیماً روی `main` کار کن؛ پیش و پس از هر Commit، HEAD را بررسی کن.
3. قبل از افزودن کلاس، Schema، Dependency یا ابزار جدید، مالک فعلی رفتار را پیدا کن.
4. Room v5، شناسه‌ها، ترتیب Activityها، Pack/Release و شواهد را حفظ کن.
5. Backend، CMS، حساب کودک/والد، Cloud Sync، Analytics، پرداخت و داده هویتی خارج از MVP هستند.
6. P2 را به تولید انبوه درس، تغییر ترتیب کتاب، Character Bible، Motion/Sound Bible یا Golden Vertical Slice گسترش نده؛ این‌ها فازهای بعدی‌اند.
7. کامنت کوتاه؛ لاگ تشخیصی، فشرده و بدون داده شخصی.
8. پس از هر زیرمرحله، `IMPLEMENTATION.md` را با شواهد واقعی به‌روز کن.
9. پس از P2.8 و ثبت گزارش نهایی، متوقف شو و برای شروع فاز بعدی منتظر دستور مالک بمان.

### مشاهده P2.0 روی 95b0f25

PilotContentRepository ترتیب stageMap را می‌خواند و ActivityContentValidator با Registry کنترل می‌کند. PilotViewModel مالک نشست و ارسال به موتور یادگیری است. PilotActivityScreen و ActivityPromptRenderer نمایش می‌دهند. PilotProgressRepository در تراکنش Room v5 پاسخ و تکمیل را ثبت می‌کند. Review مسیر جدا دارد. LessonActivityOrderingTest، ActivityInteractionStateMachineTest و PilotProgressPersistenceTest به‌ترتیب ترتیب، گذار و بازگشایی را پوشش می‌دهند. نقاط بررسی تکمیلی شامل جفت نقش و milestone، تکرار ارسال پیش از Advance، نبود Manifest صوت، کنترل حرکت و مرز خروجی Studio است. ۲۴ تعریف و ۱۰ نوع فعال متمایزند.
