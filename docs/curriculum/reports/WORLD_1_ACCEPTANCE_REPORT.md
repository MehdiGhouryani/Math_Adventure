# World 1 Acceptance Report — v0.31.0

## پوشش ساختاری

- ۵ بخش: موجود در نقشه Curriculum.
- ۷ درس: موجود.
- ۲۷ Activity ID: موجود و اعتبارسنجی‌شده.
- ۱۸ Skill ID: همه با حداقل یک Activity متصل در Traceability Matrix.
- ۱۰ Renderer type: در Pilot Pack ثبت و در registry whitelist شده‌اند.
- ۴۹ Stage position: هر ۷ درس، هفت Stage با objective/experience/evidence note و Source Trace دارند.

## ارزیابی Stageها

| طبقه | تعداد | پذیرش |
|---|---:|---|
| activity-linked + Domain-tested | ۲۱ | پیاده‌سازی‌شده؛ Runtime تأیید نشده |
| Story entry acknowledgement | ۷ | راه‌اندازی درس، نه Activity سنجشی |
| Evidence summary UI | ۷ | مرور خلاصه؛ جزئیات مهارت‌ها محدود و Runtime تأیید نشده |
| بدون Activity مستقل | ۱۴ | **عدم پذیرش** |

## اصلاح Stage نادرست

`g1-combine-remove-001-a4` هدف کشف واحد تکرار دارد؛ بنابراین `learning_transfer` است و دیگر به‌عنوان `learning_evidence` ثبت نمی‌شود.

## تعاملات

- Multi-item Data Sorting: Domain state, evaluator, Compose Board, Draft v2 و Room repository type پیاده‌سازی شده‌اند؛ UI و Room tests نوشته شده اما اجرا نشده.
- Pairing/Tally/Combine/Remove/Geometry: موتورهای قبلی حفظ شده‌اند و Domain checks پاس شده‌اند؛ Compose tests execution ندارد.
- Pattern/Number Path/Counting: Domain/contract validation پاس است؛ runtime Android تأیید نشده.

## داده و پایداری

- Room v5 و Migrationها بدون تغییر باقی مانده‌اند.
- Category sort response در Attempt ذخیره می‌شود؛ Draft با نوع جداگانه ذخیره و بازیابی می‌شود.
- Content release به `world-1-0.31.0-draft-001` تغییر یافته تا Sessionهای قدیمی به محتوا با stage mapping جدید متصل نشوند.
- Mastery Policy و prerequisite cycle تغییر نکرده‌اند.

## تصمیم پذیرش

**World 1 برای انتشار Android پذیرفته نیست.** علت‌ها: ۱۴ Stage فاقد Activity مستقل، Build و APK اجرا نشده، Runtime/Accessibility/Device QA اجرا نشده و محتوای آموزشی Draft است. پروژه کامل سورس برای ادامه توسعه تحویل می‌شود.
