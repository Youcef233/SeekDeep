# SeekDeep — تطبيق دردشة أندرويد بواجهة DeepSeek

تطبيق أندرويد مبني بـ **Kotlin** و **Jetpack Compose (Material 3)** للاتصال بـ DeepSeek API، مع دعم كامل للغة العربية (RTL)، الوضع الداكن العصري، حفظ الإعدادات تلقائياً، وبناء تلقائي لملف APK عبر GitHub Actions.

## أبرز التحسينات والإصلاحات
- **إصلاح GitHub Actions:** ترقية الإجراءات إلى `v4` (`checkout@v4`, `setup-java@v4`, `upload-artifact@v4`) واستخدام `gradle/actions/setup-gradle@v4` لتشغيل البناء بدون الحاجة لملف `gradlew` أو `gradle-wrapper.jar`.
- **إصلاح الاعتماديات والأمان:** إزالة `org.json:json` الزائد (موجود أصلاً داخل نظام أندرويد) وإزالة `usesCleartextTraffic="true"` لأن الاتصال يتم عبر `HTTPS`.
- **تحسين الاتصال بـ DeepSeek API:** استخدام `OkHttpClient` مشترك بدلاً من إنشائه مع كل رسالة، معالجة أخطاء HTTP (401، 402، 429) برسائل عربية واضحة، عدم إرسال رسائل الخطأ ضمن سجل المحادثة، ودعم عرض التفكير (`reasoning_content`) لنموذج `deepseek-reasoner`.
- **حفظ الإعدادات:** حفظ مفتاح API والنموذج المختار والرسالة التوجيهية (`System Prompt`) محلياً عبر `SharedPreferences`.
- **تصميم عصري وواجهة عربية:** دعم كامل للاتجاه من اليمين إلى اليسار (RTL)، شاشة ترحيب واقتراحات سريعة، فقاعات رسائل أنيقة مع زر نسخ، مؤشر تفكير متحرك، وأيقونة تطبيق مخصصة.

## طريقة الرفع على GitHub واستخراج APK
1. أنشئ مستودعاً (Repository) جديداً على [GitHub](https://github.com/new) باسم `SeekDeep`.
2. فك ضغط هذا الملف `SeekDeep-Android.zip` وارفع جميع الملفات والمجلدات الموجودة داخله إلى المستودع (بما في ذلك مجلد `.github` المخفي).
   - عبر Git في سطر الأوامر:
     ```bash
     git init
     git add .
     git commit -m "Initial SeekDeep Android app"
     git branch -M main
     git remote add origin https://github.com/USERNAME/SeekDeep.git
     git push -u origin main
     ```
3. افتح تبويب **Actions** داخل المستودع على GitHub وانتظر انتهاء بناء `Build SeekDeep APK`.
4. بعد ظهور علامة النجاح الخضراء، اضغط على تشغيل الـ Workflow ثم حمّل ملف `seekdeep-debug-apk` من قسم **Artifacts**.

## ملاحظة الاستخدام
احصل على مفتاح API الخاص بك من [platform.deepseek.com](https://platform.deepseek.com) وأدخله داخل شاشة الإعدادات في التطبيق عند أول تشغيل.
