# Preserve backup models and Kotlinx serialization metadata under R8 minification
-keepattributes *Annotation*,InnerClasses,Signature
-keep,includedescriptorclasses class com.pocketos.app.core.backup.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <init>(...);
}
