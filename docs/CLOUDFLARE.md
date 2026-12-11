# نشر الصافرة على Cloudflare Workers

هذا فرع مستقل عن النسخة الأصلية. النشر هنا يتم كـ **Worker مع Static Assets** حتى يعمل رابط `workers.dev` الذي أنشأته. لا تستخدم إعدادات Pages لهذا الفرع.

## الملفات
- `worker/index.js`: واجهة API ولوحة الإدارة.
- `public/`: ملفات الموقع الثابتة.
- `migrations/0001_init.sql`: جداول قاعدة D1.
- `wrangler.toml`: إعداد Worker وربط الملفات الثابتة وD1.

## الإعداد المطلوب مرة واحدة في Cloudflare
1. أنشئ قاعدة D1 باسم `safra-control-db`.
2. من D1 Console نفّذ محتوى `migrations/0001_init.sql`.
3. انسخ Database ID من صفحة قاعدة البيانات.
4. افتح Worker المرتبط بهذا المستودع، ثم Settings → Bindings، وأضف D1 database binding بالاسم `DB` واختر قاعدة `safra-control-db`.
5. من Settings → Variables and Secrets أضف Secret باسم `SAFRA_PASSWORD` وضع كلمة مرور قوية من اختيارك.
6. انتظر اكتمال آخر Deployment بعد تحديث GitHub.

## ملاحظة عن wrangler.toml
استبدل `REPLACE_WITH_D1_DATABASE_ID` في `wrangler.toml` بمعرّف قاعدة D1 الحقيقية إذا كان النشر يعتمد على إعداد Wrangler من المستودع. إذا أضفت الربط من لوحة Cloudflare، تأكد أن اسمه بالضبط `DB`.

## الفحص
- افتح `/api/health` ويجب أن ترى استجابة JSON فيها `ok: true`.
- افتح الصفحة الرئيسية ويجب أن تظهر لوحة «الصافرة».
- سجّل الدخول بكلمة المرور التي وضعتها في Secret.

## تنبيهات
- لا تضع كلمة المرور أو أسرار Cloudflare أو روابط بث خاصة في GitHub أو المحادثة.
- استيراد M3U يستبدل القنوات الموجودة؛ جرّبه أولاً على قاعدة جديدة أو احتفظ بنسخة احتياطية.
- تغيير كلمة المرور يتم بتحديث Secret `SAFRA_PASSWORD` من Cloudflare.
- لا تحذف النسخة الأصلية أو خدمة Render قبل التأكد من عمل النسخة الجديدة.
