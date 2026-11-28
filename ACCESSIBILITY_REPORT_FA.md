# Accessibility Report — v0.31.0

## بررسی سورس/Static

- برچسب‌های فارسی و `contentDescription` / `stateDescription` برای عناصر اصلی Rendererها در سورس وجود دارند.
- مسیر Tap به‌جای Drag برای Data Sorting، Pairing، Combine/Remove و انتخاب ویژگی شکل وجود دارد.
- برای عناصر دسته‌بندی جدید، نام شیء و نام دسته مقصد در Semantics ثبت می‌شوند.
- دکمه‌های Undo/Reset دارای height حداقل 48dp هستند؛ دسته‌های مقصد حداقل 64dp و کارت اشیاء حداقل 56dp هستند.
- `validate_android_foundation.py` و Activity Accessibility Text unit checks: PASS.

## آزمون واقعی انجام‌نشده

TalkBack اجرا نشد؛ ترتیب Focus در دستگاه RTL بررسی نشد؛ Font Scaleهای 1.0، 1.3 و 1.6 در دستگاه واقعی آزمون نشدند؛ Reduce Motion و صدا با سرویس واقعی Android بررسی نشدند. بنابراین Accessible/ TalkBack verified اعلام نمی‌شود.
