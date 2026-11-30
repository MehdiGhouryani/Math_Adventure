# بک‌لاگ جاری — Release Candidate و کیفیت محصول

آخرین ممیزی: 2026-11-30  
Baseline Room snapshot: `2666648da61f070e8ac22eaa908040187e99e67f`

این فایل اولویت‌های باز را نگه می‌دارد؛ جزئیات taskهای تاریخی در [IMPLEMENTATION_BACKLOG.csv](../architecture/implementation/backlog/IMPLEMENTATION_BACKLOG.csv) باقی است.

## P0 — گیت نهایی Release Candidate و پایداری

1. **مسدودکنندهٔ Tag:** Build پایه روی `7974680dd4d05abe9e5d9ccccca342dc30dcfad1` موفق است، اما Emulator هنوز تأیید نشده. Commit سخت‌سازی `5696a607ba0ba5b681a7eab6072a04cb15e02457` و اجرای جدید Contracts/Android (Runs `46353204116` و `46353204065`) در حال اعتبارسنجی‌اند؛ پس از آخرین commit مستندات نیز فقط نتیجهٔ سبز تمام jobها روی آخرین `main` قابل‌قبول است.
2. تکمیل extraction از `PilotSessionViewModel` (~۷۷۹ خط باقی‌مانده) به UseCase/Coordinator با حفظ API عمومی و رفتار فعلی.
3. تفکیک بیشتر `PilotProgressRepository` (~۶۹۶ خط باقی‌مانده) به عملیات Session، Review، Statistics و orchestration؛ `database.withTransaction` باید حفظ شود.
4. انجام ممیزی کامل Compose Stability، LazyColumn/LazyRow keys، derived state و recomposition؛ تغییر فقط همراه تست/اندازه‌گیری.
5. تصمیم فنی دربارهٔ نبود Snapshotهای تاریخی v1-v4 در Git؛ هیچ JSON ساختگی ایجاد نشود. Snapshot واقعی v5 ثبت شده و migration tests موجود حفظ شوند.

## P0 — داده و پایداری نشست

6. ممیزی نشست‌های index-based قدیمی v0.36 و طراحی migration به شناسهٔ پایدار Activity؛ هرگونه انتقال باید بدون حذف Attempt/Completion/Evidence تاریخی باشد.
7. افزودن تست migration برای هر مسیر واقعی که از تحلیل داده/fixture قدیمی به دست می‌آید؛ بدون ساخت fixture فرضی.
8. اجرای force-stop/process-death روی دستگاه واقعی و آزمون بازیابی session/draft/feedback.

## P0 — UX کودک، فارسی و Accessibility (پیاده‌سازی انجام شد؛ تأیید اجرا/میدانی باز است)

9. برچسب‌های فارسی و state semantics برای تخته‌های تعاملی و کنترل‌های سفارشی اعمال شد؛ JUnit اضافه است. اجرای تست و ممیزی TalkBack/RTL focus روی دستگاه واقعی باقی است.
10. کنترل‌های انعطاف‌پذیر و scroll برای Font Scale بزرگ افزوده شد؛ تست Instrumentation در RTL، عرض ۳۶۰dp و Font Scale=۱٫۵ اضافه شده است. اجرای Emulator و بررسی overlap روی دستگاه واقعی باقی است.
11. دکمه‌های کودک حداقل ۴۸dp و CTAهای اصلی ۵۶dp شدند؛ semantics سفارشی تقویت شد. contrast و Reduce Motion هنوز نیازمند آزمون میدانی‌اند.
12. TTS فارسی، lifecycle، توقف/ادامه و موتور TTS غایب روی دستگاه واقعی آزموده شود.

## P0 — محتوا و ارزیابی آموزشی World 1

13. بازبینی آموزگار برای ۴۱ Activity، ۴۹ Stage و هشت تصویر مرحله‌ای؛ وضعیت Draft تا تأیید رسمی حفظ شود.
14. تطبیق Source Trace با کتاب/راهنمای معلم و تأیید متن‌های کودک‌محور مطابق `STUDENT_TEXT_REDUCTION_GUIDE.md`.
15. بررسی هدایت‌شده با کودک/آموزگار برای cueها، affordanceهای لمسی، retry و hintها.
16. چرخهٔ `MA-G1-CNT-006 ↔ MA-G1-NUM-008` فقط با تصمیم مستند متخصص آموزش اصلاح شود.

## P1 — ادامهٔ محصول پس از عبور گیت فاز ۴

17. Gap analysis سیستماتیک تمام ۴۱ Activity و ۴۹ Stage در مقابل schema، Pilot Pack، curriculum map، skill graph و Renderer Registry.
18. تکمیل/تست چرخهٔ AdaptiveLearningEngine، FeedbackEngine، Review Mode و داشبورد والدین با دادهٔ واقعی و قابل‌فهم.
19. یکپارچه‌سازی جریان هفت‌مرحله‌ای همهٔ درس‌ها و تطبیق دارایی‌های mascot/stage scene.
20. افزودن تست JUnit و Instrumentation برای هر تغییر فیچر و اجرای همهٔ validatorهای JSON/Contracts.

## P2 — کیفیت و تصمیم‌های محصول

21. گسترش محتوا به World بعدی فقط پس از تأیید آموزگار و پایدار شدن QA بومی.
22. **انجام شد در Phase 5:** R8، Resource Shrinking، Lint، ساخت APKهای Debug/Release و checksum در CI. باقی‌مانده: تأیید Emulator و سپس بازبینی جداگانهٔ signing، privacy/policy و Release checklist پیش از انتشار عمومی.
