# Keep Kotlinx Serialization metadata & serializers
-keepattributes *Annotation*, InnerClasses, Signature
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class * extends kotlinx.serialization.KSerializer {
    public ** INSTANCE;
}
-keepclassmembers class com.aether.os.core.model.** {
    *;
}

# Keep exported Android components
-keep public class com.aether.os.app.provider.AetherThemeProvider
-keep public class com.aether.os.feature.notifications.AetherNotificationListenerService
-keep public class com.aether.os.app.LockPreviewActivity
-keep public class com.aether.os.app.MainActivity
