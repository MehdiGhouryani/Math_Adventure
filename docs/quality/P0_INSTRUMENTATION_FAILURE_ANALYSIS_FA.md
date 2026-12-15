# گزارش ریشه‌یابی شکست‌های Android Instrumentation — فاز P0

**نسخه:** ۰.۱  
**تاریخ بررسی:** ۱۵ دسامبر ۲۰۲۶  
**وضعیت:** تحلیل مبتنی بر لاگ و کد؛ هنوز هیچ اصلاح Android اجرا نشده است.  
**مبنای بررسی:** main · SHA aa75c20cb0a4ebc6dabfa722d3fd487315de86a2

> این گزارش علت‌های محتمل را از شواهد موجود جدا می‌کند. چهار شکست Symmetry تا اجرای مجدد پس از اصلاح Test Helper، «باگ قطعی محصول» محسوب نمی‌شوند.

---

## ۱. خلاصهٔ اجرای ناموفق

[GitHub Actions Run 49021942354](https://github.com/MehdiGhouryani/Math_Adventure/actions/runs/49021942354)

| بخش | نتیجه |
|---|---|
| Android Build / APK | PASS |
| Domain JUnit | PASS |
| Android Lint | PASS |
| Compile Instrumentation APK | PASS |
| Emulator Instrumentation | FAIL |
| تعداد تست اجراشده | ۲۱۹ |
| شکست واقعی ثبت‌شده در Runner | ۶ |

گزارش کامل تست در Artifact با نام math-adventure-instrumentation-results ذخیره شده است.

### وضعیت Emulator

در ابتدای Boot، ADB چند بار device offline برگرداند؛ اما این وضعیت موقت بود:

- Emulator با API 30 در نهایت Boot شد.
- sys.boot_completed=1 ثبت شد.
- PackageManager، Settings، ActivityManager و StorageManager آماده شدند.
- هر دو APK با موفقیت نصب شدند.
- AndroidJUnitRunner شروع شد و ۲۱۹ تست را اجرا کرد.

بنابراین ADB offline اولیه، علت مستقیم شش Assertion شکست‌خورده نیست. این مورد یک تأخیر/ریسک پایداری CI است و باید جدا از شکست‌های تست پیگیری شود.

---

## ۲. تحلیل شش شکست

### شکست ۱ — متن قدیمی در Assertion تست

**تست:** lessonCompletionShowsOnlyRecordedPracticeWithoutInternalSkillIds  
**فایل:** DomainActivityBoardsTest.kt، خط ۱۸۷۹

- انتظار تست: «۱ بازی در ردّ تمرینت ثبت شده.»
- متن فعلی UI: «۱ بازی در ردّ بازی‌هایت ثبت شده.»
- محاسبهٔ تعداد فعالیت‌های ثبت‌شده از SkillEvidenceRecord انجام می‌شود و مقدار مورد انتظار ۱ است.

**تشخیص:** اختلاف متن تست با Copy فعلی محصول؛ شواهدی از خرابی محاسبه یا داده وجود ندارد.

**اقدام پیشنهادی:** Assertion را با متن فعلی هماهنگ کن یا تست را طوری بنویس که تعداد و مفهوم پیام را بررسی کند، بدون اینکه Copy غیرضروری را دوباره در تست hard-code کند. متن محصول را صرفاً برای سبزکردن تست به عبارت قدیمی برنگردان.

منابع:
- [Test assertion](https://github.com/MehdiGhouryani/Math_Adventure/blob/aa75c20cb0a4ebc6dabfa722d3fd487315de86a2/android/app/src/androidTest/java/com/mathadventure/app/ui/DomainActivityBoardsTest.kt#L1879)
- [متن فعلی UI](https://github.com/MehdiGhouryani/Math_Adventure/blob/aa75c20cb0a4ebc6dabfa722d3fd487315de86a2/android/app/src/main/java/com/mathadventure/app/ui/screens/LessonScreens.kt#L326-L338)

### شکست ۲ — انتظار اشتباه برای Content Description

**تست:** restoresDraftThatArrivesAfterBoardComposition  
**فایل:** GridPatternContinueBoardTest.kt، خط ۱۲۶

Draft تست 0,1,x است؛ دو ستون هدف انتخاب شده‌اند. UI برای خانه‌های انتخاب‌شده در ستون‌های هدف این توصیف را تولید می‌کند:

«خانهٔ انتخاب‌شده ردیف بالا، ستون ۷»

اما تست دنبال این عبارت می‌گردد:

«خانهٔ سبز ردیف بالا، ستون ۷»

در قرارداد فعلی:
- خانهٔ سبز، خانهٔ داده‌شده در ستون‌های اولیه است.
- خانهٔ انتخاب‌شده، پاسخ انتخاب‌شده در ستون‌های هدف است.

**تشخیص:** Assertion با قرارداد Accessibility فعلی هم‌خوان نیست؛ احتمالاً تست قدیمی شده است.

**اقدام پیشنهادی:** تست باید Content Description واقعی و معنای «انتخاب‌شده» را بررسی کند؛ نام‌گذاری UI را بدون دلیل تغییر نده.

منابع:
- [Test assertion](https://github.com/MehdiGhouryani/Math_Adventure/blob/aa75c20cb0a4ebc6dabfa722d3fd487315de86a2/android/app/src/androidTest/java/com/mathadventure/app/ui/GridPatternContinueBoardTest.kt#L108-L128)
- [قرارداد توصیف خانه‌ها](https://github.com/MehdiGhouryani/Math_Adventure/blob/aa75c20cb0a4ebc6dabfa722d3fd487315de86a2/android/app/src/main/java/com/mathadventure/app/ui/GridPatternContinueBoard.kt#L108-L132)

### شکست‌های ۳ تا ۶ — پیمایش دوبعدی در تست Symmetry

| تست | فایل | عنصر ناموفق |
|---|---|---|
| anIncorrectMirrorCellCanBeUndoneAndReplaced | World3NumberGridMirrorVerticalSliceScreenTest.kt | سطر ۷، ستون ۳ |
| page83CompletesFourAuthoredHorizontalMirrorTasksAndReviewsEvidence | همان فایل | سطر ۷، ستون ۳ |
| page98KeepsTheProvisionalAxisVisibleAndAllowsCorrection | World3Section14RemainingVerticalSlicesTest.kt | سطر ۳، ستون ۶ |
| page98CompletesAllFourCandidateReflectionsAndReviewsEvidence | همان فایل | سطر ۴، ستون ۵ |

هر چهار خطا از assertIsDisplayed() روی خانه‌ای با Content Description معتبر و مورد انتظار ناشی شده‌اند؛ خطا، پیدا نشدن مدل دامنه یا شکست ارزیابی پاسخ نیست.

**ساختار فعلی UI:**
- LessonStageScaffold محتوای درس را داخل verticalScroll قرار می‌دهد.
- SymmetryBoard برای حفظ حداقل لمس ۴۸dp، شبکه را داخل horizontalScroll قرار می‌دهد.
- در نتیجه، خانه‌ها داخل دو والد پیمایشی با جهت متفاوت قرار گرفته‌اند.

**اشکال Test Helper فعلی:**
- تست عنوان «محور تقارن» را به ابتدای دید عمودی می‌آورد.
- سپس روی شبکه swipe افقی اجرا می‌کند.
- در پایان performScrollTo() را روی خود خانه اجرا می‌کند.
- طبق مستندات رسمی Compose، performScrollTo() فقط نزدیک‌ترین Scroll Parent را جابه‌جا می‌کند؛ برای خانهٔ داخل شبکه، این والد همان horizontalScroll است، نه verticalScroll بیرونی.

پس اگر خانه از نظر عمودی خارج از Viewport باشد، پیمایش افقی آن را قابل مشاهده نمی‌کند. این توضیح با Stack Traceها و ساختار کد سازگار است؛ ولی برای تأیید نهایی باید Test Helper اصلاح و روی Emulator دوباره اجرا شود.

**اقدام پیشنهادی:**
1. پیش از پیمایش افقی، محتوای بیرونی درس را به‌اندازهٔ لازم عمودی جابه‌جا کن تا خود شبکه و ردیف هدف در Viewport باشند.
2. سپس شبکه را افقی به ستون هدف ببر.
3. assertIsDisplayed() و تعامل واقعی را حفظ کن.
4. اگر پس از پیمایش هر دو محور، خانه هنوز نمایش داده نشد، آن‌وقت Layout/Clipping خود SymmetryBoard را بررسی کن.

**ممنوع:** حذف Assertion، تغییر Content Description به متن مبهم، کوچک‌کردن هدف لمس زیر ۴۸dp یا حذف تست‌های تقارن.

منابع:
- [SymmetryBoard و horizontalScroll](https://github.com/MehdiGhouryani/Math_Adventure/blob/aa75c20cb0a4ebc6dabfa722d3fd487315de86a2/android/app/src/main/java/com/mathadventure/app/ui/activities/GeometryActivityRenderers.kt#L75-L165)
- [verticalScroll صفحهٔ درس](https://github.com/MehdiGhouryani/Math_Adventure/blob/aa75c20cb0a4ebc6dabfa722d3fd487315de86a2/android/app/src/main/java/com/mathadventure/app/ui/CountingVerticalSliceStages.kt#L140-L160)
- [Helper تست صفحهٔ ۸۳](https://github.com/MehdiGhouryani/Math_Adventure/blob/aa75c20cb0a4ebc6dabfa722d3fd487315de86a2/android/app/src/androidTest/java/com/mathadventure/app/ui/World3NumberGridMirrorVerticalSliceScreenTest.kt#L168-L195)
- [Helper تست صفحهٔ ۹۸](https://github.com/MehdiGhouryani/Math_Adventure/blob/aa75c20cb0a4ebc6dabfa722d3fd487315de86a2/android/app/src/androidTest/java/com/mathadventure/app/ui/World3Section14RemainingVerticalSlicesTest.kt#L205-L225)
- [Compose performScrollTo()](https://developer.android.com/reference/kotlin/androidx/compose/ui/test/SemanticsNodeInteraction#performScrollTo())
- [Compose nested scrolling](https://developer.android.com/develop/ui/compose/touch-input/scroll/nested-scroll-modifiers)

---

## ۳. یک مانع پنهان در CI پس از رفع شش تست

در android/scripts/run-instrumentation-on-emulator.sh دو مقدار با هم ناسازگارند:

- Comment: انتظار ۲۱۲ تست
- EXPECTED_TEST_COUNT: انتظار ۲۱۳ تست
- مقدار اعلام‌شده توسط Runner در Run 49021942354: ۲۱۹ تست

در اجرای فعلی، اسکریپت به‌علت وجود FAILURES!!! پیش از رسیدن به مقایسهٔ تعداد، خارج شده است. بنابراین پس از رفع شش شکست، حتی اگر ۲۱۹ تست همگی موفق شوند، Guard فعلی با انتظار ۲۱۳ تست CI را دوباره Fail خواهد کرد.

**اقدام پیشنهادی:** Guard را از عدد ثابت جدا کن. مقدار `numtests` اعلام‌شده توسط Runner، تعداد اجراشده در خلاصهٔ نهایی و تعداد شکست‌ها باید با هم سازگار باشند؛ مقادیر باید معتبر و غیرصفر باشند و در اجرای موفق، تعداد شکست صفر باشد. قالب واقعی خروجی موفق و ناموفق AndroidJUnitRunner را از روی لاگ بررسی کن؛ صرفاً `EXPECTED_TEST_COUNT` را از ۲۱۳ به ۲۱۹ تغییر نده. در صورت نبودن هرکدام از داده‌های لازم یا اختلاف شمارنده‌ها، اسکریپت باید Fail-Closed شود و علت تشخیصی چاپ کند.

منبع: [بخش اجرای Runner و شمار تست](https://github.com/MehdiGhouryani/Math_Adventure/blob/aa75c20cb0a4ebc6dabfa722d3fd487315de86a2/android/scripts/run-instrumentation-on-emulator.sh#L175-L213)

---

## ۴. ترتیب اصلاح پیشنهادی P0

1. اصلاح Assertion متن تست شمارهٔ ۱.
2. اصلاح Assertion Accessibility تست شمارهٔ ۲.
3. اصلاح Test Helper تقارن برای پیمایش عمودی و سپس افقی.
4. اصلاح Guard تعداد تست در اسکریپت Instrumentation.
5. اجرای مجدد Build، Lint، Domain JUnit و کل Instrumentation.
6. بررسی دقیق گزارش ۲۱۹ تست و اجرای مجدد برای اطمینان از نبود Flaky Test.

طبق سیاست فعلی مالک، تمام اصلاحات P0 مستقیماً روی شاخهٔ مشترک `main` انجام می‌شوند؛ Branch یا PR جدید نسازید، مگر مالک صریحاً استثنا بخواهد. پیش از هر Commit، آخرین HEAD را از GitHub بخوانید و تغییرات هم‌زمان را حفظ کنید. PRهای قدیمی و نامرتبط را وارد این کار نکنید. هیچ تغییری در Room schema، دادهٔ پیشرفت، منطق پاسخ فعالیت یا محتوای آموزشی انجام ندهید، مگر ریشه‌یابی فنی ضرورت آن را ثابت کند و مهاجرت/ADR لازم تهیه شود.



**سیاست اجرای جاری:** PR #4 در ۱۵ دسامبر ۲۰۲۶ ادغام شده و دستورالعمل AI در `AGENTS.md` توسعهٔ مستقیم روی `main` را الزام می‌کند. این گزارش بر اجرای تاریخی SHA `aa75c20` استوار است؛ پیش از هر اصلاح، مدل باید کد، تست‌ها و وضعیت جاری `main` را دوباره بررسی کند و هیچ‌یک از تشخیص‌های احتمالی را بدون تأیید شواهد، علت قطعی تلقی نکند.

## ۵. معیار عبور Gate P0

- [ ] هر شش تست اصلی با Assertion سالم عبور کنند.
- [ ] تعداد تست اعلام‌شده توسط Runner با تعداد تست موفق برابر باشد.
- [ ] هیچ تستی حذف یا تضعیف نشده باشد.
- [ ] Android Build، Lint و Domain JUnit موفق باشند.
- [ ] Room schema v5 و داده‌های قبلی بدون تغییر ناخواسته حفظ شوند.
- [ ] تست‌های تقارن روی Emulator، هم در پیمایش عمودی و هم افقی، قابل تعامل باشند.
- [ ] گزارش CI، SHA و ریسک‌های باقی‌مانده ثبت شوند.

**نتیجهٔ فعلی:** دو مورد به‌احتمال بسیار زیاد Assertion قدیمی‌اند؛ چهار مورد به‌احتمال زیاد از Test Helper و پیمایش دوبعدی ناشی می‌شوند. Guard تعداد تست نیز یک مانع قطعیِ بعد از رفع شکست‌هاست. تا اجرای مجدد، Gate P0 باز می‌ماند.
