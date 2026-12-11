# Safra Control — Cloudflare migration

هذا فرع مستقل لتجهيز نقل لوحة الصافرة من Render إلى Cloudflare. النسخة الأصلية والفرع safra-panel-app لم يتم تعديلهما.

راجع docs/CLOUDFLARE.md. البنية تستخدم Cloudflare Pages + Pages Worker + D1. استيراد قوائم M3U يتم من داخل لوحة الإدارة، ولا تحفظ روابط البث الخاصة في ملفات Git.

- Pages output directory: public
- Build command: فارغ
- Worker: public/_worker.js
- D1 schema: migrations/0001_init.sql

مسار iOS موجود في GitHub Actions. يلزم توقيع Apple Developer لإنتاج IPA قابل للتثبيت على iPhone.
