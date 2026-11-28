# Component Catalog — Math Adventure v0.30.0

## Shared Lesson Experience (حفظ‌شده از v0.29)
`LessonStageScaffold`, `LessonHeader`, `LessonProgress`, `LessonStageProgress`, `MascotGuide`, `AudioInstruction`, `ReplayAudioButton`, `HintPanel`, `FeedbackPanel`, `AccessibleChoice`, `PrimaryAction`, `RetryAction`, `PauseResumeControls`, `StageResult`, `SkillEvidenceCard`, `EvidenceCapture`.

## Interaction Boards

- `LessonStageProgress`: نوار وضعیت هفت مرحله که تعداد فعالیت‌های Runtime و شناسه‌های واقعاً تکمیل‌شده را می‌خواند؛ Stage فاقد Activity را «فعالیت اجرایی ندارد» نشان می‌دهد و آن را تکمیل‌شده فرض نمی‌کند. در حالت Review وضعیت اصلی را خالی/جدا نگه می‌دارد. این نوار وضعیت، جایگزین فعالیت تعاملی مستقل برای Stageهای فاقد Task نیست.

| Component | مسئولیت | وضعیت |
|---|---|---|
| `PairingBoard` | انتخاب عضو هر طرف و ساخت جفت | پیاده‌سازی Compose؛ UI test نوشته شده |
| `PairItem` | کنترل لمسی/معنایی هر آیتم | پیاده‌سازی |
| `PairConnector` | نمایش جفت ساخته‌شده و اصلاح آن | پیاده‌سازی |
| `DataGridBoard` | مدیریت ردیف‌های داده و بررسی برابری با مجموعه مرجع | پیاده‌سازی Compose؛ UI test نوشته شده |
| `DataCell` | خانه قابل لمس/پر/خالی با Semantics | پیاده‌سازی |
| `TallyGroup` | رسم چوب‌خط با دسته پنج‌تایی | پیاده‌سازی Canvas |
| `TallyInput` | افزودن/کاهش مقدار | پیاده‌سازی |
| `TallyResult` | نمایش مقدار و وضعیت تطبیق | پیاده‌سازی |
| `CombineGroupsBoard` | انتقال، ترکیب، بازگشت، Undo/Reset | پیاده‌سازی Tap؛ UI test نوشته شده |
| `ObjectGroup` | Tray مهره‌ها و انتخاب مقصد | پیاده‌سازی |
| `RemoveObjectsBoard` | برداشتن/بازگرداندن، Undo/Reset | پیاده‌سازی Tap؛ UI test نوشته شده |
| `ShapeQuestionBoard` | نام شکل و شمارش ویژگی | پیاده‌سازی |
| `ShapeFeatureHighlighter` | انتخاب ضلع/گوشه به ترتیب دلخواه | پیاده‌سازی |
| `ShapeFeatureGlyph` | Highlight روی Canvas و توصیف فارسی | پیاده‌سازی |
| `ShapeGridBuilder` | انتخاب نقاط شبکه‌ای و نمایش شکل | حفظ/اتصال به CountSequence |
| `NumberPathBoard` | نمایش مسیر عدد و انتخاب همسایه | حفظ/اتصال |
| `PatternStrip`, `RepeatUnitHighlighter`, `PatternChoiceBoard` | بازنمایی قانون و انتخاب ادامه الگو | حفظ/اتصال |

## Pure Domain Engines
- `PairingEngine` / `PairingState`: uniqueness، connect، disconnect، reset و comparison.
- `TallyEngine` / `TallyBoardState`: محدوده مقدار، add/remove، گروه‌های پنج‌تایی، تطبیق.
- `ObjectManipulationEngine` / `ObjectManipulationState`: move between groups، move to combined، return، combine all، remove، restore، undo، reset.
- `ShapeConstructionEngine` / `ShapeConstructionState`: انتخاب یکتای نقاط، تطبیق مستقل از ترتیب، undo/reset.

## Persistence binding
- `PilotProgressRepository.saveInteractionDraft` / `observeInteractionDraft` برای main session.
- `saveReviewInteractionDraft` / `getReviewDraft` برای Review مستقل.
- انواع Draft whitelisted: `pairing_state`, `data_grid_state`, `combine_state`, `remove_state`, `shape_features_state`.
- Draft در Room v5 موجود ذخیره می‌شود؛ Schema و Migration جدید وجود ندارد.

## محدودیت تأیید
UI testها در سورس هستند اما Compose/Android Compile و اجرای Emulator در محیط حاضر انجام نشده؛ از این رو این کاتالوگ، وضعیت Source Implementation را ثبت می‌کند نه تأیید Runtime.
