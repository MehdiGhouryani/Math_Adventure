# Design System — Math Adventure v0.28.0

## جهت هنری
Cute Minimal Adventure: شخصیت و تصویرسازی کودکانه و گرم؛ چیدمان خلوت، متن کوتاه، یک اقدام اصلی در هر صفحه و عدم رقابت تزئینات با مفهوم ریاضی.

## توکن‌های پیاده‌سازی‌شده
منبع اصلی توکن‌ها `android/app/src/main/java/com/mathadventure/app/ui/theme/MathAdventureTheme.kt` است.

| گروه | مقدار/نقش |
|---|---|
| Background | کرم روشن `#FFF8EE` |
| Surface | سفید گرم `#FFFEFB` |
| Primary | فیروزه‌ای `#168F8B` |
| Primary dark | سبزآبی تیره `#145B57` |
| Text | سبز-خاکستری تیره `#263B3A` |
| Accent | نارنجی `#F4A747` |
| Soft green | `#E6F4E8` |
| Soft blue | `#EAF4FC` |
| Soft orange | `#FFF0D8` |
| Soft lavender | `#F1EDFC` |
| Border | `#E9E2D6` |

## تایپوگرافی
- `FontFamily.SansSerif` با fallback فارسی سیستم Android؛ فونت سفارشی در این نسخه به APK اضافه نشده است.
- عنوان صفحه: ۲۵sp / line-height ۳۳sp.
- عنوان کارت: ۱۸–۲۱sp.
- متن اصلی: ۱۵–۱۷sp با line-height مناسب فارسی.
- متن راهنما/برچسب: ۱۲–۱۳sp؛ اطلاعات مهم صرفاً با label کوچک منتقل نشود.

## شکل و فاصله
- گوشه‌ها: ۱۰، ۱۴، ۱۸، ۲۴ و ۳۰dp.
- کارت‌ها با border ظریف و elevation بسیار محدود؛ از سایه و قاب‌های تکراری سنگین پرهیز شود.
- CTA اصلی حداقل ۵۴–۵۸dp ارتفاع؛ کنترل‌های کودک حداقل ۴۸dp.
- در Home، شخصیت و جهان جاری از طریق WebP بدون افت کیفیت نمایش داده می‌شوند؛ متن و کنترل‌ها همچنان Compose هستند.

## رنگ وضعیت
- رنگ تنها حامل وضعیت نیست؛ برچسب نوشتاری «نمونه پیش‌نویس دارد» یا «در صف تولید محتوا» هم وجود دارد.
- وضعیت Draft به رنگ موفقیت یا تکمیل نسبت داده نمی‌شود.
- پاسخ نادرست از قرمز تهاجمی/چهره سرزنشگر استفاده نمی‌کند.

## دارایی‌ها
`04_Visual_Assets/Generated_Runtime_Assets_2026-11-27/README_FA.md` مرجع نام و ژست ماسکات و تصاویر پنج جهان است.

## موارد باز QA
Contrast measured, TalkBack order, font scale 200%, 320–411dp, landscape, larger displays, and reduced-motion behavior require Android runtime/device verification. No Android device claims are made in v0.28.0.
