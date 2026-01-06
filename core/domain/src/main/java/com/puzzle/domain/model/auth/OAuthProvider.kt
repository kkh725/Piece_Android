package com.puzzle.domain.model.auth

enum class OAuthProvider(val apiValue: String, val displayName: String) {
    GOOGLE("google", "구글"),
    KAKAO("kakao", "카카오"),
    APPLE("apple", "애플"),
    UNKNOWN("unknown", "알 수 없음");

    companion object {
        private val map = entries.associateBy(OAuthProvider::apiValue)

        fun create(code: String?): OAuthProvider? {
            return code
                ?.lowercase()
                ?.let { map[it] }
        }
    }
}
