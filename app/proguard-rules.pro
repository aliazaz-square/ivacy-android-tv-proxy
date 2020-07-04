# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in /home/asad/Android/Sdk/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Add any project specific keep options here:

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}
-dontpreverify
-repackageclasses ''
-allowaccessmodification
-optimizations !code/simplification/arithmetic
-keepattributes *Annotation*
-ignorewarnings

-dontwarn java.lang.invoke.*
-dontwarn **$$Lambda$*

-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider

-keep public class * extends android.view.View {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
    public void set*(...);
}

-keepclasseswithmembers class * {
    public <init>(android.content.Context, android.util.AttributeSet);
}

-keepclasseswithmembers class * {
    public <init>(android.content.Context, android.util.AttributeSet, int);
}

-keepclassmembers class * implements android.os.Parcelable {
    static android.os.Parcelable$Creator CREATOR;
}

-keepclassmembers class **.R$* {
    public static <fields>;
}

-keep public class * extends android.support.v4.app.Fragment
-keep public class * extends android.app.Fragment

-keepnames class * implements java.io.Serializable

-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    !static !transient <fields>;
    !private <fields>;
    !private <methods>;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

-assumenosideeffects class android.util.Log {
    public static *** e(...);
    public static *** w(...);
    public static *** wtf(...);
    public static *** d(...);
    public static *** v(...);
}

-keepclasseswithmembernames class * {
    native <methods>;
}
-keepclassmembers class * {
    public void *ButtonClicked(android.view.View);
}

-keepclassmembers class * implements android.os.Parcelable {
static android.os.Parcelable$Creator CREATOR;
}

-dontwarn com.github.frankiesardo.**
-keep class com.github.frankiesardo.** { *; }
-keep interface com.github.frankiesardo.** { *; }

-dontwarn org.mockito.**
-keep class org.mockito.** { *; }
-keep interface org.mockito.** { *; }


-dontwarn fr.avianey.com.viewpagerindicator.**
-keep class fr.avianey.com.viewpagerindicator.** { *; }
-keep interface fr.avianey.com.viewpagerindicator.** { *; }

-dontwarn com.intuit.sdp.**
-keep class com.intuit.sdp.** { *; }
-keep interface com.intuit.sdp.** { *; }

-dontwarn com.intuit.ssp.**
-keep class com.intuit.ssp.** { *; }
-keep interface com.intuit.ssp.** { *; }

-dontwarn com.nineoldandroids.**
-keep class com.nineoldandroids.** { *; }
-keep interface com.nineoldandroids.** { *; }

-dontwarn com.github.rahatarmanahmed.**
-keep class com.github.rahatarmanahmed.** { *; }
-keep interface com.github.rahatarmanahmed.** { *; }

-dontwarn com.github.kenglxn.QRGen.**
-keep class com.github.kenglxn.QRGen.** { *; }
-keep interface com.github.kenglxn.QRGen.** { *; }

-dontwarn com.kenglxn.QRGen.**
-keep class com.kenglxn.QRGen.** { *; }
-keep interface com.kenglxn.QRGen.** { *; }

-dontwarn jp.wasabeef.**
-keep class jp.wasabeef.** { *; }
-keep interface jp.wasabeef.** { *; }

-dontwarn com.github.thunderrise.**
-keep class com.github.thunderrise.** { *; }
-keep interface com.github.thunderrise.** { *; }

-dontwarn com.thunderrise.**
-keep class com.thunderrise.** { *; }
-keep interface com.thunderrise.** { *; }

# Keep the BuildConfig
-keep class com.ivacy.BuildConfig { *; }

# Keep the support library
-keep class android.support.v4.** { *; }
-keep interface android.support.v4.** { *; }

-dontwarn com.jakewharton.picasso.**
-keep class com.jakewharton.picasso.** { *; }
-keep interface com.jakewharton.picasso.** { *; }

-dontwarn com.jakewharton.timber.**
-keep class com.jakewharton.timber.** { *; }
-keep interface com.jakewharton.timber.** { *; }

-dontwarn org.glassfish.**
-keep class org.glassfishr.** { *; }
-keep interface org.glassfish.** { *; }

-dontwarn com.jakewharton.rxbinding.**
-keep class com.jakewharton.rxbinding.** { *; }
-keep interface com.jakewharton.rxbinding.** { *; }

-dontwarn com.trello.**
-keep class com.trello.** { *; }
-keep interface com.trello.** { *; }

