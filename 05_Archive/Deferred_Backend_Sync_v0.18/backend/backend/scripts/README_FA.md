# اسکریپت‌های Backend

- `npm run db:migrate`: اجرای مهاجرت‌های نسخه‌دار روی دیتابیس خالی.
- `npm run db:adopt-existing`: ثبت baseline برای دیتابیسی که قبلاً دقیقاً با `schema_v001.sql` ساخته شده است؛ فقط پس از بررسی جدول‌ها اجرا شود.
- `npm test`: آزمون‌های مستقل سیاست Event و Idempotency.
- `npm run test:integration`: آزمون HTTP واقعی با PostgreSQL؛ نیازمند `DATABASE_URL_TEST` و اجرای Migrationها.

مهاجرت‌ها با Advisory Lock سریالی می‌شوند و SHA-256 هر فایل پس از اعمال ثبت و تغییر پسینی فایل اعمال‌شده رد می‌شود.
