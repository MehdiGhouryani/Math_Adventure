# گزارش PR-012 — Android Build Environment Doctor

## هدف
رفع هشدار کاذب JDK و ایجاد preflight قابل‌آزمون برای Build محلی/CI.

## تغییرات
- اصلاح تشخیص نسخهٔ Java از شرط دقیق 17 به حداقل 17.
- بررسی وجود JDK compiler (`javac`)، Platform 37 و Build Tools 37.0.0.
- افزودن حالت پیش‌بررسی Emulator و SDK System Image مورد استفادهٔ CI.
- افزودن پنج تست خودکار Python با SDK fixture موقت.
- اتصال doctor tests به contracts workflow و preflight سخت‌گیرانه به Android workflows.
- تصحیح Toolchain baseline و گزارش QA.

## آزمون‌ها
تست‌های doctor پنج سناریو را PASS کردند. Domain، Contract، Static Foundation و SQLite migration همگی PASS شدند.

## ریسک/محدودیت
این تغییر امکان اجرای Build را در محیط فعلی فراهم نکرد: Android SDK غایب است و host دانلود Gradle به DNS دسترسی ندارد. موفقیت CI بعد از push هنوز مشاهده نشده است. APK تولید نشده.

## تصمیم معماری
JDK CI روی 17 باقی می‌ماند. حداقل JDK 17 برای local پذیرفته می‌شود؛ نسخهٔ 21 سازگار است. Target bytecode روی Java 17 باقی است.
