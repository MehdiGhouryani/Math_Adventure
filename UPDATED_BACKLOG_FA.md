# Backlog ادامه توسعه — پس از v0.36.0

## P0 — Android Build/Runtime
1. دریافت Gradle Wrapper JAR رسمی 9.8.2 و تطبیق checksum؛ سپس نصب SDK Platform 37 / Build Tools 37.0.0 و پیکربندی `ANDROID_HOME`.
2. اجرای Unit Tests، Lint، `assembleDebug` و `connectedAndroidTest`؛ APK واقعی بساز و بررسی کن.
3. Compose UI tests برای هفت تصویر درس، Story Card، Voice controls، Stage markers، پاسخ‌های کوتاه و feedback جمع‌شونده اضافه/اجرا شوند.
4. نصب APK روی Emulator/Device و اجرای مسیر کامل درس و Resume/Process recreation.

## P0 — تأیید کودک/آموزگار
5. بازبینی آموزگار برای ۴۹ Stage، ۴۱ Activity و ۸ تصویر؛ تا زمان تأیید Draft بمانند.
6. مشاهده هدایت‌شده با چند دانش‌آموز پایه اول و آموزگار: درک بدون خواندن متن، فهم هدف لمس، تمایز تصویر صحنه از پاسخ و مناسب بودن cue صوتی.
7. بررسی TalkBack، RTL focus، Font Scale 1.0/1.3/1.6، landscape و Reduce Motion.
8. ارزیابی اینکه تصویر هیچ پاسخ یا سرنخ ناخواسته‌ای لو نمی‌دهد و برداشت ریاضی را منحرف نمی‌کند.

## P1 — تعامل بصری
9. بازخوردهای تصویری لحظه‌ای به خود تعامل وصل شوند: رنگ/ترتیب لمس، حرکت شیء، جفت‌شدن، تکمیل قاب پنج‌خانه، تکمیل الگو.
10. زبان بصری در Data Grid، Shape، Pattern، Compare، Combine و Remove بدون افزایش شلوغی گسترش یابد.
11. TTS برای cue کوتاه و بازخورد با توقف/ادامهٔ صحیح lifecycle آزمایش شود؛ حالت بدون موتور فارسی نیز راهنمای کوتاه داشته باشد.

## P2 — کیفیت و انتشار
12. تصمیم متخصص درباره چرخه `MA-G1-CNT-006 ↔ MA-G1-NUM-008`.
13. تطبیق Source Trace با نسخه معتبر کتاب و راهنمای معلم.
14. CI روی Remote مجاز و APK Artifact واقعی؛ Workflow YAML به تنهایی Build نیست.