-dontwarn com.squareup.sqlbrite.**
-keep class com.squareup.sqlbrite.** { *; }
-keep interface com.squareup.sqlbrite.** { *; }

-dontwarn com.github.nitrico.fontbinder.**
-keep class com.github.nitrico.fontbinder.** { *; }
-keep interface com.github.nitrico.fontbinder.** { *; }

-dontwarn com.firebase.**
-keep class com.firebase.** { *; }
-keep interface com.firebase.** { *; }
-keep class org.apache.** { *; }
-keepnames class com.fasterxml.jackson.** { *; }
-keepnames class javax.servlet.** { *; }
-keepnames class org.ietf.jgss.** { *; }
-dontwarn org.w3c.dom.**
-dontwarn org.joda.time.**
-dontwarn org.shaded.apache.**
-dontwarn org.ietf.jgss.**

-dontwarn com.android.support.**
-keep class com.android.support.** { *; }
-keep interface com.android.support.** { *; }

-dontwarn com.android.vending.**
-keep class com.android.vending.** { *; }
-keep interface com.android.vending.** { *; }

-dontwarn java.util.**
-keep class java.util.** { *; }
-keep interface java.util.** { *; }

-dontwarn net.hockeyapp.android.**
-keep class net.hockeyapp.android.** { *; }
-keep interface net.hockeyapp.android.** { *; }

-dontwarn com.ivacy.data.retrofitResponses.**
-keep class com.ivacy.data.retrofitResponses.** { *; }
-keep interface com.ivacy.data.retrofitResponses.** { *; }

-dontwarn com.ivacy.data.models.**
-keep class com.ivacy.data.models.** { *; }
-keep interface com.ivacy.data.models.** { *; }

-dontwarn com.nispok.**
-keep class com.nispok.** { *; }
-keep interface com.nispok.** { *; }

-dontwarn com.android.support.constraint.**
-keep class com.android.support.constraint.** { *; }
-keep interface com.android.support.constraint.** { *; }

-dontwarn com.google.common.**
-keep class com.google.common.** { *; }
-keep interface com.google.common.** { *; }

-dontwarn com.google.android.gms.**
-keep class com.google.android.gms.** { *; }
-keep interface com.google.android.gms.** { *; }

-dontwarn com.google.errorprone.**
-keep class com.google.errorprone.** { *; }
-keep interface com.google.errorprone.** { *; }

-dontwarn okio.Okio.**
-keep class okio.Okio.** { *; }
-keep interface okio.Okio.** { *; }

-dontwarn java.nio.file.**
-keep class java.nio.file.** { *; }
-keep interface java.nio.file.** { *; }

-keep class javax.** { *; }
-keep class org.** { *; }
-keep class com.afollestad.** { *; }

-dontwarn org.icmp4j.**
-keep class org.icmp4j.** { *; }
-keep interface org.icmp4j.** { *; }

-dontwarn org.icmp4j.platform.linux.jna.**
-keep class org.icmp4j.platform.linux.jna.** { *; }
-keep interface org.icmp4j.platform.linux.jna.** { *; }

-dontwarn org.icmp4j.platform.unix.jna.**
-keep class org.icmp4j.platform.unix.jna.** { *; }
-keep interface org.icmp4j.platform.unix.jna.** { *; }

-dontwarn org.icmp4j.platform.windows.jna.**
-keep class org.icmp4j.platform.windows.jna.** { *; }
-keep interface org.icmp4j.platform.windows.jna.** { *; }

-dontwarn com.sun.jna.**
-keep class com.sun.jna.** { *; }
-keep interface com.sun.jna.** { *; }

-dontwarn com.nostra13.universalimageloader.**
-keep class com.nostra13.universalimageloader.** { *; }
-keep interface com.nostra13.universalimageloader.** { *; }

-keepnames public class * extends io.realm.RealmObject

-dontwarn com.datalayermodule.**
-keep class com.datalayermodule.** { *; }
-keep interface com.datalayermodule.** { *; }

-dontwarn com.purevpn.**
-keep class com.purevpn.** { *; }
-keep interface com.purevpn.** { *; }


-keepattributes EnclosingMethod
-keepattributes InnerClasses

-keep public class org.jsoup.** {
    public *;
}

-keep public enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

-keeppackagenames org.jsoup.nodes


-dontwarn com.squareup.moshi.**
-keep class com.squareup.moshi.** { *; }
-keepclassmembers class com.squareup.moshi.** {*;}
-keep interface com.squareup.moshi.** { *; }

