# The notebook model is serialised with kotlinx.serialization. R8 must keep the
# generated serialisers and the companion objects that expose them, otherwise a
# release build saves fine and then fails to read its own data back.
-keepattributes *Annotation*, InnerClasses, Signature, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations

-keepclassmembers class com.noted.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.noted.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.noted.app.**$$serializer {
    *;
}

# kotlinx.serialization internals used reflectively by the generated code.
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-dontwarn kotlinx.serialization.**

# Compose, AndroidX and DataStore ship their own consumer rules; these only
# silence optional-dependency warnings that would otherwise stop the build.
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
