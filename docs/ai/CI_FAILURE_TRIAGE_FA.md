# گزارش ریشه‌یابی شکست‌های Emulator

**مبنای بررسی:** Run [49021942354](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/49021942354) · SHA `aa75c20cb0a4ebc6dabfa722d3fd487315de86a2`  
**نتیجه:** Android build / Lint / Domain JUnit موفق؛ Emulator instrumentation برابر **۶ شکست از ۲۱۹ تست**.

## یافته‌های تأییدشده از تطبیق تست و سورس

| مورد | تست | مشاهده در سورس | تشخیص اولیه |
|---|---|---|---|
| ۱ | `DomainActivityBoardsTest.lessonCompletionShowsOnlyRecordedPracticeWithoutInternalSkillIds` | UI متن «بازی در ردّ بازی‌هایت ثبت شده» را نشان می‌دهد؛ تست هنوز عبارت قدیمی «ردّ تمرینت» را انتظار دارد. | احتمالاً Assertion تست قدیمی است؛ متن محصول را فقط با تصمیم UX تغییر بده. |
| ۲ | `GridPatternContinueBoardTest.restoresDraftThatArrivesAfterBoardComposition` | Board برای خانه‌های بازیابی‌شده `خانهٔ انتخاب‌شده` اعلام می‌کند؛ تست عبارت قدیمی `خانهٔ سبز` را می‌جوید. | قرارداد semantics تست با وضعیت انتخاب‌شده همگام نیست؛ بازیابی Draft و شمار ۲ از ۳ باید حفظ شوند. |
| ۳–۴ | `World3NumberGridMirrorVerticalSliceScreenTest`؛ دو تست | `SymmetryBoard` شبکه ۷×۷ با خانه‌های ۴۸dp و پیمایش افقی دارد؛ Stage نیز در ستون عمودی قابل پیمایش قرار گرفته است. | تست باید پیمایش عمودی صفحه و افقی شبکه را جداگانه انجام دهد. هنوز ثابت نشده که مشکل از UI است یا Helper تست. |
| ۵–۶ | `World3Section14RemainingVerticalSlicesTest`؛ دو تست صفحه ۹۸ | همان الگوی شبکه/پیمایش در Candidate تقارن عمودی استفاده شده است. | همان فرضیهٔ nested scrolling؛ محور عمودی همچنان فرض طراحی Candidate و نیازمند تطبیق منبع است. |

## محل‌های بررسی
- متن پایان درس: `android/app/src/main/java/com/mathadventure/app/ui/screens/LessonScreens.kt`، تابع `LessonEvidenceRecap`.
- Board الگو: `android/app/src/main/java/com/mathadventure/app/ui/GridPatternContinueBoard.kt`.
- تست Board الگو: `android/app/src/androidTest/java/com/mathadventure/app/ui/GridPatternContinueBoardTest.kt`.
- Board تقارن: `android/app/src/main/java/com/mathadventure/app/ui/activities/GeometryActivityRenderers.kt`، تابع `SymmetryBoard`.
- تست‌های تقارن: `World3NumberGridMirrorVerticalSliceScreenTest.kt` و `World3Section14RemainingVerticalSlicesTest.kt`.

## ترتیب اصلاح M1
1. دو Assertion متن/semantics را با قرارداد واقعی و مورد تأیید UX هماهنگ کن؛ رفتار و مقدار Draft را تغییر نده.
2. Helper تست تقارن را طوری اصلاح کن که ابتدا ناحیهٔ Board در اسکرول عمودی دیده شود، سپس شبکه در محور افقی به ستون لازم برود.
3. اگر پس از اصلاح Helper، سلول در UI واقعی هنوز قابل دسترسی نیست، Bring-Into-View و تعامل در ۳۲۰dp را در خود UI اصلاح کن.
4. هیچ تستی حذف، Skip یا با شرط ضعیف‌تر جایگزین نشود.
5. آزمون Emulator کامل فقط پس از تکمیل دسته اصلاحات و با درخواست مالک/نقطه کنترل اجرا شود؛ APK روزمره تولید نشود.

**مرز محتوایی:** صفحه ۹۸ و دیگر Candidateهای تقارن خارج از Pilot هستند. این ریشه‌یابی مجوز تغییر Skill، محور، StageMap، Pilot Pack یا Release v0.37 نیست.
