# 모든 Route 관련 클래스 보호 (sealed 클래스 및 data object 포함)
-keep class com.puzzle.navigation.** { *; }


 -if @kotlinx.serialization.Serializable class **
 -keep, allowshrinking, allowoptimization, allowobfuscation class <1>


# Rule to save INSTANCE field and serializer function for Kotlin serializable objects.
#
# R8 full mode works differently if the instance is not explicitly accessed in the code.
#
# see https://github.com/Kotlin/kotlinx.serialization/issues/2861
# see https://issuetracker.google.com/issues/379996140

# com.puzzle.navigation 패키지 내의 모든 클래스 이름을 유지합니다.
-keep class com.puzzle.navigation.** { *; }
