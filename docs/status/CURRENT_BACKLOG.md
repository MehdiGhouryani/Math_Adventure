# بک‌لاگ جاری — پس از ممیزی فاز ۳ / پیش از فاز ۴

آخرین ممیزی: 2026-11-29  
Baseline Room snapshot: `2666648da61f070e8ac22eaa908040187e99e67f`

این فایل اولویت‌های باز را نگه می‌دارد؛ جزئیات taskهای تاریخی در [IMPLEMENTATION_BACKLOG.csv](../architecture/implementation/backlog/IMPLEMENTATION_BACKLOG.csv) باقی است.

## P0 — قفل نهایی CI و تکمیل refactor فاز ۳

1. پس از push گزارش وضعیت، اجرای مجدد `Contracts and repository checks` و تمام Jobهای `Android pilot build` روی همان HEAD نهایی و ثبت لینک runها.
2. تکمیل extraction از `PilotSessionViewModel` (~۷۷۹ خط باقی‌مانده) به UseCase/Coordinator با حفظ API عمومی و رفتار فعلی.
3. تفکیک بیشتر `PilotProgressRepository` (~۶۹۶ خط باقی‌مانده) به عملیات Session، Review، Statistics و orchestration؛ `database.withTransaction` باید حفظ شود.
4. انجام ممیزی کامل Compose Stability، LazyColumn/LazyRow keys، derived state و recomposition؛ تغییر فقط همراه تست/اندازه‌گیری.
5. تصمیم فنی دربارهٔ نبود Snapshotهای تاریخی v1-v4 در Git؛ هیچ JSON ساختگی ایجاد نشود. Snapshot واقعی v5 ثبت شده و migration tests موجود حفظ شوند.

## P0 — داده و پایداری نشست

6. ممیزی نشست‌های index-based قدیمی v0.36 و طراحی migration به شناسهٔ پایدار Activity؛ هرگونه انتقال باید بدون حذف Attempt/Completion/Evidence تاریخی باشد.
7. افزودن تست migration برای هر مسیر واقعی که از تحلیل داده/fixture قدیمی به دست می‌آید؛ بدون ساخت fixture فرضی.
8. اجرای force-stop/process-death روی دستگاه واقعی و آزمون بازیابی session/draft/feedback.

## P0 — UX کودک، فارسی و Accessibility

9. TalkBack و ترتیب focus در RTL برای همهٔ ۱۰ Renderer و صفحات اصلی.
10. Font Scale بزرگ، متن‌های طولانی فارسی، ابعاد 360dp و عرض‌های کوچک؛ رفع clipping/overlap.
11. اندازهٔ اهداف لمسی 48dp حداقل و 56dp برای CTA اصلی؛ contrast، Reduce Motion و semantics بررسی شود.
12. TTS فارسی، lifecycle، توقف/ادامه و موتور TTS غایب روی دستگاه واقعی آزموده شود.

## P0 — محتوا و ارزیابی آموزشی World 1

13. بازبینی آموزگار برای ۴۱ Activity، ۴۹ Stage و هشت تصویر مرحله‌ای؛ وضعیت Draft تا تأیید رسمی حفظ شود.
14. تطبیق Source Trace با کتاب/راهنمای معلم و تأیید متن‌های کودک‌محور مطابق `STUDENT_TEXT_REDUCTION_GUIDE.md`.
15. بررسی هدایت‌شده با کودک/آموزگار برای cueها، affordanceهای لمسی، retry و hintها.
16. چرخهٔ `MA-G1-CNT-006 ↔ MA-G1-NUM-008` فقط با تصمیم مستند متخصص آموزش اصلاح شود.

## P1 — فاز ۴ پس از عبور گیت

17. Gap analysis سیستماتیک تمام ۴۱ Activity و ۴۹ Stage در مقابل schema، Pilot Pack، curriculum map، skill graph و Renderer Registry.
18. تکمیل/تست چرخهٔ AdaptiveLearningEngine، FeedbackEngine، Review Mode و داشبورد والدین با دادهٔ واقعی و قابل‌فهم.
19. یکپارچه‌سازی جریان هفت‌مرحله‌ای همهٔ درس‌ها و تطبیق دارایی‌های mascot/stage scene.
20. افزودن تست JUnit و Instrumentation برای هر تغییر فیچر و اجرای همهٔ validatorهای JSON/Contracts.

## P2 — کیفیت و تصمیم‌های محصول

21. گسترش محتوا به World بعدی فقط پس از تأیید آموزگار و پایدار شدن QA بومی.
22. سخت‌سازی انتشار MVP، policy/privacy review، versioning و release checklist در فاز ۵.
