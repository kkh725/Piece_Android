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

# ConfigDataSource.Key 객체의 난독화 방지
-keep class com.puzzle.network.source.configure.ConfigDataSource$Key { *; }

# DTO 난독화 방지
-keep class com.puzzle.network.model.** { *; }
-keep class com.puzzle.network.model.ApiResponse { *; }
-keep class com.puzzle.network.model.ApiErrorResponse { *; }
-keep class com.puzzle.network.model.ErrorResponse { *; }

# Retrofit에서 사용하는 클래스들 보호
-keep class retrofit2.** { *; }

# Retrofit은 제네릭 파라미터에 대해 리플렉션을 수행합니다.
# Signature를 사용하려면 InnerClasses가 필요하며, InnerClasses를 사용하려면 EnclosingMethod가 필요합니다.
-keepattributes Signature, InnerClasses, EnclosingMethod

# 어노테이션 기본 값을 유지합니다 (예: retrofit2.http.Field.encoded).
-keepattributes AnnotationDefault

# 최적화 시 서비스 메서드 파라미터를 유지합니다.
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# R8 풀 모드에서는 Retrofit 인터페이스의 서브타입을 찾지 못합니다.
# 이들은 Proxy를 통해 생성되므로 모든 잠재적 값을 null로 대체합니다.
# 인터페이스를 명시적으로 유지하면 이 문제를 방지할 수 있습니다.
-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface <1>

# 상속받은 서비스들을 유지합니다.
-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface * extends <1>

# R8 풀 모드에서는 유지되지 않는 클래스들의 제네릭 서명이 제거됩니다.
# Suspend 함수들은 타입 인자가 사용되는 Continuation으로 래핑됩니다.
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

# R8 풀 모드에서는 유지되지 않는 경우 반환 타입의 제네릭 서명을 제거합니다.
-if interface * { @retrofit2.http.* public *** *(...); }
-keep,allowoptimization,allowshrinking,allowobfuscation class <3>

# R8 풀 모드에서는 유지되지 않는 클래스들의 제네릭 서명이 제거됩니다.
-keep,allowobfuscation,allowshrinking class retrofit2.Response

-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
