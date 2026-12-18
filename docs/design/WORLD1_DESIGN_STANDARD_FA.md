# قرارداد قفل طراحی World 1 — Math Adventure
نسخه 1.0 | 2026-12-18 | وضعیت: DESIGN_STANDARD_LOCKED (تأیید مالک در گفتگو)؛ نه WORLD1_DESIGN_LOCKED.
مبنا: 8b09719ca5daf819b021fd9ba17d8a001cbadaa3. جهت فنی ADR-023. دامنه فقط دنیای ۱؛ هیچ تغییر Runtime، قرارداد فعال، محتوا، شناسه، یا دارایی در این مرحله.
مرجع وضعیت و اقدام بعدی فقط IMPLEMENTATION.md است.

## 1. دامنه و سلسله مراتب
کتاب C105 چاپ ۱۶ سال ۱۴۰۵، صفحات چاپی ۱–۳۵، ۵ بخش، ۷ درس، ۴۹ گام، ۴۱ فعالیت فعال Draft. [فهرست ردیابی فعلی](WORLD1_ACTIVITY_BASELINE_FA.md). ۷ درس با ۵ بخش کتاب یکی نیست. ۴۰۰–۵۰۰ فقط مثال مالک است؛ تعداد نهایی کل پایه و World 1 تابع پوشش آموزشی، تنوع معنادار و بازبینی است، نه سهمیه، حداقل یا سقف. Candidate/QA preview فعال نیست. هدف هر فعالیت حفظ می‌شود مگر بازبینی منبع/آموزشی، دلیل و تصویب تغییر را ثبت کند. ۷ گام آموزشی موجود حفظ می‌شوند؛ هر گام می‌تواند ۰، ۱ یا چند واحد اجرایی داشته باشد و هر گام غیرسنجشی لزوماً بازی یا شاهد یادگیری نیست.
ساختار: Grade -> World -> book section (trace, not necessarily a navigation screen) -> Lesson/Mission -> Stage -> Unit. Activity ID قدیمی در مهاجرت حفظ؛ برای واحد جدید ID و crosswalk نسخه‌دار لازم؛ حذف/تقسیم/ادغام فقط با دلیل و migration decision. ترتیب canonical از StageMap، نه ترتیب خام JSON یا شماره suffix.
نوع واحد: story/cutscene، guided demo، interactive game، guided practice، transfer/review، video، reflection، real-world tool instruction. نوع رسانه و نوع سنجش مستقل. تعداد هر دسته جداگانه گزارش شود.

## 2. اصول قفل‌شده
- ریاضی وسیله حل مسئله داستانی است، نه دروازه یک پاداش تزئینی. هر کنش، بازنمایی یا روایت باید هدف یادگیری یا پیوستگی جهان را توجیه کند.
- جهان، درس و واحد هرکدام رابطه علت/نتیجه داستانی دارند؛ تمرین کوتاه یا مرور لزوماً روایت مفصل ندارد. روایت نباید ترتیب منبع، پیش‌نیاز یا مفهوم را تحریف کند.
- ظاهر کودک‌پسند نزدیک به benchmark، ولی شخصیت، طراحی و صدا اصیل و دارای حقوق استفاده. تقلید مستقیم برند/دارایی ممنوع.
- هدف واحد، کنش اصلی واضح، گویندگی فارسی کوتاه، نمایش عملی، فرصت عمل و بازخورد فوری. تزئینات و حرکت از تمرین ریاضی توجه ندزدند.
- بدون تایمر اجباری، محدودیت خطا/جان، شرم، دشمن تنبیهی، streak اجباری، قفل آموزشی با جایزه، یا mastery مبتنی بر ۸۰٪/زمان/ستاره بدون سند مستقل. تشویق به تلاش، نه سرعت؛ hint سطح‌بندی شده بدون لو دادن پاسخ در سنجش. مشاهده و تکمیل با شواهد mastery یکی نیستند.
- RTL در متن؛ جهت ریاضی مستقل، اهداف لمس حداقل 48dp، روش tap جایگزین drag در موارد ممکن، TalkBack، متن/زیرنویس اختیاری و کاهش حرکت، فونت بزرگ، توقف/تکرار صدا. بدون داده خصوصی کودک/شبکه در مسیر اصلی.
- طراحی قبل از تولید؛ استفاده از اجزای مشترک، پارامترهای JSON و registry whitelist؛ نه یک موتور یا کلاس بزرگ برای هر درس.
- مبنای موفقیت: هم‌راستایی با مهارت، فهم مستقل کودک، تعامل با معنا، کیفیت گرافیک/صدا، عملکرد واقعی و تست‌پذیری. زیبایی به تنهایی اثربخشی نیست.

