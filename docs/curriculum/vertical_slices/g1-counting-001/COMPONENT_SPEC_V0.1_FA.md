# مشخصات کامپوننت‌ها — Vertical Slice شمارش

**نسخه:** 0.1 · **وضعیت:** Design Draft · **مبنای بصری:** MA-04 v0.6 و High-Fidelity موجود، با حفظ رنگ/شکل و RTL پروژه.

## ۱. اصل معماری

- کامپوننت‌ها داده‌محور باشند؛ منطق شمارش/ارزیابی داخل Domain بماند.
- Compose وضعیت دیداری و تعامل را اجرا کند؛ پاسخ صحیح یا سیاست تسلط را از خودش استنتاج نکند.
- شیء قابل شمارش، مدل بصری، متن، صدا و وضعیت پاسخ لایه‌های جدا باشند.
- پوسته هفت‌مرحله‌ای به‌صورت `LessonStageScaffold` و داده مرحله از محتوا بیاید؛ یک صفحه واحد برای همه فعالیت‌ها حفظ شود.
- تا وقتی مدل فعلی Attempt/Evidence ارزیابی نشده، Room v5 تغییر نکند. مرحله‌های غیرتعاملی را به‌صورت داده/وضعیت UI مدیریت کنید؛ رویدادهای مهارتی فعلی از مسیر موجود ذخیره شوند.

## ۲. کامپوننت مشترک

| نام | مسئولیت | ورودی اصلی | دسترس‌پذیری |
|---|---|---|---|
| `LessonStageScaffold` | عنوان، پیشرفت مرحله، محتوای اصلی، خروج/ادامه | stageIndex, stageCount, title, content | پیشرفت متنی و غیررنگی؛ فوکوس RTL |
| `AudioInstruction` | پخش دستور فارسی | audioAssetId, textFallback, enabled | متن جایگزین، کنترل روشن/خاموش |
| `ReplayAudioButton` | تکرار صدا | audioState | برچسب TalkBack و حالت پخش |
| `MascotGuide` | نمایش ژست مناسب | pose, contentDescription | اندازه محدود؛ تزئینی در صورت تکرار متن |
| `PrimaryAction` | تنها اقدام اصلی صفحه | label, enabled, onClick | حداقل ناحیه لمس مطابق Design System |
| `HintPanel` | نمایش سرنخ سطح‌دار | currentLevel, hints | درخواست آگاهانه؛ سطح در متن مشخص |
| `FeedbackPanel` | پاسخ درست/تلاش دوباره | feedbackState, text | رنگ به‌تنهایی کافی نیست |
| `AccessibleChoice` | انتخاب عدد/گزینه | options, selected, onSelect | semantics انتخاب‌شده و فوکوس |
| `PersianNumberText` | ارقام و نمادهای فارسی | value, direction | فونت/RTL و TalkBack |
| `EvidenceCapture` | جمع‌آوری شواهد موجود | skillId, attemptEvidence | جداسازی مهارت‌ها و عدم اعلام خودکار تسلط |

## ۳. کامپوننت تخصصی شمارش

| نام | رفتار | قرارداد/قید |
|---|---|---|
| `CountingBoard` | بوم اشیای شمارش و ناحیه اشیای شمرده‌شده | عدم هم‌پوشانی؛ چیدمان از داده |
| `CountableToken` | نمایش یک شیء قابل لمس | assetId، id پایدار، state عادی/شمرده‌شده |
| `TouchTraceOverlay` | نشان‌دادن شیء لمس‌شده | متن/علامت علاوه بر رنگ؛ عدم دوبارشماری |
| `CountedTray` | نمایش اشیای پردازش‌شده | حفظ تناظر یک‌به‌یک و شمارش آسان |
| `FiveFrame` | قاب پنج‌خانه‌ای | ۵ خانه برابر؛ filledCount از ۰ تا ۵ |
| `FingerModel` | نمایش مقدار با انگشت | نمایش مکمل؛ کنترل چپ/راست و semantics |
| `OneToOneConnector` | اتصال شیء به خانه/نشان | فقط وقتی به فهم کمک می‌کند؛ بدون شلوغی |
| `QuantitySymbolMatcher` | پیوند مقدار و رقم | مقدار از Domain، رقم پویا |
| `TransferScene` | ارائه زمینه/شیء تازه | همان هدف؛ asset/layout متفاوت |
| `SkillEvidenceCard` | نمایش نوع شاهد | CNT-001 و CNT-002 جداگانه |

## ۴. قرارداد تعامل شمارش

- ورودی مورد انتظار: مجموعه شناسه‌های یکتا و تعداد مجاز حداکثر ۵.
- ترتیب لمس آزاد؛ مقایسه آرایه به ترتیب شناسه ممنوع.
- موفقیت فقط وقتی همه شناسه‌های مورد انتظار دقیقاً یک بار ثبت شده باشند.
- شناسه ناشناخته، تکراری یا مجموعه ناقص رد شود.
- برای کاربرانی که لمس هر شیء برایشان دشوار است، انتخاب از فهرست/حالت دکمه‌ای جایگزین باشد.

## ۵. موارد خارج از دامنه این Slice

`TenFrame`, `TensOnesMat`, `NumberLine`, `BalanceScale`, `ClockFace`, `ShapeCanvas`, `DataGrid`, `GuidedCalculatorPad`, `ProblemStepSequencer` در کتابخانه پایه بعدی قرار دارند؛ در این درس پیاده‌سازی نمی‌شوند.


## ۹. وضعیت پیاده‌سازی بومی Compose — ۲۷ نوامبر ۲۰۲۶

| جزء | وضعیت | محدودیت/یادداشت |
|---|---|---|
| `LessonStageScaffold` | `draft_implemented` | مسیر پیش‌نمایش مستقل؛ Build واقعی نشده |
| `CountingBoard` | `draft_implemented` | سه variant؛ حداکثر ۵ شناسه یکتا |
| `CountableToken` | `draft_implemented` | وضعیت لمس‌شده و Semantics؛ توکن لمس‌شده قفل می‌شود |
| `CountedTray` | `draft_implemented` | خلاصه دیداری مجموعه شمرده‌شده |
| `FiveFrame` | `draft_implemented` | ۵ خانه با تعداد خانه‌های پر پویا |
| `FingerModel` | `draft_implemented` | نمایش برداری ساده؛ نیازمند آزمون فهم کودک |
| `PersianNumeralCard` | `draft_implemented` | مقدار پویا با ارقام فارسی |
| `AudioInstruction` / `ReplayAudioButton` | `not_implemented` | صوت فارسی هنوز تولید/تأیید نشده؛ کنترل غیرفعال یا ساختگی اضافه نشد |
| `EvidenceCapture` پایدار | `not_implemented` | شواهد فقط در حافظه پیش‌نمایش‌اند؛ قبل از تغییر Room، نگاشت مدل Attempt و ADR لازم است |

گزارش دقیق: `06_Prototype/NATIVE_COMPOSE_VERTICAL_SLICE_IMPLEMENTATION_REPORT_V0.1_FA.md`. وضعیت `draft_implemented` معادل `implemented/tested/released` نیست.
