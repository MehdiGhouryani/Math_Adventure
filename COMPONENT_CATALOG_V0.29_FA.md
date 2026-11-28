# کاتالوگ کامپوننت‌ها — v0.29.0

## Shared Lesson Experience

- `LessonStageScaffold`
- `LessonHeader`
- `LessonProgress`
- `MascotGuide`
- `AudioInstruction`
- `ReplayAudioButton`
- `HintPanel`
- `FeedbackPanel`
- `AccessibleChoice`
- `PrimaryAction`
- `RetryAction`
- `PauseResumeControls`
- `StageResult`
- `SkillEvidenceCard`
- `EvidenceCapture`
- `AudioInstructionText`

## Rendererهای دامنه‌ای

- `PairingBoard`
- `FiveFrameBoard`
- `FingerModelBoard`
- `SubitizingDotsBoard`
- `DataGridBoard`
- `TallyMarks`
- `PatternStrip`
- `RepeatUnitHighlighter`
- `PatternChoiceBoard`
- `ShapeQuestionBoard`
- `ShapeGlyph`
- `StoryChoiceBoard`
- `CategorySortingBoard`
- `ShapeGridBuilder`

## Registry قراردادهای محتوا

۱۰ شناسه Renderer در `ActivityRendererRegistry` ثبت شده‌اند:
- `count_objects` — شمارش و نمایش مقدار
- `continue_pattern` — الگو
- `compare_sets` — مقایسه مجموعه‌ها
- `number_neighbor` — همسایه عددی
- `combine_groups` — ترکیب مجموعه‌ها
- `remove_objects` — برداشتن و باقی‌مانده
- `data_grid` — جدول داده
- `shape_question` — پرسش هندسی
- `story_choice` — مسئله داستانی
- `category_sort` — دسته‌بندی

## محدودیت‌های شناخته‌شده
- `PairingBoard` در این نسخه بازنمایی جفت‌های تصویری است؛ هنوز تعامل مستقل اتصال هر جفت با لمس/Drag پیاده‌سازی نشده است.
- `DataGridBoard` و `TallyMarks` عمدتاً خواندن/تفسیر نمایش موجود را پشتیبانی می‌کنند؛ ساخت آزاد جدول یا چوب‌خط به‌صورت ابزار تألیف تعاملی کامل نشده است.
- مدل جمع و برداشتن، اشیای دو گروه را نمایش می‌دهد و پاسخ عددی می‌گیرد؛ جابه‌جایی آزاد اشیا روی بوم دست‌ورزی جداگانه هنوز وجود ندارد.
- آزمون TalkBack و ترتیب Focus فقط از نظر Semantics کد و متن‌های دامنه بررسی شده‌اند؛ اجرای واقعی روی دستگاه انجام نشده است.
