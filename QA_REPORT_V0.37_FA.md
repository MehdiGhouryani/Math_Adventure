# گزارش QA — Math Adventure v0.37.0

## خلاصه

**نتیجه تست‌های قابل اجرا: PASS**؛ **آمادگی Native Android Build: BLOCKED**.

## اجرا و نتیجه

| تست | نتیجه |
|---|---|
| `scripts/validate_contracts.py` | PASS |
| `scripts/validate_world1_stage_content.py` | PASS |
| `scripts/test_stage_activity_order.py` | PASS |
| `scripts/validate_student_text_density.py` | PASS |
| `scripts/validate_grade1_curriculum_map.py` | PASS |
| `scripts/test_android_doctor.py` | PASS — 5 tests |
| `scripts/validate_android_foundation.py` | PASS |
| `scripts/test_local_sqlite_migrations.py` | PASS |
| `scripts/test_visual_assets.py` | PASS |
| `android/scripts/test-domain.sh` | PASS — all dependency-free Kotlin domain checks, including the new ordering checks |
| `06_Prototype/test_visual_first_student_v036.py` | PASS |
| `06_Prototype/test_stage_ux_refresh_v035.py` | PASS |
| `06_Prototype/test_g1_counting_vertical_slice.py` | PASS |
| Android Build preflight | BLOCKED — missing official Gradle Wrapper JAR and Android SDK env |

## پوشش تست جدید ترتیب

- ترتیب Activityها از stageMap استخراج می‌شود، نه آرایهٔ خام JSON.
- هر Activity باید دقیقاً یک‌بار به Stage وصل باشد.
- `stageId` موجود در Activity باید با Stage مالک تطبیق داشته باشد.
- ۷ درس / ۴۱ Activity کنترل می‌شوند؛ شش آرایهٔ خام از هفت درس با ترتیب StageMap اختلاف داشتند.

## باقیمانده QA

- JUnit/Android Instrumentation جدید روی دستگاه واقعی اجرا نشده است.
- Compose UI، Room persistence، TalkBack، RTL focus، Font Scale و Performance Runtime نیازمند محیط Android SDK/Emulator هستند.
- محتوا و دارایی‌ها هنوز نیازمند بازبینی آموزگار هستند.
- Prototypeهای Browser تأییدکنندهٔ Native Compose نیستند.