## 3. قراردادهای مشترک (Bible)
در docs/design/ زیرمجموعه World 1 فقط هنگام نیاز اسناد تخصصی کوچک بساز. از تکرار قواعد مشترک در تک‌تک فعالیت‌ها پرهیز کن. هر مرجع شناسه و نسخه ثابت داشته باشد.
| سند | خروجی اجباری |
|---|---|
| World Bible | هدف و پیشینه داستان، نقشه، نقاط ورود/خروج و وضعیت جهان، زنجیره مأموریت‌ها، دلیل ریاضی هر مأموریت، مسیر بازگشت/مرور |
| Art Bible | palette، شکل و silhouette، تناسب، outline/نور/بافت، تایپوگرافی فارسی/اعداد، کنتراست، نمونه صحنه مرجع، grid و safe-area، UI کودک |
| Character Bible | نام/گونه/نقش/رابطه، model sheet و حالات، نسبت/anchor/اندازه، شخصیت و واژگان، voice ID، clips idle/talk/point/hint/happy/celebrate و حرکت مورد نیاز |
| Environment Bible | نقشه مناطق، پس‌زمینه/foreground/midground/play zone، نور/رنگ، دوربین، اشیای مشترک، collision/hit zones، تزئین کم‌مزاحمت، سازگاری با اندازه صفحه |
| Audio Bible | صدای شخصیت‌ها، narration، SFX، موسیقی/ambient، priority/ducking/mute/replay/pause/stop، نبود overlap، متن جایگزین، کیفیت و provenance |
| Mechanics Bible | خانواده مکانیک‌ها، semantic action، allowed input، evaluator/answer contract، hint/error states، snap/hitbox/physics، accessibility، state persistence، تست و component reuse |
| Curriculum & Story Path | trace صفحه و هدف، پیش‌نیاز، ترتیب stage، نقاط انتقال و مرور، evidence، mapping شناسه‌های فعلی، رفع یا ارجاع تعارض |
| QA standard | معیار بصری/تعامل/آموزش/فنی، fixture، golden/reference، آزمون انسانی و کودک، gate و نسخه |
هنوز نام/ظاهر شخصیت، رنگ دقیق، نقشه هنری، دیالوگ و محیط نهایی تأیید نشده. نباید به‌عنوان تکمیل Bible گزارش شوند.

## 4. فرضیه داستانی ثبت‌شده برای بررسی
«آماده‌سازی باغ برای جشن بزرگ»: کودک به ساکنان باغ کمک می‌کند. این جهت داستانی پذیرفته برای تحقیق است، نه سناریوی نهایی؛ بررسی منبع و continuity قبل از قفل جزئیات.
| درس | مأموریت پیشنهادی | اثر قابل مشاهده پیشنهادی |
|---|---|---|
| شمارش | جمع‌آوری وسایل جشن | وسایل آماده |
| الگو | تزئین مسیر | مسیر منظم |
| جفت‌سازی | آماده‌کردن میز مهمانان | جای هر مهمان کامل |
| قدم جلو/عقب | رساندن بسته‌ها | بسته به مقصد می‌رسد |
| ساخت مقدار پنج | آماده‌کردن بسته‌ها | بسته با مقدار مورد نیاز |
| شکل/جدول | ساخت و ساماندهی غرفه | غرفه‌ها و ثبت اقلام |
| ترکیب/برداشتن | پذیرایی | گروه‌ها و مقدار باقی‌مانده |
[World Bible v0.1](WORLD1_WORLD_BIBLE_FA.md) این فرضیه را با ۱۲ خوشه و ۵۸ T-ID تفصیل می‌دهد؛ برای پیش‌تولید از آن استفاده شود. نام‌ها و جزئیات هنوز در قفل D15 تأیید نشده‌اند. این زنجیره باید در شناسنامه هر درس با اهداف واقعی تطبیق داده شود. هیچ اسم شخصیت یا عدد جدید را از روی داستان به کتاب نسبت نده.

