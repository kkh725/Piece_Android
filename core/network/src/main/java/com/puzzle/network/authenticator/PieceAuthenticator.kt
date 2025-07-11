package com.puzzle.network.authenticator

import android.util.Log
import com.puzzle.domain.model.error.HttpResponseStatus
import com.puzzle.network.api.PieceApi
import com.puzzle.network.interceptor.TokenManager
import com.puzzle.network.model.token.RefreshTokenRequest
import com.puzzle.network.model.unwrapData
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Provider

class PieceAuthenticator @Inject constructor(
    private val tokenManager: TokenManager,
    private val pieceApi: Provider<PieceApi>,
) : Authenticator {
    private val lock = Mutex()

    override fun authenticate(route: Route?, response: Response): Request? {
        val originRequest = response.request

        // 토큰이 헤더에 달리지 않은 API 호출은 그냥 반환
        if (originRequest.header("Authorization").isNullOrEmpty() &&
            "token" !in originRequest.url.queryParameterNames
        ) {
            return null
        }

        if (originRequest.url.encodedPath.contains("/api/login/token/refresh")) {
            runBlocking {
                tokenManager.setAccessToken("")
                tokenManager.setRefreshToken("")
            }
            return null
        }

        // 3번 이상 재호출 했을 경우 에러 반환
        val retryCount = originRequest.header(RETRY_HEADER)?.toIntOrNull() ?: 0
        if (retryCount >= MAX_RETRY_COUNT) {
            return null
        }

        // 401 에러가 아닐 경우 에러 반환
        if (response.code != HttpResponseStatus.Unauthorized.code) {
            return null
        }

        val token = try {
            runBlocking {
                lock.withLock {
                    val result = pieceApi.get()
                        .refreshToken(RefreshTokenRequest(tokenManager.getRefreshToken()))
                    result
                }
            }
        } catch (e: Exception) {
            return null
        }.unwrapData()

        runBlocking {
            val job = launch { tokenManager.setRefreshToken(token.refreshToken) }
            tokenManager.setAccessToken(token.accessToken)
            job.join()
        }

        val newRequest = response.request
            .newBuilder()
            .header("Authorization", "Bearer ${token.accessToken}")
            .header(RETRY_HEADER, (retryCount + 1).toString())
            .build()

        return newRequest
    }

    companion object {
        private const val MAX_RETRY_COUNT = 3
        private const val RETRY_HEADER = "Retry-Count"
    }
}
