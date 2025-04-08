package com.puzzle.domain.model.auth

enum class OAuthProvider(val apiValue: String, val displayName: String) {
    GOOGLE("google", "구글"),
    KAKAO("kakao", "카카오");

    companion object {
        fun create(code: String?): OAuthProvider? {
            return OAuthProvider.entries.firstOrNull { it.apiValue == code }
        }
    }
}
