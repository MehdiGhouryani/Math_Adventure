# ADR-023 — معماری بازی و اپلیکیشن Flutter/Flame
تاریخ: 2026-12-18 | تصمیم مالک: مسیر جدید تأیید و برای توسعه قفل شد.
مبنای بازبینی: b4b4d51bb15c74358937e4ae9e18695744ee44a6.
وضعیت تصمیم: ACCEPTED / جهت فناوری قفل است؛ Gate اثبات عملی و نسخه‌های حل‌شده وابستگی باز است.

## مسئله و گزینه‌ها
هدف: تجربه کودک ۶–۷ ساله نزدیک به کیفیت تعامل محصولات موفق مانند Khan Academy Kids و Moose Math، با هویت مستقل و تولید عمدتاً کدمحور توسط AI از GitHub. دامنه پایه اول، پوشش کامل واحدهای محتوایی؛ ۴۰۰–۵۰۰ صرفاً مثال مالک است، نه هدف، حداقل یا سقف. نمونه فعلی Kotlin دارای موتور آموزشی، قراردادها و تست‌های ارزشمند است، اما UI کارت‌محور برای هدف جدید کافی نیست.
| گزینه | اپ + بازی | ساخت و نگهداری AI | ریسک |
|---|---|---|---|
| Flutter + Flame | GameWidget در درخت Flutter، صحنه و اجزای بازی | یک زبان، فایل متنی، تست Flutter، پیش‌نمایش وب | کیفیت هنر و فیزیک/صدا روی دستگاه باید اثبات شود |
| Godot | موتور دوبعدی/فیزیک قوی، UI اختصاصی | CLI/headless و فایل‌های متنی دارد | بازنویسی پوسته، ناوبری، دسترس‌پذیری و ذخیره؛ ترکیب دو Runtime در صورت embedding |
| Kotlin + Compose | حفظ کامل سرمایه فعلی | کدمحور و تست‌پذیر | نیاز بیشتر به توسعه دستی زیرساخت صحنه، فیزیک و اجزای بازی |
| Unity | بازی و ابزار تولید قوی | توسعه C# و batch ممکن | هزینه و پیچیدگی pipeline/editor و یکپارچه‌سازی پوسته برای این پروژه |
انتخاب Flutter + Dart + Flame. مقایسه کیفی است، نه بنچمارک یا ادعای فناوری داخلی Khan Kids. عدم وابستگی به ویرایشگر GUI شرط پایه است.

## تصمیم فناوری
- Flutter stable / Dart همراه SDK؛ Android مقصد اصلی، Web ابزار پیش‌نمایش و QA با داده مصنوعی؛ iOS فعلاً خارج دامنه. SDK seed: 3.50.0 (انتشار رسمی 2026-11-11). Flame seed: 1.38.2. seed به معنی lockfile حل‌شده یا سازگاری تست‌شده نیست.
- Flame برای World/Camera/Component، لمس، drag، sprite/spritesheet، effects، برخورد ساده، particle و چرخه حیات؛ استفاده مجدد از API موتور، نه بازنویسی موتور فریم/فیزیک.
- flame_forge2d/Forge2D برای فیزیک واقعی فقط در مکانیزم نیازمند آن (جاذبه، اجسام صلب، اتصال، برخورد). نسخه کاندید 0.20.0 تغییر بزرگ API و binding Box2D v3 دارد؛ Android/Web و سازگاری دقیق را جداگانه اثبات کن. شمارش و ارزیابی وابسته به موقعیت شناور یا ترتیب callback برخورد نباشند.
- flame_audio (کاندید 2.12.2) برای صوت؛ سرویس واحد با کانال narration/music/sfx، اولویت گفتار، ducking، لغو صوت قدیمی، توقف با pause/exit، mute مستقل، متن جایگزین. فارسی ضبط‌شده/تولید مجاز و فایل آفلاین؛ نه TTS وابسته به شبکه. فایل صوتی واقعی و کیفیت انسانی هنوز تأیید نشده.
- flutter_riverpod (کاندید 3.5.0) برای DI و وضعیت اپ؛ ابتدا بدون codegen اضافه مگر نیاز؛ state داغ فریم داخل Flame، نه provider سراسری. پل ساده event/command؛ flame_riverpod فقط اگر نیاز اثبات شد.
- SQLite با Drift برای پیشرفت محلی؛ drift_flutter (کاندید 0.3.1) و drift/drift_dev سازگار در Gate تعیین شوند. وب نیازمند WASM/worker و بررسی mode ذخیره است؛ preview با repository حافظه‌ای و داده مصنوعی تا اثبات persistence. فایل Room قدیمی هرگز مستقیم overwrite نشود.
- video_player (کاندید 2.14.1) برای ویدیوهای کوتاه محلی، caption/کنترل پخش و حالت خطا؛ animation timeline در Flame برای آموزش تعاملی اولویت دارد. autoplay وب و codec/حجم/آفلاین نیاز به تست دارند.
- Character animation پایه: sprite sheet PNG/WebP، pose/state machine، حرکت و timeline کدمحور، فایل توصیف anchor/frame/duration/clip. ابزار تولید asset قابل اجرای CLI با seed، manifest و license. Rive/Lottie اختیاری پس از اثبات CLI/مجوز/نسخه و Web/Android؛ هیچ فایل باینری غیرقابل بازتولید شرط توسعه نیست.
- فقط dependency مورد نیاز slice را نصب کن. نسخه مستقیم pin، pubspec.lock commit، dependency override ممنوع مگر ADR و تاریخ انقضا؛ SDK exact pin در app/.flutter-version و CI، ثبت Dart/Flutter doctor و حل وابستگی واقعی. major upgrade نیازمند ADR/گیت.
- بدون backend، auth، sync، ads، analytics، CMS یا داده شناسایی کودک.

