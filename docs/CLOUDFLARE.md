# نقل الصافرة إلى Cloudflare

هذا فرع مستقل عن النسخة الأصلية. الواجهة في Pages، وواجهات API داخل Worker في public/_worker.js. البيانات تحفظ في D1، ولا تُرفع روابط القنوات إلى Git.

## ما أعددناه؟
- Cloudflare Pages مع Worker يعالج مسارات /api/*.
- مخطط D1 للقنوات والإعدادات والجلسات والأكواد وسجل النشاط.
- استيراد M3U من لوحة الإدارة مباشرة إلى D1.
- ملف wrangler.toml لإعداد الربط.

## خطوات حساب Cloudflare التي تنفذها أنت
1. أنشئ قاعدة D1 باسم safra-control-db.
2. انسخ Database ID وضعه مكان REPLACE_WITH_D1_DATABASE_ID في wrangler.toml.
3. افتح D1 Console ونفّذ محتوى migrations/0001_init.sql.
4. أنشئ Pages project واربط مستودع GitHub NEXT11DEV/IPANeXT والفرع cloudflare-migration.
5. Build command: فارغ. Build output directory: public.
6. في Pages Settings ثم Variables and Secrets أضف Secret باسم SAFRA_PASSWORD وضع كلمة مرور قوية.
7. أضف D1 binding باسم DB واربطه بقاعدة safra-control-db.
8. فعّل النشر التلقائي. بعد نجاح النشر افتح /api/health للتأكد.

## ملاحظات مهمة
- لا تضع روابط بث خاصة أو ملفات M3U في GitHub.
- لا تشارك كلمة مرور لوحة الإدارة أو أسرار Cloudflare في المحادثة.
- تخزن القنوات والإعدادات والجلسات والأكواد في D1؛ R2 غير مطلوب لملف M3U النصي.
- تغيير كلمة المرور من داخل اللوحة غير مدعوم بعد؛ غيّر SAFRA_PASSWORD من Cloudflare Dashboard.
- قبل فتح الموقع للعامة، اختبر تسجيل الدخول والاستيراد وإضافة/تعديل/حذف قناة وتنزيل M3U.
