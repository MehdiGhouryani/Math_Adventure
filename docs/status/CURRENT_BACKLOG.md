# بک‌لاگ جاری — Release Candidate و کیفیت محصول

آخرین ممیزی: 2026-11-30  
Baseline Room snapshot: `2666648da61f070e8ac22eaa908040187e99e67f`

این فایل اولویت‌های باز را نگه می‌دارد؛ جزئیات taskهای تاریخی در [IMPLEMENTATION_BACKLOG.csv](../architecture/implementation/backlog/IMPLEMENTATION_BACKLOG.csv) باقی است.

## P0 — گیت نهایی Release Candidate و پایداری

1. **گیت نهایی RC:** Step 1 روی Run #93 (Commit `783c110`) با Contracts و Android/Room Emulator PASS و 38/38 تست تأیید شد. Step 2 code commit `a3a0590` در Run #95 دارای Contracts، JUnit، Lint، AndroidTest compile، Debug/Release APK، checksum و KSP Room schema registration همگی PASS است؛ فقط Room/Compose/Accessibility Emulator instrumentation در حال اجراست. Tag انتشار تا PASS شدن Emulator و تکمیل signing/policy review ثبت نمی‌شود.
2. تکمیل extraction از `PilotSessionViewModel` (~۷۷۹ خط باقی‌مانده) به UseCase/Coordinator با حفظ API عمومی و رفتار فعلی.
3. تفکیک بیشتر `PilotProgressRepository` (~۶۹۶ خط باقی‌مانده) به عملیات Session، Review، Statistics و orchestration؛ `database.withTransaction` باید حفظ شود.
4. انجام ممیزی کامل Compose Stability، LazyColumn/LazyRow keys، derived state و recomposition؛ تغییر فقط همراه تست/اندازه‌گیری.
5. تصمیم فنی دربارهٔ نبود Snapshotهای تاریخی v1-v4 در Git؛ هیچ JSON ساختگی ایجاد نشود. Snapshot واقعی v5 ثبت شده و migration tests موجود حفظ شوند.

## P0 — داده و پایداری نشست

6. ممیزی نشست‌های index-based قدیمی v0.36 و طراحی migration به شناسهٔ پایدار Activity؛ هرگونه انتقال باید بدون حذف Attempt/Completion/Evidence تاریخی باشد.
7. افزودن تست migration برای هر مسیر واقعی که از تحلیل داده/fixture قدیمی به دست می‌آید؛ بدون ساخت fixture فرضی.
8. اجرای force-stop/process-death روی دستگاه واقعی و آزمون بازیابی session/draft/feedback.

## P0 — UX کودک، فارسی و Accessibility (زیرساخت گام ۱ و ارتقای شمارش گام ۲ پیاده‌سازی شد؛ QA اجرایی/میدانی باز است)

9. برچسب‌های فارسی و state semantics برای تخته‌های تعاملی و کنترل‌های سفارشی اعمال شد؛ JUnit اضافه است. اجرای تست و ممیزی TalkBack/RTL focus روی دستگاه واقعی باقی است.
10. کنترل‌های انعطاف‌پذیر و scroll برای Font Scale بزرگ افزوده شد؛ تست Instrumentation در RTL، عرض ۳۶۰dp و Font Scale=۱٫۵ اضافه شده است. اجرای Emulator و بررسی overlap روی دستگاه واقعی باقی است.
11. دکمه‌های کودک حداقل ۴۸dp و CTAهای اصلی ۵۶dp شدند؛ semantics سفارشی تقویت شد. سیستم Motion/Reduce Motion، Mascot/Token/Progress مشترک و ارتقای تولیدی شمارش a1-a5 اضافه شدند؛ JUnit و Lint روی Commit `a3a0590` PASS، ولی Emulator و بررسی میدانی contrast، TalkBack focus و Reduce Motion هنوز باز است.
12. TTS فارسی، lifecycle، توقف/ادامه و موتور TTS غایب روی دستگاه واقعی آزموده شود.

## P0 — محتوا و ارزیابی آموزشی World 1

13. بازبینی آموزگار برای ۴۱ Activity، ۴۹ Stage و هشت تصویر مرحله‌ای؛ وضعیت Draft تا تأیید رسمی حفظ شود.
14. تطبیق Source Trace با کتاب/راهنمای معلم و تأیید متن‌های کودک‌محور مطابق `STUDENT_TEXT_REDUCTION_GUIDE.md`.
15. بررسی هدایت‌شده با کودک/آموزگار برای cueها، affordanceهای لمسی، retry و hintها.
16. چرخهٔ `MA-G1-CNT-006 ↔ MA-G1-NUM-008` فقط با تصمیم مستند متخصص آموزش اصلاح شود.

## P1 — ادامهٔ محصول پس از عبور گیت فاز ۴ و Sprint بصری گام‌های ۱ و ۲

- **گام ۱:** روی main پیاده‌سازی و Run #93 کامل PASS شد؛ شامل Navigation validation، اصلاح metadata انتقال برگ، Motion/Reduce Motion و کامپوننت‌های مشترک.
- **گام ۲:** ارتقای تولیدی a1-a5 انجام شد؛ سینی شمارش و شماره فارسی برای Tap-to-Count، بوم باغچه و برگ‌های قابل بررسی، خوشه Subitizing، Five Frame چوبی با Reduce Motion و واکنش زنده Mascot. چهار تست Compose اضافه شده‌اند؛ Contracts، JUnit، Lint، AndroidTest compile و APK build PASS، ولی Room/Compose/Accessibility Emulator Run #95 هنوز Pending است.

17. Gap analysis سیستماتیک تمام ۴۱ Activity و ۴۹ Stage در مقابل schema، Pilot Pack، curriculum map، skill graph و Renderer Registry.
18. تکمیل/تست چرخهٔ AdaptiveLearningEngine، FeedbackEngine، Review Mode و داشبورد والدین با دادهٔ واقعی و قابل‌فهم.
19. یکپارچه‌سازی جریان هفت‌مرحله‌ای همهٔ درس‌ها و تطبیق دارایی‌های mascot/stage scene.
20. افزودن تست JUnit و Instrumentation برای هر تغییر فیچر و اجرای همهٔ validatorهای JSON/Contracts.

## P2 — کیفیت و تصمیم‌های محصول

21. گسترش محتوا به World بعدی فقط پس از تأیید آموزگار و پایدار شدن QA بومی.
22. **انجام شد در Phase 5:** R8، Resource Shrinking، Lint، Debug/Release APK و checksum در CI؛ Emulator هم ۳۶/۳۶ PASS شد. باقی‌مانده: ثبت Tag پس از CI آخرین SHA و بازبینی signing، privacy/policy و Release checklist پیش از انتشار عمومی.
