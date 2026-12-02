# Keep Room entities & Hilt generated classes
-keepattributes *Annotation*
-keepclassmembers class * {
    @javax.inject.* <init>(...);
}
