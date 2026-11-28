# محیط توسعه محلی

این Compose PostgreSQL محلی و سرویس Backend توسعه را فراهم می‌کند؛ production یا staging نیست.

1. فایل `.env.example` ریشه را به `.env` در ریشه مخزن کپی کنید؛ `POSTGRES_PASSWORD` و `ACCESS_TOKEN_SECRET` را با مقادیر یکتا جایگزین کنید.
2. اجرا: `docker compose --env-file .env -f ops/docker-compose.dev.yml up --build -d`
3. سلامت: `docker compose --env-file .env -f ops/docker-compose.dev.yml ps`
4. توقف: `docker compose --env-file .env -f ops/docker-compose.dev.yml down`
5. حذف داده محلی فقط با تصمیم آگاهانه: `down -v` (تمام داده DB محلی پاک می‌شود).

tag تصویر PostgreSQL روی `16.16-alpine` pin شده اما digest آن هنوز pin نشده است؛ پیش از محیط shared باید digest پس از اسکن امنیتی ثبت شود. از این Compose برای Production استفاده نکنید. CMS، MinIO/S3 و OTP در این Compose راه‌اندازی نمی‌شوند.


## اجرای API محلی در v0.18
1. فقط از `.env.example` ریشه به‌عنوان الگوی یگانه استفاده کنید و `ACCESS_TOKEN_SECRET` تصادفی با حداقل ۳۲ بایت قرار دهید.
2. از ریشه مخزن اجرا کنید: `docker compose -f ops/docker-compose.dev.yml up --build`.
3. سلامت API: `http://localhost:3000/v1/healthz` و آمادگی دیتابیس: `/v1/readyz`.
4. endpoint همگام‌سازی نیازمند JWT معتبر است؛ این PR توکن‌ساز یا OTP ندارد.
