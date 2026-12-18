# W1-D01 — تحقیق مرجع پیش‌تولید
تاریخ 2026-12-18؛ مبنا 31d2e639e5221eb7ebd6de5f28b811ab35422f30. نوع شواهد: مستندات عمومی محصول/پژوهش و مستندات فنی؛ این نوبت اجرای عملی اپ، ضبط صوت، تحلیل فریم به فریم یا آزمون کودک انجام نشده. [مشاهده عملی قبلی سه نمونه وب](P1_PRODUCT_BENCHMARK_V0.1_FA.md) مکمل است، نه تست Khan Kids.

| مرجع و منبع | یافته مستند | تصمیم برای World 1 | محدودیت/آزمون بعدی |
|---|---|---|---|
| [Khan Kids Math](https://www.khanacademy.org/kids/math)، [مسیر](https://khankids.zendesk.com/hc/en-us/articles/360048828572-Learn-more-about-the-Learning-Path)، [شخصیت](https://khankids.zendesk.com/hc/en-us/articles/360049358751-Learn-more-about-the-characters-inside-Khan-Academy-Kids) | راهنمای شخصیت، آموزش کوتاه، ویدئو/کتاب/بازی و مسیر متناسب با مهارت | یک کنش روشن، voice + demo، راهنمای ثابت و مرور اختیاری؛ نه کپی شخصیت یا مسیر چندموضوعی آمریکا | رفتار خطا/بی‌عملی/خروج، صدا، زمان انتقال و چیدمان واقعی نیازمند مشاهده مستقل |
| [Moose Math](https://play.google.com/store/apps/details?id=com.duckduckmoosedesign.km) | فروشگاه آبمیوه و حیوانات، شمارش/تطبیق و نتیجه تزئین شهر | مسئله کاربردی و تغییر محسوس محیط؛ ریاضی علت نتیجه باشد | اقتصاد جایزه، دارایی و سنجش سرعت تقلید نشود؛ عملکرد خطا و کیفیت صدا تأیید نشده |
| [DragonBox Numbers](https://dragonbox.com/products/numbers) | Noomها خود بازنمایی مقدار و قابل دستکاری‌اند | اشیا با رابطه ریاضی پایدار؛ ترکیب، تفکیک، چیدمان متفاوت؛ ظاهر نباید تعداد را پنهان کند | نماد و دامنه از C105، نه از ترتیب محصول؛ دارایی اصیل |
| [GCompris](https://apps.kde.org/education/gcompris/)، [راهنما](https://docs.kde.org/stable_kf6/en/gcompris/gcompris/administration-handbook.html) | تصاویر فعالیت شمارش و ترازو، طیف فعالیت، نرم‌افزار آزاد | مکانیک‌های مستقل و پارامتر دشواری؛ مرجع تنوع، نه سبک هنری اجباری | AGPLv3 در راهنما؛ کپی کد/دارایی ممنوع تا بررسی مجوز؛ استک متفاوت |
| [Super Dash / Flutter toolkit](https://docs.flutter.dev/resources/games-toolkit)، [شرح ساخت](https://verygood.ventures/blog/how-we-built-the-new-super-dash-demo-in-flutter-and-flame-in-just-six-weeks/) | نمونه Flame، ترکیب پوسته و بازی دوبعدی | لایه محیط، Sprite، camera و رفتارهای مشترک | گیم‌پلی سرعتی/رقابتی مناسب مسیر آموزشی نیست؛ سورس/مجوز دقیق در A2 |
| [I/O Pinball](https://flutter.dev/blog/i-o-pinball-powered-by-flutter-and-firebase) | Flame، انیمیشن، collision و physics | فیزیک فقط در مکانیک توجیه‌شده؛ حرکت کنترل‌شده پیش‌فرض | Firebase/leaderboard خارج دامنه، آزمون نسخه فعلی لازم |
| [Flame GameWidget](https://docs.flame-engine.org/latest/flame/game_widget.html)، [Drag](https://docs.flame-engine.org/latest/flame/inputs/drag_events.html)، [Effects](https://docs.flame-engine.org/latest/flame/effects/effects.html)، [Collision](https://docs.flame-engine.org/latest/flame/collision_detection.html)، [Sprite](https://docs.flame-engine.org/latest/flame/components/sprite_components.html) | اجزای مستقل، drag cancel و pointer ID، انیمیشن و hitbox | قرارداد رویداد معنایی، drag/tap alternative، cleanup و sprite states؛ مستقل از ارزیاب | مستندات latest ممکن است جلوتر از pin باشد؛ A2 اثبات عملی |
| [IES WWC](https://ies.ed.gov/ncee/wwc/PracticeGuide/18)، [راهنمای خانواده](https://ies.ed.gov/use-work/resource-library/resource/other-resource/teaching-math-young-children-families-and-caregivers) | توالی رشد عدد، هندسه، الگو و داده، کار با اشیا و بازنمایی | آموزش با عمل، سپس بازنمایی و انتقال؛ مشاهده جدا از پاسخ | عمدتاً سال‌های اولیه؛ تقدم صفحات C105 حفظ شود |
| [Skene et al. 2022](https://doi.org/10.1111/cdev.13730) | مرور نظام‌مند: در برخی پیامدها بازی هدایت‌شده نسبت به آموزش مستقیم بهتر بوده؛ ناهمگونی و راهنمای انسانی | هدف روشن + اختیار عمل + سرنخ تدریجی، نه بازی آزاد بی‌هدف | شواهد راهنمای انسانی مستقیماً اثربخشی اپ ما را اثبات نمی‌کند |

## معیارهای طراحی استخراج‌شده
1. یک مقصد داستانی و یک عمل اصلی؛ کودک بتواند با نمایش/گویندگی شروع کند، بدون وابستگی به خواندن.
2. زمینه خوانا، شیء فعال از تزئین جدا، hitbox ثابت؛ هنگام شمارش حرکت اضافی متوقف یا محدود.
3. کنش آموزشی مستقیماً تغییر معنادار جهان بسازد؛ غلط به اصلاح همان مسئله برگردد؛ نمایش پاسخ قبل از سنجش مستقل ممنوع.
4. شخصیت با cue، حرکت هدفمند و گویندگی فارسی، موسیقی کم‌مزاحمت؛ امکان تکرار/توقف و بی‌صدا؛ عدم ادعای شنیدن واقعی نمونه‌ها.
5. هیچ زمان/تعداد خطای اجباری، unlock مالی یا XP به‌عنوان mastery؛ مسیر مرور مستقل، evidence قابل مشاهده.
6. جهت ریاضی، RTL، 48dp، tap alternative، reduce motion و آزمون کودک؛ UI اپ و GameWidget مرز روشن.
7. خط تولید مشترک asset/scene/voice/animation، اصل مجوز و provenance، پخش آفلاین؛ شمار واحد تابع پوشش هدف است.
## گیت
D01 مطالعه اسنادی و معیارها ثبت شد؛ برای بسته‌شدن کامل، نمونه‌های بصری مشخص با URL/تاریخ/صفحه و توصیف دقیق و در صورت دسترسی مشاهده مستقیم loop ورود، عمل، خطا، راهنما، پایان و صدا ثبت شود. اگر دسترسی نیست N/O صریح و محدودیت پذیرش ثبت شود؛ هیچ ادعای تست کودک یا برابری کیفیت. از تصاویر و سورس فقط برای تحلیل استفاده شود، نه بازنشر.
