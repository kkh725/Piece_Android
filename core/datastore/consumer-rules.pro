# DataStore Proto - generated message 유지
-keep class ** extends com.google.protobuf.GeneratedMessageLite { *; }
-keepclassmembers class ** extends com.google.protobuf.GeneratedMessageLite {
    <fields>;
    <methods>;
}

# Proto enum 유지
-keep class ** extends com.google.protobuf.Internal$EnumLite { *; }

# Protobuf runtime 유지
-keep class com.google.protobuf.** { *; }