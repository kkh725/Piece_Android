# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

-keepclassmembers class android.content.Intent {
    public java.lang.String getStringExtra(java.lang.String);
}

# 모든 Route 관련 클래스 보호 (sealed 클래스 및 data object 포함)
-keep class com.puzzle.navigation.** { *; }