## 5. Activity Specification v1 — 20 بخش الزامی
برای هر واحد و گام، همه بخش‌های مرتبط باید مقدار مشخص داشته باشند؛ N/A همراه دلیل مجاز است، TBD در نسخه DESIGN_LOCKED ممنوع. واحد غیرسنجشی صریحاً no-learning-evidence. داده‌های مشترک با ID و نسخه ارجاع شوند.
| شماره | فیلد/گروه | محتوای الزامی برای قفل |
|---:|---|---|
| 01 | identity | ID پایدار/نسخه/نوع/عنوان فارسی/شناسه قدیمی/lessonId/stageId/worldId/order |
| 02 | source_trace | چاپ، صفحات واقعی، skill IDs، prerequisite و شواهد، provenance؛ اختلاف با منبع ثبت شود |
| 03 | learning_goal | رفتار قابل مشاهده، هدف اصلی/فرعی، دشواری و بازنمایی؛ دلیل نیاز به این واحد |
| 04 | path | واحد قبل/بعد، ورودی/خروجی داستانی، وابستگی آموزشی و مرور؛ نه قفل با جایزه |
| 05 | narrative | مسئله، انگیزه، رخداد و پایان؛ متن دقیق فارسی، dialogue IDs و speaker |
| 06 | storyboard | beatهای شماره‌دار، آغاز/trigger/عمل/مدت پیشنهادی/پایان، thumbnail یا layout مرجع؛ شاخه‌های hint و نتیجه |
| 07 | characters | characterId/role، pose، anchor و محدوده، cue و clip، تعامل یا decorative، ورود/خروج |
| 08 | environment | sceneId، layer IDs، رنگ/نور، play zone و safe areas، parallax/تغییر محیط و شرایط حرکت |
| 09 | objects | instance ID، asset ID، تعداد/نوع/اندازه/موقعیت منطقی، z-order، hitbox، decorative vs interactive، رفتار و حالت |
| 10 | mechanic | mechanicId/version، هدف کودک و قانون عملی، config schema، ربط کنش به مفهوم؛ outcome مستقل از fps |
| 11 | input | gesture، tap alternative، hit targets، ترتیب رویداد و debounce، drag cancel/snap، multi-touch policy |
| 12 | physics | mode none/controlled/Forge2D، collision layers، gravity/friction فقط اگر لازم، حدود scene، reset و deterministic semantic result |
| 13 | states | state/transition/event table؛ Loading/Intro/Playing/Hint/Success/Paused/Exit/Error، resume/retry/undo و dispose، جلوگیری از double completion |
| 14 | guidance | misconceptions، trigger hint (اختیاری یا inactivity بدون فشار)، سطح سرنخ و شرط توقف؛ feedback اشتباه مهربان و قابل اقدام |
| 15 | motion | clip/effect IDs، start/end، duration/easing، particle budget، ورود/خروج، reduce-motion equivalent، no distractor |
| 16 | audio_media | narrator/speaker، متن دقیق، audio IDs، cue و sync marker، music/SFX priority/volume policy؛ media plan بخش ۶ |
| 17 | evaluation | expected semantic action/answer، alternatives، evaluation rule، independent evidence و hint record؛ no automatic mastery؛ non-assessed status |
| 18 | reward | پیام پایان، نتیجه داستانی قابل مشاهده، cosmetic optional، idempotent؛ بدون تنبیه/امتیاز سرعت یا قفل آموزشی |
| 19 | runtime | logical coordinate/layout constraints، camera، component IDs، JSON schema/version، asset manifest، save/resume key، lifecycle، fallback |
| 20 | acceptance | test IDs: correct/incorrect/repeated/idle/rapid/exit-resume/missing asset/audio/no motion/accessibility؛ screenshot references، educator & child gate، QA evidence |
قالب authoring اولیه می‌تواند Markdown/جدول/JSON data-only باشد؛ تغییر schema production فقط پس از A1/A2 و ADR/validation. جدول فوق قرارداد طراحی است، نه تأیید یک schema تازه.
هر beat یک event/condition، action، زمان یا completion condition، visual/audio IDs و state after دارد. برای هر layout، مختصات نرمال‌شده/anchor و محدودیت قابل اجرا تعریف شود؛ UI responsive، نه pixel ثابت به اندازه یک گوشی.
پایان فعالیت یک semantic result به domain/session می‌دهد؛ Flame حق ثبت مستقیم mastery/DB ندارد. cancel timers/subscriptions، audio stop، detach components و حفظ draft هنگام خروج؛ input از صحنه قدیمی نباید جلسه جدید را تغییر دهد.

