package com.puzzle.domain.model.auth

enum class OAuthProvider(val apiValue: String) {
    GOOGLE("google"),
    KAKAO("kakao");

    companion object {
        fun create(code: String?): OAuthProvider? {
            return OAuthProvider.entries.firstOrNull { it.apiValue == code }
        }
    }
}
