# گزارش PR-001 / Foundation + Toolchain — Math Adventure v0.15

## محدوده

این PR محلی، taskهای `FOUND-001`, `FOUND-002`, `FOUND-003` را پیاده می‌کند و یک برش اولیه از `ANDROID-001`, `LEARN-001`, `LEARN-002`, `LEARN-003` را برای قابل‌اجرا شدن پوسته Pilot اضافه می‌کند.

## خروجی‌ها

- Monorepo baseline، قواعد مشارکت، PR template، CODEOWNERS placeholder و ignore rules.
- Gradle project `android/` با یک ماژول `:app`.
- Compose shell فارسی RTL و theme اولیه.
- خواندن fixture از `assets/pilot_pack_01.sample.json`.
- allowlist renderer فقط برای `count_objects` و `continue_pattern`.
- pure Kotlin answer evaluator و hint sequence.
- workflowهای GitHub Actions برای قراردادها و build/test Android.
- Gradle launcher سفارشی که SHA-256 توزیع pinned را پیش از اجرا بررسی می‌کند.

## معیارهای پذیرش محلی

- [x] ساختار مخزن و README ایجاد شد.
- [x] نسخه‌های اصلی toolchain pin شدند.
- [x] contract validation سبز است.
- [x] pure domain checks سبز است.
- [x] fixture و snapshot مستنداتی همسان‌اند.
- [x] فایل PDF مرجع کتاب در repository کپی نشده است.
- [ ] اجرای Android Gradle build در میزبان دارای SDK 37 و JDK 17.
- [ ] اجرای GitHub Actions در مخزن واقعی.
- [ ] افزودن مالکین واقعی به CODEOWNERS.

## نکات شفافیت

- این خروجی هنوز در GitHub commit/PR نشده؛ در محیط فعلی مخزن remote معرفی نشده است.
- Android build در محیط فعلی اجرا نشد؛ نبود SDK/Gradle و دسترسی شبکه مانع بود.
- Backend/CMS فقط workspace رزرو‌شده‌اند.
- هیچ تضمینی دربارهٔ تولید APK تا اجرای build در Android Studio/CI داده نمی‌شود.
