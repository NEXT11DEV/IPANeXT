# Safra Control

لوحة إدارة عربية للصافرة، مبنية بـ Node.js مع إدارة قنوات M3U وواجهة Liquid Glass وتطبيق iOS باستخدام Capacitor.

## النشر على Render
اربط هذا المستودع والفرع `safra-panel-app` في Render ثم اختر Blueprint من `render.yaml`. الخدمة تحتاج خطة تدعم Persistent Disk حتى تحفظ بيانات القنوات والجلسات والإعدادات. احتفظ بسر `SAFRA_PASSWORD` الذي ينشئه Render.

## iOS
GitHub Actions ينشئ بناء IPA غير موقّع. يلزم توقيع Apple Developer (شهادة توزيع وProvisioning Profile) لإنتاج IPA قابل للتثبيت على أجهزة iPhone. التفاصيل في `ios/README.md`.

لا تحفظ كلمات المرور أو شهادات Apple داخل Git.