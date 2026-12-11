# تطبيق الصافرة لنظام iOS

GitHub Actions ينشئ مشروع Capacitor iOS على macOS ويبني IPA غير موقّع. لا يمكن تثبيت IPA غير موقّع على iPhone عادي. يلزم Apple Developer signing:
- IOS_CERTIFICATE_BASE64: شهادة توزيع بصيغة P12 مشفرة Base64
- IOS_CERTIFICATE_PASSWORD: كلمة مرور الشهادة
- IOS_PROVISION_PROFILE_BASE64: ملف provisioning profile بصيغة Base64
- IOS_TEAM_ID: Apple Developer Team ID

أضف هذه القيم من GitHub Settings > Secrets and variables > Actions. لا تضعها داخل المستودع.