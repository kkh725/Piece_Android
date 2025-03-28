-keepattributes SourceFile,LineNumberTable
-keepattributes Signature, InnerClasses, EnclosingMethod, KotlinMetadata
-keepattributes AnnotationDefault, *Annotation*

-keepclassmembers class android.content.Intent {
    public java.lang.String getStringExtra(java.lang.String);
}

## 파이어베이스
-keep class com.google.android.gms.** { *; }
-keep class com.google.firebase.** { *; }

## 카카오
-keep class com.kakao.sdk.**.model.* { <fields>; }

## DTO를 이용해서 Enum 매핑되는 클래스 난독화 방지
-keep enum com.puzzle.domain.model.auth.OAuthProvider { *; }
-keep enum com.puzzle.domain.model.error.HttpResponseStatus { *; }
-keep enum com.puzzle.domain.model.match.MatchStatus { *; }
-keep enum com.puzzle.domain.model.notification.NotificationType { *; }
-keep enum com.puzzle.domain.model.profile.ContactType { *; }
-keep enum com.puzzle.domain.model.user.ProfileStatus { *; }
-keep enum com.puzzle.domain.model.user.UserRole { *; }
-keep class com.puzzle.domain.model.profile.MyProfileBasic { *; }