## 6. رسانه متحرک و ویدئو — تصمیم طراحی قفل‌شده
اولویت: animation interactive in-engine؛ فیلم از پیش رندرشده فقط اگر حرکت/ابزار واقعی، روایت کوتاه یا بازنمایی بهتر از تعامل است. نه MP4 برای همه ۴۱ فعالیت و نه الزام ویدئو برای هر درس.
| نوع | بودجه اولیه طراحی (نه معیار علمی یا تایمر کودک) | کاربرد |
|---|---|---|
| cutscene کدمحور | ۵–۱۵ ثانیه | hook داستان/نتیجه مأموریت |
| guided interactive demo | ۱۰–۳۰ ثانیه برای بخش اولیه | شخصیت یک نمونه نشان می‌دهد؛ سپس pause و عمل کودک؛ زمان عمل کودک آزاد |
| ویدئوی آموزشی محلی | ۲۰–۶۰ ثانیه پیشنهادی؛ بخش‌بندی در صورت نیاز | آموزش ابزار واقعی مثل شابلون/چوب‌کبریت در محیط امن، یا نمایش خاص با دلیل |
نمونه درس شمارش: راهنما یک مهره را لمس می‌کند و صوت هماهنگ پخش می‌شود؛ سپس منتظر عمل کودک. در سنجش مستقل همان پاسخ را قبل از کنش نشان نده. درس الگو: حرکت ساخت یک واحد تکرار، سپس کودک خودش ادامه می‌دهد. درس شکل/ابزار: یک کلیپ کوتاه اختیاری برای دیدن نحوه کار با ابزار واقعی، سپس تعامل یا فعالیت واقعی؛ مشاهده به‌تنهایی evidence نیست.
برای هر clip/demo: mediaId، نوع، learningGoal، ضرورت، storyboard/shot، transcript فارسی، speaker و cues، زمان/مدت بخش‌ها، pause/replay/skip، caption یا توصیف متناسب، transition به عمل بعدی، fallback تصویر/متن/راهنمایی، asset ID/hash/rights/locale/codec/size/resolution، آزمون audio focus/loading/error و offline. مشاهده کامل صرفاً milestone رسانه؛ شاهد پاسخ جدا.
- از autoplay تکراری، شبکه/YouTube در اپ کودک، تبلیغ و فیلم طولانی پرهیز؛ شروع کنترل‌شده، توقف و تکرار واضح، از سرگیری امن؛ خروج و پس‌زمینه شدن playback را متوقف کند؛ موسیقی هنگام گفتار duck/mute.
- Flame SpriteAnimation/Effects و timeline data-only whitelist برای animation اصلی، استفاده از شخصیت/پس‌زمینه مشترک. video_player برای فایل محلی در Flutter؛ در زمان پخش pause یا isolate Flame و restore پس از پایان، dispose player. H.264/AAC MP4 کاندید سازگاری؛ Android/Web واقعی، codec/captions و بودجه حجم باید در A2 اثبات شوند. هیچ فایل ویدئو یا صوت در این مرحله ساخته نشده.
- تولید AI-first: script/storyboard -> اصل دارایی لایه‌ای/pose -> timeline و voice cues -> preview/golden -> QA -> در صورت ضرورت export deterministic با ابزار CLI مثل FFmpeg (آزمایش لازم). کیفیت گویندگی فارسی و حقوق منابع پیش از انتشار؛ لاگ/manifest نه claim ساخت خودکار کامل.
- تعداد کلیپ‌ها پس از audit هفت درس تعیین می‌شود؛ در ابتدا هر درس فقط media لازم و دارای هدف. آزمون با کودک طول/تعداد را اصلاح کند.

