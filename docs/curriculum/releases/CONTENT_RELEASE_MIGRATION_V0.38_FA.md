# مبنای سازگاری انتشار تجمیعی پایهٔ اول — هدف v0.38

**وضعیت:** برنامهٔ مهاجرت/سازگاری، هنوز اجرا نشده  
**Release فعلی:** `world-1-0.37.0-draft-001`  
**Pack فعلی:** `g1-world-1-pack`  
**Pack هدف:** `g1-grade-1-pack`  
**Release هدف پیشنهادی:** `grade1-0.38.0-draft-001`

## هدف

این یادداشت prefix فعلی World 1 را ثبت می‌کند تا هنگام ساخت Pack تجمیعی پایهٔ اول، هیچ Activity قدیمی جابه‌جا، حذف یا با شناسهٔ دیگری جایگزین نشود.

## قانون مهاجرت

- Release v0.37 immutable باقی می‌ماند.
- Release جدید یک هویت مستقل دارد و شامل World 1 + World 2 خواهد بود.
- Room v5 و Sessionهای Release v0.37 پاک یا بازنویسی نمی‌شوند.
- طبق ADR-011، انتقال خودکار Session بین Releaseها انجام نمی‌شود. برای v0.38 یک Session جدید آغاز خواهد شد؛ Session/Attemptهای v0.37 در Room به‌عنوان تاریخچهٔ Release قبلی باقی می‌مانند.
- اگر بعداً انتقال ادامهٔ Session لازم شد، باید Migration مستقل و تراکنشی با ترتیب قدیمی/جدید، اعتبارسنجی کامل prefix و تست process-death نوشته شود. صرفاً برابر بودن تعداد Activityها کافی نیست.

## Prefix canonical نسخهٔ ۰٫۳۷

ترتیب زیر از `stageMap.activityIds` هر درس، با همان ترتیب هفت Stage canonical، استخراج شده است. این ترتیب با آرایهٔ خام `activities` در بعضی درس‌ها یکسان نیست و نباید از JSON خام به‌عنوان ترتیب Session استفاده شود.

| شماره | Activity ID | شماره | Activity ID |
|---:|---|---:|---|
| ۱ | `g1-counting-001-a1` | ۲۲ | `g1-number-build-001-a4` |
| ۲ | `g1-counting-001-a2` | ۲۳ | `g1-number-build-001-a5` |
| ۳ | `g1-counting-001-a4` | ۲۴ | `g1-number-build-001-a1` |
| ۴ | `g1-counting-001-a3` | ۲۵ | `g1-number-build-001-a3` |
| ۵ | `g1-counting-001-a5` | ۲۶ | `g1-number-build-001-a6` |
| ۶ | `g1-pattern-001-a2` | ۲۷ | `g1-number-build-001-a7` |
| ۷ | `g1-pattern-001-a3` | ۲۸ | `g1-shapes-data-001-a3` |
| ۸ | `g1-pattern-001-a4` | ۲۹ | `g1-shapes-data-001-a1` |
| ۹ | `g1-pattern-001-a5` | ۳۰ | `g1-shapes-data-001-a2` |
| ۱۰ | `g1-pattern-001-a1` | ۳۱ | `g1-shapes-data-001-a4` |
| ۱۱ | `g1-compare-sets-001-a1` | ۳۲ | `g1-shapes-data-001-a6` |
| ۱۲ | `g1-data-grid-002-a1` | ۳۳ | `g1-shapes-data-001-a5` |
| ۱۳ | `g1-compare-sets-001-a2` | ۳۴ | `g1-combine-remove-001-a3` |
| ۱۴ | `g1-compare-sets-001-a3` | ۳۵ | `g1-combine-remove-001-a6` |
| ۱۵ | `g1-compare-sets-001-a4` | ۳۶ | `g1-combine-remove-001-a8` |
| ۱۶ | `g1-number-neighbor-001-a3` | ۳۷ | `g1-combine-groups-001-a1` |
| ۱۷ | `g1-number-neighbor-001-a4` | ۳۸ | `g1-remove-objects-001-a1` |
| ۱۸ | `g1-number-neighbor-001-a1` | ۳۹ | `g1-combine-remove-001-a4` |
| ۱۹ | `g1-number-neighbor-001-a5` | ۴۰ | `g1-combine-remove-001-a5` |
| ۲۰ | `g1-number-neighbor-001-a2` | ۴۱ | `g1-combine-remove-001-a7` |
| ۲۱ | `g1-number-build-001-a2` |  |  |

**تعداد prefix:** دقیقاً ۴۱ Activity یکتا، در ۷ درس و ۴۹ Stage position.

این ترتیب به‌صورت کد در `scripts/test_world1_release_prefix.py` کنترل و در Contracts Workflow اجرا می‌شود.

## گیت نسخهٔ هدف

پیش از فعال‌سازی Release هدف:

- هویت هدف `packId` و `contentReleaseId` با ADR-019 منطبق باشد.
- فهرست ۴۱ شناسهٔ بالا دقیقاً با prefix فهرست canonical جدید تطبیق داده شود.
- payload/answerKey/renderer و Stage mapping فعالیت‌های قبلی بدون تغییر باقی بمانند؛ اگر هرکدام تغییر کنند، این prefix دیگر migration-compatible نیست.
- Activityهای World 2 فقط پس از Activity شمارهٔ ۴۱ افزوده شوند.
- تمام Activity IDهای جدید globally unique باشند.
- تست Session/Attempt/CompletedActivity/Review و Room v5 پیش و پس از ارتقا اجرا شود.
- CI جدید و Emulator روی SHA هدف PASS شوند؛ PASS نسخه‌های قبل کافی نیست.

## پیامد و محدودیت

این یادداشت فعلاً **قرارداد برنامه‌ریزی** است، نه Migration Runtime. تا زمانی که JSON محتوای World 2، Release هدف و تست‌های migration ساخته نشده‌اند، هیچ Sessionی به Release جدید منتقل نمی‌شود.
