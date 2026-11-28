# گزارش بهینه‌سازی حجم پروژه — v0.28.0

تاریخ: ۲۷ نوامبر ۲۰۲۶

## تغییرات امن انجام‌شده

- پنج تصویر بزرگ مفهومی و مرجع به WebP **بدون افت کیفیت** تبدیل شدند؛ تبدیل با بازخوانی و مقایسه بایت‌به‌بایت پیکسل‌های decoded (شامل Alpha) کنترل شد.
- شش ماسکات و پنج تصویر جهان در منابع Android به WebP lossless تبدیل شدند. نام resourceها ثابت مانده و ارجاع‌های `R.drawable.*` نیازی به تغییر نداشتند.
- `ic_launcher_foreground.png` به‌منظور حفظ رفتار فعلی Adaptive Launcher دست‌نخورده باقی ماند.
- یازده کپی byte-identical از پوشه `Generated_Runtime_Assets` حذف شدند؛ منبع یگانه تصاویر Runtime اکنون `android/app/src/main/res/drawable-nodpi/` است. پیش‌نمایش‌ها باقی مانده‌اند.
- اسکریپت تولید و تست Runtime برای WebP به‌روزرسانی شد؛ وابستگی Pillow نیز صریحاً در `requirements-dev.txt` ثبت شد.
- اسناد تاریخی، طرح‌ها، فایل‌های آموزشی، کد Kotlin و قراردادها حذف نشدند. اسکرین‌شات‌های UI با PNG باقی ماندند تا متن و خطوط ظریف شارپ بمانند.

## جدول تبدیل تصاویر

| مسیر قبلی | حجم پیشین | مسیر جدید | حجم جدید |
|---|---:|---|---:|
| `04_Visual_Assets/Generated_Concepts_2026-11-27/compass_mascot_pose_sheet_concept.png` | 1995.6 KB | `04_Visual_Assets/Generated_Concepts_2026-11-27/compass_mascot_pose_sheet_concept.webp` | 1358.4 KB |
| `04_Visual_Assets/Generated_Concepts_2026-11-27/home_screen_concept_a.png` | 2573.0 KB | `04_Visual_Assets/Generated_Concepts_2026-11-27/home_screen_concept_a.webp` | 1903.9 KB |
| `04_Visual_Assets/Generated_Concepts_2026-11-27/curriculum_home_concept_b.png` | 2063.2 KB | `04_Visual_Assets/Generated_Concepts_2026-11-27/curriculum_home_concept_b.webp` | 1639.7 KB |
| `04_Visual_Assets/MA04-Mascot-A-Compass-Guide-Concept.png` | 1165.8 KB | `04_Visual_Assets/MA04-Mascot-A-Compass-Guide-Concept.webp` | 813.3 KB |
| `04_Visual_Assets/MA04-Mascot-Concepts-A-B-C.png` | 1688.8 KB | `04_Visual_Assets/MA04-Mascot-Concepts-A-B-C.webp` | 1195.2 KB |
| `android/app/src/main/res/drawable-nodpi/mascot_idle.png` | 210.8 KB | `android/app/src/main/res/drawable-nodpi/mascot_idle.webp` | 151.2 KB |
| `android/app/src/main/res/drawable-nodpi/mascot_hint.png` | 200.6 KB | `android/app/src/main/res/drawable-nodpi/mascot_hint.webp` | 145.3 KB |
| `android/app/src/main/res/drawable-nodpi/mascot_celebrate.png` | 207.5 KB | `android/app/src/main/res/drawable-nodpi/mascot_celebrate.webp` | 151.8 KB |
| `android/app/src/main/res/drawable-nodpi/mascot_point.png` | 216.4 KB | `android/app/src/main/res/drawable-nodpi/mascot_point.webp` | 157.8 KB |
| `android/app/src/main/res/drawable-nodpi/mascot_success.png` | 199.5 KB | `android/app/src/main/res/drawable-nodpi/mascot_success.webp` | 146.4 KB |
| `android/app/src/main/res/drawable-nodpi/mascot_surprise.png` | 197.0 KB | `android/app/src/main/res/drawable-nodpi/mascot_surprise.webp` | 145.2 KB |
| `android/app/src/main/res/drawable-nodpi/world_counting_garden.png` | 61.0 KB | `android/app/src/main/res/drawable-nodpi/world_counting_garden.webp` | 42.5 KB |
| `android/app/src/main/res/drawable-nodpi/world_number_camp.png` | 62.9 KB | `android/app/src/main/res/drawable-nodpi/world_number_camp.webp` | 43.7 KB |
| `android/app/src/main/res/drawable-nodpi/world_symbol_city.png` | 55.2 KB | `android/app/src/main/res/drawable-nodpi/world_symbol_city.webp` | 38.9 KB |
| `android/app/src/main/res/drawable-nodpi/world_tens_island.png` | 74.9 KB | `android/app/src/main/res/drawable-nodpi/world_tens_island.webp` | 52.2 KB |
| `android/app/src/main/res/drawable-nodpi/world_problem_land.png` | 63.0 KB | `android/app/src/main/res/drawable-nodpi/world_problem_land.webp` | 42.5 KB |

## سازگاری

- نام منابع اندروید (resource identifiers) همان نام پیشین است؛ پس `R.drawable.mascot_idle` و سایر ارجاع‌ها بدون تغییر کار می‌کنند.
- WebP lossless با کانال RGBA در منابع drawable استفاده شده و حداقل SDK پروژه از نسخه‌های پشتیبانی‌کننده WebP بالاتر است.
- تست تصاویر ابعاد، فرمت، Alpha، اتصال به Compose و باقی‌نماندن PNGهای قدیمی را بررسی می‌کند.

## محدودیت اعتبارسنجی

این بسته محیط Android SDK/Gradle ندارد؛ بنابراین تبدیل فایل‌ها و تست‌های ایستا قابل بررسی هستند، اما APK/Gradle Build و نمایش واقعی روی دستگاه در این مرحله ادعا نمی‌شود.
