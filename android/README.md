# تطبيق الصافرة Android

مشروع Android أصلي مبني بـ Kotlin وJetpack Compose وMedia3 ExoPlayer.

## الواجهات
- عند التشغيل تظهر شاشة اختيار نوع الجهاز: الجوال أو الشاشات.
- وضع الجوال يعرض قائمة قنوات مناسبة للمس.
- وضع الشاشات يعرض شبكة أكبر وبطاقات قابلة للتحديد بالريموت.
- المشغل يدعم روابط HTTP(S) وصيغ البث التي يدعمها ExoPlayer، ومنها HLS.

## مصدر القنوات
يقرأ التطبيق الإعدادات العامة من:
`https://ipanext.yousifjiboori-dd5.workers.dev/api/config`
ويستخدم `channels.url` كرابط قائمة M3U. إذا لم يكن الرابط مضبوطاً، يمكن إدخال رابط M3U داخل التطبيق.

لا توجد روابط بث خاصة أو مفاتيح وصول مضمنة في التطبيق أو المستودع.

## بناء APK تجريبي
يعمل GitHub Actions عند الدفع إلى فرع `android-app` أو يدوياً. ينشئ APK debug للتجربة، ويمكن تنزيله من Artifacts في تشغيل workflow. هذا ليس إصدار متجر Play موقّعاً للإنتاج.


Build verification: Android debug APK is produced by the `Build Safra Android` GitHub Actions workflow.
