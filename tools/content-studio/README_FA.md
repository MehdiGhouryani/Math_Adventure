# استودیو محلی صوت Math Adventure

ابزار مستقل تألیف صوت، بدون Backend و بدون ارسال فایل به اینترنت.

## اجرا در Windows

در PowerShell از ریشهٔ مخزن:

\`\`\`powershell
py -m http.server 4173 -d tools/content-studio
\`\`\`

مرورگر را به \`http://localhost:4173\` ببر.

## استفاده

1. فایل \`android/app/src/main/assets/pilot_pack_01.sample.json\` را بارگذاری کن.
2. Stage narration یا Activity instruction را انتخاب کن.
3. فایل MP3/OGG/WAV را بارگذاری و پیش‌نمایش کن.
4. گوینده و وضعیت بازبینی را تعیین کن.
5. ZIP شامل \`content-pack.json\`، \`audio-manifest.json\`، فایل‌ها و \`bundle-report.json\` بگیر.

## ذخیره‌سازی

فایل‌ها در IndexedDB همان مرورگر نگهداری می‌شوند. هیچ حساب، سرور، API یا همگام‌سازی ابری وجود ندارد. ZIP خروجی را به‌عنوان نسخهٔ پشتیبان نگهدار.

## محدودیت فعلی

این نسخه بستهٔ تألیف Draft می‌سازد. Importer امن به Android assets و پخش صوت اختصاصی در Android Runtime هنوز پیاده‌سازی نشده‌اند. تا پایان آن دو مرحله، ZIP را مستقیماً Release نکن.

## اعتبارسنجی بستهٔ خروجی قبل از تحویل

از ریشهٔ مخزن، بستهٔ ZIP را ابتدا فقط اعتبارسنجی کن:

```powershell
py scripts/validate_audio_bundle.py .\path\to\audio-draft.zip
```

برای ساخت یک نسخهٔ staging جهت بازبینی (بدون تغییر Android Runtime):

```powershell
py scripts/validate_audio_bundle.py .\path\to\audio-draft.zip --stage
```

خروجی در `android/app/src/main/assets` کپی نمی‌شود؛ در `build/audio-import-staging/<contentReleaseId>/` قرار می‌گیرد. تغییر Runtime و انتشار نیازمند مرحلهٔ Import/Review مستقل است.
