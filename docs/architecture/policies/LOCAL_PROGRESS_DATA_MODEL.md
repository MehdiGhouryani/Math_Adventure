# مدل پیشرفت محلی — Math Adventure v0.24

## هدف
ذخیره‌سازی MVP روی همان دستگاه و بدون حساب/اینترنت انجام می‌شود. دیتابیس فعال SQLite از طریق Room v5 است.

## Entityهای مسیر اصلی

### PilotSessionEntity
- `sessionId`: شناسه نشست.
- `packId`, `contentReleaseId`, `contentSchemaVersion`: بایند نشست به انتشار محتوای تغییرناپذیر.
- `activeActivityIndex`: فعالیت جاری در همان انتشار.
- `correctCount`: تعداد فعالیت‌های تکمیل‌شده با پاسخ صحیح در نشست.
- `hintsUsedForCurrentActivity`, `lastHintTextFa`: snapshot راهنمایی جاری.
- `status`, timestamps: وضعیت و زمان‌ها.

### CompletedActivityEntity
ثبت فعالیت تکمیل‌شده برای یک نشست. کلید مرکب Session + Activity از ثبت completion تکراری جلوگیری می‌کند.

### ActivityAttemptEntity
- `attemptId`, `sessionId`, `activityId`.
- `skillIdsJson`, `responseJson`, `evaluationResult`.
- `hintsUsed`, `submittedAtEpochMillis`.

هر پاسخ کامل ارزیابی‌شده (درست یا نادرست) ثبت می‌شود. پاسخ نادرست فعالیت را کامل نمی‌کند.

### ActivityDraftEntity
- کلید مرکب: `sessionId + activityId`.
- `draftType`: `count_sequence_taps` برای شمارش؛ یا یکی از وضعیت‌های تعاملی جفت‌سازی، جدول، ترکیب/برداشتن اشیا، دسته‌بندی، ویژگی شکل و ردگیری عدد. `retry_marker` فقط برای علامت‌گذاری شروع Retry در فعالیت‌هایی است که Draft تعاملی ندارند.
- `stateJson`: آرایه شناسه اشیا به ترتیب زمانی لمس؛ ترتیب رخدادها برای بازیابی وضعیت حفظ می‌شود، اما ارزیابی شمارش به ترتیب لمس وابسته نیست.
- `lastEvaluationResult`: فقط برای نگهداری feedback پاسخ نادرست کامل‌شده؛ پس از شروع تلاش مجدد مقدار آن تهی می‌شود.
- `updatedAtEpochMillis`: زمان آخرین تغییر draft. این زمان از زمان آخرین Attempt مقایسه می‌شود تا بازخورد قدیمی پس از شروع Retry دوباره نمایش داده نشود.
- آرایهٔ خالی `[]` نیز یک Draft معتبر است: انتخاب‌ها پاک شده‌اند اما timestamp آن مرز شروع Retry را نگه می‌دارد. این ردیف به‌جای حذف، بدون تغییر Schema در Room v5 ذخیره می‌شود.

## Entityهای مرور مستقل

### ReviewAttemptEntity — `review_attempts`
- `attemptId`, `packId`, `contentReleaseId`, `activityId`.
- `skillIdsJson`, `responseJson`, `evaluationResult`.
- `hintsUsed`, `submittedAtEpochMillis`.
- به `pilot_sessions` یا `activity_attempts` کلید خارجی ندارد.