-dontwarn rx.**
-keep class rx.** { *; }
-keepclassmembers class rx.** {*;}
-keep interface rx.** { *; }

-dontwarn dagger.internal.**
-keep class dagger.internal.** { *; }
-keepclassmembers class dagger.internal.** {*;}
-keep interface dagger.internal.** { *; }

-dontwarn com.google.gson.**
-keep class com.google.gson.** { *; }
-keepclassmembers class com.google.gson.** {*;}
-keep interface com.google.gson.** { *; }


-dontwarn com.google.gson.**
-keep class com.google.gson.** { *; }
-keepclassmembers class com.google.gson.** {*;}
-keep interface com.google.gson.** { *; }


# Keep the support library
-keep class android.support.v4.** { *; }
-keep interface android.support.v4.** { *; }

-dontwarn com.firebase.**
-keep class com.firebase.** { *; }
-keep interface com.firebase.** { *; }
-keep class org.apache.** { *; }
-keepnames class com.fasterxml.jackson.** { *; }
-keepnames class javax.servlet.** { *; }
-keepnames class org.ietf.jgss.** { *; }
-dontwarn org.w3c.dom.**
-dontwarn org.joda.time.**
-dontwarn org.shaded.apache.**
-dontwarn org.ietf.jgss.**

-dontwarn com.android.support.**
-keep class com.android.support.** { *; }
-keep interface com.android.support.** { *; }

-keep class com.squareup.picasso.** { *; }
#-dontwarn com.squareup.picasso.**

-dontwarn com.google.firebase.**
-keep class com.google.firebase.** { *; }
-keep interface com.google.firebase.** { *; }

-dontwarn org.xmlpull.**
-dontwarn com.android.support.constraint.**
-keep class com.android.support.constraint.** { *; }
-keep interface com.android.support.constraint.** { *; }

-dontwarn com.google.common.**
-keep class com.google.common.** { *; }
-keep interface com.google.common.** { *; }

-dontwarn com.google.android.gms.**
-keep class com.google.android.gms.** { *; }
-keep interface com.google.android.gms.** { *; }

-dontwarn com.google.errorprone.**
-keep class com.google.errorprone.** { *; }
-keep interface com.google.errorprone.** { *; }

-dontwarn okio.Okio.**
-keep class okio.Okio.** { *; }
-keep interface okio.Okio.** { *; }

-dontwarn java.nio.file.**
-keep class java.nio.file.** { *; }
-keep interface java.nio.file.** { *; }

-keep class javax.** { *; }
-keep class org.** { *; }
-keep class com.afollestad.** { *; }



-dontwarn com.viewpagerindicator.**
-keep class com.viewpagerindicator.** {*;}
-keep interface com.viewpagerindicator.** { *; }
-dontwarn com.google.errorprone.annotations.**
-keep class com.google.errorprone.annotations.** { *; }
-keep interface com.google.errorprone.annotations.** { *; }




-keepattributes EnclosingMethod
-keepattributes InnerClasses

-keep public class org.jsoup.** {
    public *;
}

-keep public enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

-keeppackagenames org.jsoup.nodes


-dontwarn afu.org.checkerframework.**
-dontwarn org.checkerframework.**

-dontwarn kotlin.**
-keep class kotlin.** { *; }
-keep interface kotlin.** { *; }


-dontwarn com.android.**
-keep class com.android.** { *; }
-keep interface com.android.** { *; }

-dontwarn org.jetbrains.annotations.**
-keep class kotlin.Metadata { *; }


-ignorewarnings
-dontwarn rx.**

-dontwarn okio.**

-dontwarn com.squareup.okhttp.**
-keep class com.squareup.okhttp.** { *; }
-keep interface com.squareup.okhttp.** { *; }

-dontwarn retrofit.**
-dontwarn retrofit.appengine.UrlFetchClient
-keep class retrofit.** { *; }
-keepclasseswithmembers class * {
    @retrofit.http.* <methods>;
}

-keepattributes Signature
-keepattributes *Annotation*

-keep public class kotlin.reflect.jvm.internal.impl.builtins.* { public *; }

-assumenosideeffects class kotlin.jvm.internal.Intrinsics {
    static void checkParameterIsNotNull(java.lang.Object, java.lang.String);
}

-keep class com.purevpn.** { *; }
-keep class com.purevpn.proxy.** { *; }
-keep class net.ripe.** {*;}

-keep class lantern.** {*;}
-keep class go.** {*;}
