# گزارش تکمیل Activity برای Stageهای جهان اول — v0.34.0

## نتیجه

در ادامهٔ v0.33، تعداد Activityهای Pilot از ۲۷ به ۴۱ رسید. ۱۴ Activity جدید اضافه و صفر Activity قبلی حذف شد. همه ۳۵ جایگاه فعالیت‌محور از پنج نوع Stage در هفت درس اکنون به Activity وصل‌اند. Story Context و Learning Evidence در هر درس Milestoneهای بدون امتیاز باقی می‌مانند.

## فهرست ۱۴ Activity افزوده‌شده

| درس | Activity | Stage | خانواده تعامل | مهارت |
|---|---|---|---|---|
| شمارش | `g1-counting-001-a4` | language_symbol | count_objects / five-frame symbol match | CNT-002 |
| شمارش | `g1-counting-001-a5` | learning_transfer | count_objects / one-to-one selection | CNT-001 |
| الگو | `g1-pattern-001-a2` | hands_on | continue_pattern / tap choice | PAT-001 |
| الگو | `g1-pattern-001-a3` | visual_representation | continue_pattern / repeating unit AAB | PAT-001 |
| الگو | `g1-pattern-001-a4` | language_symbol | continue_pattern / Persian verbal labels | PAT-001 |
| الگو | `g1-pattern-001-a5` | guided_practice | continue_pattern / three-shape cycle | PAT-001 |
| مقایسه دسته‌ها | `g1-compare-sets-001-a2` | language_symbol | story_choice / = and ≠ | CNT-005 |
| مقایسه دسته‌ها | `g1-compare-sets-001-a3` | guided_practice | compare_sets / one-to-one pairing | CNT-005 |
| مقایسه دسته‌ها | `g1-compare-sets-001-a4` | learning_transfer | compare_sets / changed context | CNT-005 |
| همسایه عددی | `g1-number-neighbor-001-a3` | hands_on | number_neighbor / next number | CNT-004 |
| همسایه عددی | `g1-number-neighbor-001-a4` | visual_representation | number_neighbor / preceding number | CNT-004 |
| همسایه عددی | `g1-number-neighbor-001-a5` | guided_practice | number_neighbor / next number from 4 | CNT-004 |
| ساخت مقدار پنج | `g1-number-build-001-a7` | learning_transfer | combine_groups / 1 + 4 | NUM-007 |
| ترکیب و برداشتن | `g1-combine-remove-001-a8` | language_symbol | story_choice / + vs − interpretation | PRO-001 |

## کیفیت طراحی آموزشی

- **از عینی به نماد:** شمارش اشیای برگ و قاب پنج‌تایی به عدد پیوند داده می‌شود؛ مقایسهٔ گروه‌ها با جفت‌سازی و سپس نماد رابطه نمایش داده می‌شود.
- **تدریج در الگو:** تکمیل الگوی کوتاه، مشاهدهٔ واحد تکرار، توصیف کلامیِ دو برگ و یک ستاره و سپس تمرین هدایت‌شده.
- **تمرین همسایه عددی:** رابطهٔ یکی قبل/بعد در مسیر عددی با اعداد گوناگون تمرین می‌شود؛ سرعت پاسخ معیار نیست.
- **انتقال:** تغییر داستان/شیء یا ساختار عددی، هدف ریاضی را ثابت نگه می‌دارد.
- **بازخورد:** متن‌های اصلاحی کودک را به مشاهدهٔ مجدد و راهبرد درست دعوت می‌کنند؛ پاسخ نادرست به‌عنوان فرصت بازنگری است.
- **دسترسی:** گزینه‌ها با Tap انتخاب می‌شوند؛ در الگوی واژگانی، شناسه پایدار گزینه جدا از برچسب فارسی نگه داشته می‌شود.

## مرزها و ریسک‌ها

- این فعالیت‌ها با Traceهای ثبت‌شده در Pilot Pack هم‌راستا هستند؛ PDF کتاب و راهنمای معلم در Baseline موجود نبودند. Source Trace باید توسط متخصص و با نسخه معتبر کتاب تطبیق داده شود.
- تمام محتوا و فعالیت‌های جدید `draft_requires_educator_review` باقی می‌مانند.
- رندرها به خانواده‌های موجود متصل‌اند، اما Android Compose compilation و Runtime اجرا نشده‌اند.
- این کار نگاشت Activity را تکمیل می‌کند، اما به‌تنهایی ناوبری مستقل Stageها یا تأیید کامل UX را اثبات نمی‌کند.
