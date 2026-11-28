# گزارش وضعیت پیاده‌سازی v0.16

## آنچه واقعاً در سورس وجود دارد
- Android app module با Kotlin و Compose.
- Navigation: home، pilot و complete.
- ViewModel با StateFlow و coroutine dispatching.
- PilotContentRepository که metadata انتشار و فهرست فعالیت‌ها را از asset می‌خواند.
- Room entities/DAO/Database برای session، completed activity و attempt.
- Progress repository با transaction برای start/resume، record attempt، set hint و advance.
- Foreign key و cascade delete از child rows به session.
- کنترل عدم ثبت فعالیت stale و جداسازی نشست‌ها بر اساس contentReleaseId.

## سیاست داده
- فقط correct/incorrect attemptها ثبت می‌شوند؛ incomplete/invalid پاسخ‌های قابل ذخیره نیستند.
- تکمیل فعالیت با کلید مرکب sessionId + activityId یکتا است.
- پاسخ خام، skill IDs، نتیجه و تعداد hint هنگام پاسخ ذخیره می‌شود.
- شمارنده correctCount فقط یک بار برای هر فعالیت تکمیل‌شده افزایش می‌یابد.
- داده محلی است و فعلاً به حساب شخصی یا backend متصل نیست.

## آزمون
- دامنه مستقل: PASS؛ قراردادها: PASS؛ static checks: PASS.
- Room instrumentation: source written / not executed.
- Gradle Android build: not executed due unavailable Android SDK and network failure fetching Gradle 9.8.2.