## 7. خط تولید و gates W1-D01 تا D15
| گیت | تحویل و معیار پذیرش |
|---|---|
| D01 | benchmark Khan Kids/Moose Math/DragonBox/GCompris و نمونه فنی Flame، شواهد تصویری و منبع رسمی، فرق مشاهده با استنباط |
| D02 | audit تمام ۵ بخش، ۷ درس، ۴۹ گام و ۴۱ فعالیت؛ trace و mapping کامل، موارد تعارض/عدم قطعیت ثبت و تعیین تکلیف؛ خروجی آموزشی Draft |
| D03 | World Bible و continuity map، همه مأموریت‌ها نقش ریاضی روشن داشته باشند |
| D04 | Art Bible و mockups صحنه مرجع، contrast/safe area/RTL |
| D05 | Character Bible با مدل، pose/clip، صدا، نقش و حدود تعامل |
| D06 | Environment Bible و layout/zone/layer/asset map هر منطقه |
| D07 | Audio & media Bible، voice/SFX/music/clip IDs و قواعد هماهنگی |
| D08 | Mechanics Bible، فهرست خانواده‌ها از نیاز واقعی ۴۱ فعالیت، قرارداد semantic input و tests |
| D09 | مسیر پیوسته آموزشی/داستانی، prerequisite/transfer/review، نگاشت شناسه‌ها |
| D10 | مشخصات ۴۹ Stage یا mapping تغییر مصوب، همه مراحل دارای هدف و continuity |
| D11 | شناسنامه ۲۰‌بخشی برای تمام ۴۱ فعالیت و واحدهای اضافه مصوب؛ هیچ TBD بدون تعیین تکلیف |
| D12 | storyboard/interaction state paths و layout مرجع هر واحد؛ success/incorrect/hint/pause/exit |
| D13 | asset registry/manifest کامل، shared vs local، provenance و بودجه حجم؛ شناسه حل‌نشده ممنوع |
| D14 | mapping به ADR-023، registry/component/JSON، تست، persistence، accessibility و رسانه؛ A1/A2 با شواهد واقعی؛ هیچ ادعای device PASS بی‌مدرک |
| D15 | audit مستقل دوگذر (AI آموزشی و منتقد، با برچسب صحیح)، trace/ID/asset/continuity coverage کامل، نمونه طراحی و تأیید مالک؛ سپس WORLD1_DESIGN_LOCKED. بازبینی انسانی و آزمون کودک برای پذیرش آموزشی/انتشار باقی می‌مانند |
فقط قرارداد این گیت‌ها قفل شده، نه خروجی‌های D01–D15. A1/A2 آزمایش خنثی فنی بدون بازنویسی درس مجاز مطابق ADR؛ پیش‌تولید D01–D13 طبق دستور مالک مستقل از آزمون خنثی A1/A2 پیش می‌رود؛ D14/D15 نیازمند شواهد فنی A1/A2 و تأیید مالک است. mockup و دارایی آزمایشی در گیت طراحی مجاز، ولی تولید انبوه و بازنویسی Runtime تا D15 و تأیید مالک ممنوع. پس از D15، یک درس کامل نمونه و ۱۰–۱۵ واحد متنوع پیش از تولید انبوه؛ بررسی کودک هرچه زودتر و بعد از نمونه، نه پس از ساخت همه جهان. تغییر هر تصمیم قفل‌شده با درخواست تغییر، دلیل، اثر بر ID/trace/asset، بازبینی و نسخه جدید.

## 8. شواهد و حدود
- Khan Kids Learning Path: https://khankids.zendesk.com/hc/en-us/articles/360048828572-Learn-more-about-the-Learning-Path و https://www.khanacademy.org/kids/math — ترکیب فعالیت، ویدئو، کتاب و توالی شخصی؛ سازنده، نه اثبات مستقل اثربخشی.
- IES: https://ies.ed.gov/use-work/resource-library/resource/other-resource/teaching-math-young-children-families-and-caregivers — فعالیت واقعی، بازی و پیگیری یادگیری.
- Berney & Bétrancourt 2016، https://doi.org/10.1016/j.compedu.2016.06.005 — اثر متوسط انیمیشن در پژوهش‌های چندرسانه‌ای؛ نه دلیل الزام انیمیشن در همه درس‌ها یا طول خاص.
- https://pmc.ncbi.nlm.nih.gov/articles/PMC9762622/ — coherence/signaling/segmenting و هماهنگی صوت و تصویر؛ طول مطلوب بخش‌ها ثابت نیست.
- https://docs.flame-engine.org/latest/flame/components/sprite_components.html و https://docs.flutter.dev/cookbook/plugins/play-video — امکانات فنی؛ هنوز تست پروژه محسوب نمی‌شوند.
- https://www.w3.org/WAI/WCAG22/Understanding/dragging-movements.html — جایگزین drag در موارد ممکن.
- نمونه‌های تحقیق پیشین: https://www.duckduckmoose.com/educational-iphone-itouch-apps-for-kids/moose-math/ ، https://dragonbox.com/products/numbers ، https://gcompris.net/ ، https://github.com/flutter-team-archive/super_dash ، https://github.com/flutter-team-archive/pinball ، https://github.com/flame-engine/flame/tree/main/examples . پیش از reuse مجوز و سازگاری سورس دقیق بررسی شود. هیچ ادعای یکسان بودن موتور Khan Kids با Flame یا مشاهده عملی همه اپ‌ها وجود ندارد.
