# گام‌های بعد از v0.18

1. تولید و commit `backend/package-lock.json` در محیط npm registry دار؛ سپس تغییر CI و Docker به `npm ci`.
2. اجرای Nest TypeScript build و PostgreSQL 16.16 integration suite در GitHub Actions؛ رفع خطاهای واقعی قبل از merge.
3. افزودن Auth Module: OTP challenge provider adapter، verify، access token issuance، refresh rotation و revoke/session enforcement.
4. افزودن Parent/Child APIs و انتخاب child فعال در Android.
5. اتصال `LearningEventWireMapper` به HTTP Outbox gateway با ارسال batch، ACK فقط برای accepted/duplicate و تبدیل rejected به dead-letter.
6. اجرای تست قطع اینترنت، ارسال مجدد، چند کودک، حذف پروفایل و رخدادهای out-of-order.
7. پس از پایان این گیت‌ها، پیاده‌سازی skill_evidence projection و Parent progress endpoint؛ بدون محاسبه mastery قبل از تأیید سیاست آموزشی.

تا زمانی که موارد ۱ تا ۵ پاس نشده‌اند، Gateway اندروید باید خاموش بماند.