### ReviewDraftEntity — `review_drafts`
- کلید مرکب `packId + contentReleaseId + activityId`.
- `draftType`, `stateJson`, `lastEvaluationResult`.
- `hintsUsed`, `lastHintTextFa`, `updatedAtEpochMillis`.
- `updatedAtEpochMillis` با زمان آخرین Review Attempt مقایسه می‌شود؛ Draft تازه‌تر با نتیجهٔ تهی یعنی کودک Retry را شروع کرده و Feedback قبلی نباید بازیابی شود.
- درخواست Hint، نتیجهٔ نادرست را حفظ می‌کند؛ Retry یا تغییر واقعی تعامل، نتیجهٔ قبلی را تهی می‌کند. اگر پاسخ نادرست حل‌نشده وجود دارد، حتی Draft خالی نیز به‌عنوان مرز Retry حفظ می‌شود.
- برای CountSequence، توالی رخدادهای لمس حفظ می‌شود؛ پاسخ درست یعنی هر شناسهٔ مورد انتظار دقیقاً یک‌بار انتخاب شده باشد، مستقل از ترتیب لمس. برای سایر promptها، وضعیت راهنمایی و نتیجه نادرست قبلی ذخیره می‌شود.
- به نشست اصلی کلید خارجی ندارد.

## قواعد یکپارچگی مسیر اصلی
- تمام تغییرات مسیر اصلی از `PilotProgressRepository` و DAO انجام می‌شوند.
- `saveCountSequenceDraft` نشست فعال، activity جاری، یکتایی شناسه‌ها و عضویت اشیای انتخاب‌شده در prompt را کنترل می‌کند.
- Draft یک پاسخ نهایی یا Attempt نیست و وارد Skill Evidence نمی‌شود.
- پاسخ صحیح، ثبت Attempt، Completion و حذف draft را در یک Room transaction انجام می‌دهد.
- پاسخ نادرست کامل‌شده، Attempt و draft شامل انتخاب‌ها/نتیجه INCORRECT را نگه می‌دارد تا feedback پس از شروع مجدد حفظ شود.
- Resume فقط با تطابق `packId + contentReleaseId + contentSchemaVersion` انجام می‌شود.

## قواعد حالت مرور
- شروع مرور با انتخاب دستی یک فعالیت از محتوای انتشار جاری انجام می‌شود.
- مرور از renderer، evaluator، hint و Feedback Engine موجود استفاده می‌کند.
- `recordReviewAttempt` فقط در `review_attempts` می‌نویسد؛ draft مرور فقط در `review_drafts` ذخیره می‌شود.
- مرور `pilot_sessions`, `completed_activities`, `activity_attempts` یا `activity_drafts` را تغییر نمی‌دهد.
- مرور، شواهد Skill، Learning Trail یا Adaptive Support مسیر اصلی را تغییر نمی‌دهد.
- پایان مرور به فهرست مرور برمی‌گردد و به `advance()` مسیر اصلی دسترسی ندارد.
- پایان یا حذف یک نشست اصلی نباید داده مرور را حذف کند.
- داده مرور به شناسه انتشار محتوا وابسته است و بین content releaseها منتقل نمی‌شود.

## Skill Evidence
`SkillEvidenceAggregator` فقط از Attemptهای مسیر اصلی داده مشتق می‌کند. Draftها و تلاش‌های مرور وارد evidence مسیر اصلی نمی‌شوند. هیچ درصد، mastery level یا status خودکار تولید نمی‌شود.

## Room Migration
- v1→v2: مرحله تاریخی ایجاد جدول Outbox قدیمی.
- v2→v3: حذف Outbox قدیمی.
- v3→v4: ایجاد `activity_drafts` و ایندکس زمان به‌روزرسانی.
- v4→v5: ایجاد `review_attempts` و `review_drafts` و ایندکس‌های مستقل.
- Session، Completion و Attempt در مسیر مهاجرت حفظ می‌شوند.

Outbox/WorkManager/Backend در مدل فعال نیستند؛ کد تاریخی در `Git history (the deferred backend/sync implementation is intentionally outside the active tree)` نگهداری می‌شود.

## محدودیت و دامنه فعلی
Persistence اصلی فعلاً برای تعامل چندلمسی `CountSequence` پیاده شده است. Persistence مرور برای CountSequence، feedback و hint جاری پیاده شده؛ سایر rendererها فقط state راهنمایی/نتیجه نادرست را نگه می‌دارند. Room Instrumentation و آزمون Force Stop روی Emulator هنوز باید اجرا شوند.
