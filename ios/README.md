# تطبيق الصافرة لنظام iOS

يُنشأ مشروع Capacitor iOS في GitHub Actions على macOS. التطبيق يستخدم موقع لوحة الصافرة المنشور على Render داخل WebView.

## بناء IPA
يبدأ workflow ببناء IPA غير موقّع كأثر تجريبي. لتثبيته على iPhone يلزم توقيعه بشهادة Apple Distribution وملف Provisioning Profile؛ أضف الأسرار التالية إلى إعدادات المستودع:
- IOS_CERTIFICATE_BASE64: شهادة توزيع بصيغة .p12 مشفّرة Base64
- IOS_CERTIFICATE_PASSWORD: كلمة مرور الشهادة
- IOS_PROVISION_PROFILE_BASE64: ملف provisioning profile بصيغة Base64
- IOS_TEAM_ID: Apple Developer Team ID

لا تضع مفاتيح أو شهادات داخل ملفات المستودع.