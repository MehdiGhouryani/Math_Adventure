# گزارش وضعیت دسترس‌پذیری — v0.36.0

## تغییرات ایستا
- کنترل صوتی compact با هدف لمس ۴۸dp و `contentDescription` صریح.
- cue کوتاه دیداری برای کودک؛ شرح کامل دستور در semantics/داده حفظ شده است.
- نشانگرهای مسیر Stage، وضعیت current/done/remaining را با semantics توصیف می‌کنند؛ تفاوت Story/Evidence/Stage بدون Activity مستقل نیز در توضیح دسترس‌پذیر حفظ شده است.
- Undo/Reset دارای نام دسترس‌پذیر هستند، هرچند در حالت visual-first متن دکمه فقط آیکون است.
- بازخورد فشرده دارای شرح معنایی کامل و جزئیات بازشونده است.

## موارد اجرا نشده
- TalkBack روی Android واقعی، ترتیب فوکوس RTL، خواندن اعداد/نشانگرها، Font Scale 1.0/1.3/1.6، High Contrast/Color Correction و Reduce Motion.
- تست کنترل صوتی روی دستگاه بدون TTS فارسی.
- تست لمس واقعی توسط کودک و دستگاه‌های مختلف.

وضعیت: **Static accessibility support present; device/runtime verification NOT RUN.**
