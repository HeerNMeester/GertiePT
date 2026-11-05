# Keep App Models
-keepclassmembers class com.scoutingnvf.gertiept.model.** {
    <fields>;
    <methods>;
    public <init>();
}
-keep class com.scoutingnvf.gertiept.model.** { *; }

# Keep Reflection
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