## معماری مرزی
یک Flutter app، بدون monorepo package یا چند موتور موازی تا اثبات نیاز.
```
app/
  lib/
    app/           # router, shell, lifecycle, composition root
    domain/        # pure Dart: learning/evaluation/session/evidence
    data/          # content adapters, persistence repositories
    game/          # Flame scene host, reusable components, input, motion
    activities/    # mechanic implementations, registry, media player adapters
    services/      # audio, asset loading, clock, diagnostics
    features/      # map, library, settings, parent area only if approved
  assets/          # staged runtime packs; future original art/audio
  test/            # domain, widget, mechanic, parity, golden
  integration_test/# device/browser scenarios
contracts/         # shared platform-neutral versioned schemas
tools/             # deterministic authoring/validation/export
android/           # preserved Kotlin reference and legacy runtime
```
مبدأ حقیقت: contracts + محتوای فعلی در android/app/src/main/assets تا cutover صریح. app فقط import/export تولیدشده و checksum از منبع؛ هیچ نسخه دستی دوم. Flutter presentation/Flame -> application/session commands -> pure Dart domain -> repository ports -> data adapters. domain بدون import Flutter/Flame/Drift. هیچ renderer حق ثبت مستقیم نمره، DB یا unlock ندارد. جریان نمونه: ActivitySpec validated -> registry -> game scene -> semantic action -> evaluator -> feedback/evidence -> transactional progress -> next activity. pause/resume/dispose مالکیت session و audio/camera/input را صریح کند. UI state از نتیجه domain؛ گیم state فقط presentation. RNG seed/clock injectable؛ deterministic evaluator مستقل از fps. duplicate events idempotent، undo/reset/redo با قواعد مهارت. هیچ تولید مهارت خودکار از تعداد تلاش.

## مقیاس محتوای قابل توسعه
تعریف سلسله مراتب curriculum -> world -> chapter -> mission/lesson -> ordered stage -> unit. unitKind: guided-demo / interactive-game / practice / story / video / reflection / offline-instruction؛ شمارش دقیق و تفکیک unit/graded activity/skill در گزارش محتوا. این نام‌ها طرح معماری‌اند، نه schema فعال. هر واحد ID پایدار، objective/skill/source trace، prerequisite، locale، mechanic key، parameters، expected evidence، accessibility alternative، narration/asset IDs و revision دارد. تنوع از داده و ترکیب مکانیزم‌های آزموده، نه فایل Dart به ازای هر درس. registry whitelist و schema version؛ JSON data-only بدون اجرای کد یا URL خارجی. داستان و ترتیب pedagogical در داده نسخه‌دار، نه navigation hardcoded؛ هفت گام آموزشی فعلی تا تصمیم متخصص حفظ شود. واحد غیرسنجشی Completion آموزشی جعلی تولید نمی‌کند. برنامه محتوا، شخصیت‌ها و طراحی دنیای نهایی فعلاً متوقف.

