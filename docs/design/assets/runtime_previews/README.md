# دارایی‌های Runtime — v0.28.0 (بسته بهینه‌شده)

## منبع یگانه دارایی‌های قابل اجرا

تمام تصاویر Runtime فقط در `android/app/src/main/res/drawable-nodpi/` نگهداری می‌شوند؛ پوشه فعلی صرفاً پیش‌نمایش‌ها و این راهنما را دارد تا فایل‌های یکسان دو بار داخل پروژه ذخیره نشوند.

## ماسکات و جهان‌ها

شش ژست ماسکات و پنج تصویر جهان در Android resources با فرمت **WebP lossless** ذخیره شده‌اند. تبدیل lossless، پیکسل‌ها، اندازه ۵۱۲×۵۱۲، حالت RGBA و Alpha شفاف را بدون افت کیفیت حفظ می‌کند. نام resourceها عوض نشده است؛ بنابراین ارجاع‌های `R.drawable.*` در Compose ثابت مانده‌اند.

- ماسکات: `mascot_idle`, `mascot_hint`, `mascot_celebrate`, `mascot_point`, `mascot_success`, `mascot_surprise`.
- جهان‌ها: `world_counting_garden`, `world_number_camp`, `world_symbol_city`, `world_tens_island`, `world_problem_land`.

## آیکون Android

`android/app/src/main/res/drawable-nodpi/ic_launcher_foreground.png` به‌صورت PNG شفاف ۴۳۲×۴۳۲ نگه داشته شده تا سازگاری Adaptive Launcher بدون تغییر باقی بماند.

## پیش‌نمایش‌ها

- `mascot_pose_preview.jpg` — پیش‌نمایش شش ژست.
- `world_assets_preview.jpg` — پیش‌نمایش پنج جهان.
- `launcher_icon_preview.jpg` — پیش‌نمایش آیکون لانچر.

این JPGها فقط برای بازبینی‌اند و در Android اجرا نمی‌شوند.

## بازتولید و اعتبارسنجی

از ریشه پروژه اجرا کنید:

```bash
python scripts/generate_visual_assets.py
python scripts/test_visual_assets.py
```

اسکریپت منابع WebP را در `drawable-nodpi` می‌سازد و پیش‌نمایش‌ها را در همین پوشه نگه می‌دارد؛ کپی موازی تصاویر Runtime تولید نمی‌شود. به Pillow با پشتیبانی WebP نیاز است.
