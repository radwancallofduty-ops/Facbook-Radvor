# رفع RADVOR Glass إلى GitHub وبناء APK تلقائياً

## 1) إنشاء مستودع GitHub
1. افتح https://github.com/new وسجّل الدخول.
2. اكتب اسم المستودع: `RADVOR-GLASS`.
3. اختر Public أو Private حسب رغبتك.
4. لا تفعّل إنشاء README أو `.gitignore` أو License لأن المشروع يحتوي عليها.
5. اضغط **Create repository**.

## 2) رفع ملفات المشروع
1. فك ضغط `RadvorGlass_GitHub_Ready.zip` على جهازك.
2. افتح المستودع الجديد في GitHub.
3. اختر **Add file → Upload files**.
4. افتح مجلد `RadvorGlass` المحلي، وحدد كل الملفات والمجلدات الموجودة داخله، بما فيها المجلد المخفي `.github`.
5. اسحبها إلى صفحة الرفع. تأكد أن `app`, `gradle`, `.github`, `build.gradle.kts` و`settings.gradle.kts` تظهر في جذر المستودع مباشرة، وليس داخل مجلد متداخل إضافي.
6. اكتب رسالة مثل `Prepare RADVOR Glass for cloud build` ثم اضغط **Commit changes**.

## 3) تنزيل APK بعد البناء
- افتح تبويب **Actions** في المستودع.
- اختر سير العمل **Android APK**.
- انتظر حتى تنتهي مهمة **Build debug APK** بنجاح (علامة خضراء).
- افتح نتيجة التشغيل، وانزل إلى **Artifacts**.
- نزّل `RADVOR-GLASS-debug-apk` وفك ضغطه؛ ستجد ملف APK داخله.

يعمل سير البناء عند كل Push إلى `main` أو `master`، وعند طلب Pull Request، ويمكن تشغيله يدوياً من Actions → Android APK → Run workflow.

## ملاحظات
- لا تحتاج إلى رفع مجلد `.gradle` أو `build` أو `local.properties`؛ هذه ملفات محلية ومستبعدة في `.gitignore`.
- أضفنا GitHub Actions workflow ليستخدم JDK 17 وGradle 8.7 وAndroid SDK 35 ويبني `assembleDebug` ثم يرفق APK كـ Artifact.
- لا يتطلب البناء على GitHub وجود `gradle-wrapper.jar` في هذا الإصدار، لأن سير العمل يثبت Gradle 8.7 مباشرة. ويمكن لاحقاً إضافة Gradle Wrapper القياسي من Android Studio أو من جهاز مثبت عليه Gradle.
- هذا إعداد CI للبناء، وليس شهادة بأن التطبيق اجتاز البناء أو الاختبار بعد. يجب التأكد من ظهور تشغيل أخضر في GitHub Actions.