## دارایی، عملکرد و امنیت
Asset ID مستقل از path، manifest شامل hash/size/license/author/locale/clip/alt و provenance؛ fail fast برای asset مفقود و manifest invalid. بارگیری pack/scene lazily، آزادسازی cache/audio، عدم preload کل واحدهای محتوایی. فایل‌های بزرگ، ویدیو و source art با بودجه و سیاست Git/LFS جدا بعد از تحقیق؛ فایل تولیدشده با ابزار بازتولیدپذیر و asset مورد نیاز runtime قابل دریافت آفلاین. Web preview بدون داده کودک و بدون اتکا به اینترنت در production Android. RTL برای متن، جهت مستقل اعداد/محور، TalkBack/semantics و alternative tap برای drag، 48dp targets، 320dp layout، بزرگنمایی فونت، reduce-motion، no forced timers/rewards. لاگ فشرده diagnostic بدون داده کودک.

## مهاجرت و معیار Gate
Kotlin، Room v5، Pilot IDs، ترتیب، schema، آزمون‌ها و گزارش‌های P0–P4 محفوظ. توسعه UI/lesson قدیمی freeze، اصلاح ضروری فقط با تصمیم مالک. ADR-001/002/003/022 فقط برای runtime قدیمی؛ ADR-007/008/009/010/011/016/017/018 و اصول محتوایی همچنان معتبر. ADR-019/020/021 و قراردادها تا مهاجرت بررسی شوند، نه حذف. app جدید application ID موقت جداگانه؛ قبل از جایگزینی Android موجود، تصمیم signing/package، backup، مهاجرت idempotent داده از Room و rollback؛ بدون تغییر فایل DB واقعی تا آزمون fixture و تأیید مالک. 
Gate A0: سند و مسیر repo آماده؛ A1: toolchain/dependency lock، analyze/unit/widget، نمونه خنثی Flutter+Flame روی Web، smoke Android با اجازه مالک؛ A2: یک مکانیزم نمونه + motion/physics/audio/video/asset pipeline، parity evaluator و progress/migration fixtures، lifecycle/accessibility/performance. برای هر مورد evidence: SHA، نسخه، command، log/artifact واقعی؛ browser preview جایگزین Android و human QA نیست. اهداف اولیه: 60fps target روی دستگاه مشخص، 30fps minimum عملی فقط پس از اندازه‌گیری، لمس و خروج بدون state leak، no network in core Android. بررسی 320dp/فونت 200% و reduced motion. گیت نسخه و نمونه عملی باز است. پیش‌تولید و مشخصات D01–D13 مستقل از A1/A2 مجاز؛ D14/D15 نیازمند شواهد فنی و تأیید مالک؛ سپس نمونه درس، داوری و تولید مرحله‌ای.

## منابع رسمی بررسی‌شده (2026-12-18)
- Flutter architecture: https://docs.flutter.dev/app-architecture/guide و https://docs.flutter.dev/app-architecture/recommendations — جداسازی و تست‌پذیری.
- Flutter SDK: https://docs.flutter.dev/install/archive و https://flutter.dev/blog/whats-new-in-flutter-3-50 — stable و تغییرات ابزار؛ نسخه patch/امنیت بازبینی قبل از انتشار.
- Flame: https://pub.dev/packages/flame ؛ https://docs.flame-engine.org/latest/flame/game_widget.html ؛ https://docs.flame-engine.org/latest/flame/components/components.html ؛ https://docs.flame-engine.org/latest/flame/effects/effects.html ؛ https://docs.flame-engine.org/latest/flame/rendering/images.html — integration و reusable animation.
- Physics: https://docs.flame-engine.org/latest/flame/collision_detection.html ؛ https://pub.dev/packages/flame_forge2d — برخورد ساده vs فیزیک و ریسک نسخه جدید.
- Audio: https://pub.dev/packages/flame_audio ؛ state: https://pub.dev/packages/flutter_riverpod ؛ DB: https://pub.dev/packages/drift_flutter و https://drift.simonbinder.eu/platforms/web/ ؛ video: https://pub.dev/packages/video_player — پلتفرم و محدودیت‌های integration.
- QA: https://docs.flutter.dev/testing/overview ؛ https://pub.dev/packages/flame_test ؛ https://docs.flutter.dev/deployment/web ؛ https://docs.flutter.dev/ui/accessibility ؛ https://docs.flutter.dev/ui/internationalization.
- Alternative: https://docs.godotengine.org/en/stable/tutorials/editor/command_line_tutorial.html — Godot هم headless دارد، ادعای ناممکن بودن AI/CI صحیح نیست.
- مستندات latest ممکن است از نسخه pin جلوتر باشند؛ API نسخه دقیق را زمان پیاده‌سازی با pubspec/lock و تست تطبیق بده. منابع فوق قابلیت فناوری را مستند می‌کنند، نه کیفیت خروجی محصول.
