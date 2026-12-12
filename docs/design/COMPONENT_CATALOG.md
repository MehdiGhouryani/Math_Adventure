# Component Catalog — v0.37.0

## Student-facing components

| Component | Role in v0.36 | Status |
|---|---|---|
| `StageSceneIllustration` | انتخاب و نمایش تصویر صحنه بر اساس Lesson ID | World 1 scene assets + shared World 2 camp identity; mapping covered by Instrumentation test |
| `EarlyStageScene` | نمایش Scene در Hands-on و Visual Representation | Reuses shared lesson-scene mapping; concept-specific objects remain in Compose Boards |
| `StageStoryCard` | تصویر بزرگ، عنوان مأموریت اختصاصی هر درس، صوت و داستان بازشونده | Implemented |
| `LessonStageProgress` | مسیر هفت‌مرحله‌ای با نشانگرهای کم‌ارتفاع | Implemented; stage statuses retained in semantics |
| `AudioInstruction(compact=true)` | پخش فایل صوتی تأییدشدهٔ بسته با fallback به TTS فارسی؛ کنترل ۴۸dp و نام دسترس‌پذیر | Runtime wired; bundled asset install and device playback require release verification |
| `PromptVisualCue` | دستور یک‌خطی با نشانهٔ دیداری، full description in semantics | Implemented for visual-first prompts |
| `FeedbackPanel(compactStudent=true)` | بازخورد کوتاه؛ متن و راهبرد کامل تا درخواست کودک در حالت فشرده پنهان می‌ماند؛ semantics با حالت باز/بسته همگام است | Implemented; progressive disclosure and TalkBack semantics tested |
| `PilotBottomFeedbackPanel` | نمایش Hint و پیام بازخورد در پنل پایین؛ راهبرد طولانی پشت دکمهٔ ۴۸dp و قابل اسکرول با محدودیت ارتفاع ۱۳۲dp | Implemented; RTL/font-scale test and explicit reveal interaction added |
| `AdventureLessonPath` | مسیر غیرقفل‌دار درس‌ها؛ نشان کوچک روی گرهٔ درس تکمیل‌شده از Summary پاداش محلی مشتق می‌شود و وضعیت نشان برای TalkBack اعلام می‌شود | Implemented; badge is completion-gated; upcoming lessons remain open |
| `MascotGuide` | بازخورد مختصر پس از پاسخ/اصلاح، نه دستور تکراری قبل از فعالیت | Implemented |
| `LearningEngagementCard` | نمایش ستاره‌های تکمیل یکتا، مأموریت سه فعالیت و نشان‌های پایان درس؛ مشتق از Completionهای محلی در Pack/Release جاری | Implemented; ADR-021; no wallet or Room migration |
| `PilotMascotReactionPolicy` | اتصال حالت ماسکات به موفقیت/راهنمایی/پیشرفت؛ پاسخ اشتباه از حالت Hint دوستانه استفاده می‌کند، نه Surprise تنبیهی | Implemented; existing six poses and Reduce Motion reused |

## Activity renderers

- `ActivityPromptRenderer.visualFirst` برای `hands_on`, `hands_on_experience`, `visual_representation` فعال است.
- انواع Count, Pattern, Compare, DataGrid, Shape, StoryChoice, CategorySort, NumberNeighbor, Combine و Remove cue کوتاه دارند.
- `FivePlusBoard` قاب پنج‌خانه‌ای گروه پایه را کنار یک/دو واحد اضافه نگه می‌دارد؛ برای `CountTotal.layoutVariant=five-plus` و فقط مقدارهای ۶ و ۷ استفاده می‌شود. عدد کل روی برد نشان داده نمی‌شود و باید از گزینه‌های پاسخ انتخاب شود.
- برای `DataGridBoard`, `StoryChoiceBoard` و `CategorySortingBoard` متن‌های تکراری در visual-first حالت پنهان می‌شوند؛ محتوای data/answer IDs تغییر نکرد.
- `CountSequence` همچنان انتخاب order-independent، order marker، Undo و Reset را دارد.

## منابع تصویری جدید

هشت WebP با ابعاد 512×512 در `android/app/src/main/res/drawable-nodpi/`:
`stage_scene_counting`, `stage_scene_pattern`, `stage_scene_compare`, `stage_scene_number_path`, `stage_scene_five_frame`, `stage_scene_shapes_data`, `stage_scene_combine_remove`, `stage_scene_celebration`.

نگاشت کامل و وضعیت Draft در `STAGE_SCENE_ASSET_REGISTER_V0.36_FA.csv` ثبت شده است.

## Release baseline

این کاتالوگ وضعیت UI/Compose پس از حفظ سازگاری Runtime با World 1 v0.37.0 و در کنار قابلیت‌های Draft دنیای ۲ را ثبت می‌کند. ثبت یک Renderer در این سند به معنی فعال‌شدن Candidate در Pilot Pack نیست.

## Backward compatibility

- هیچ Activity ID، Skill ID، Renderer family، Activity schema یا Room schema حذف/تغییر نکرد.
- `visualFirst` مقدار پیش‌فرض false دارد؛ screenهایی که آن را فعال نمی‌کنند، رفتار متنی سابق را حفظ می‌کنند.
- `showPromptText` در renderer boardها مقدار پیش‌فرض true دارد.
