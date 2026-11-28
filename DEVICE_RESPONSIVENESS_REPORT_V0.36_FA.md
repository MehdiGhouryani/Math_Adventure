# گزارش Responsive Preview — v0.36.0

## شواهد Prototype

`06_Prototype/test_visual_first_student_v036.py` در Chromium عرض‌های ۳۲۰، ۳۴۰، ۳۶۰، ۳۷۵، ۳۹۰ و ۴۱۱ پیکسل را بررسی می‌کند:
- بارگذاری صحنه تصویری و قاب‌های تعاملی
- صفحه ورود کم‌متن و دکمه ثابت
- شمارش با ترتیب دلخواه، Undo و Reset
- بازنمایی دیداری قاب پنج‌خانه و gating انتخاب پاسخ
- نبود overflow افقی در عرض‌های آزمون‌شده

خروجی: PASS در Browser Prototype.

## محدودیت

این ابعاد مربوط به CSS Prototype است؛ dp/Insets/IME در Compose Android را تأیید نمی‌کند. اندازه صفحه 600dp+، landscape، تقسیم صفحه، Font Scale بزرگ و کیبورد Android هنوز باید روی دستگاه/Emulator بررسی شوند.
