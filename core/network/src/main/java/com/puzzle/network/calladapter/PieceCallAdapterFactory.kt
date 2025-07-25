package com.puzzle.network.calladapter

import com.puzzle.domain.model.error.HttpResponseException
import com.puzzle.domain.model.error.HttpResponseStatus
import com.puzzle.domain.model.error.PieceErrorCode
import com.puzzle.network.model.ApiErrorResponse
import com.puzzle.network.model.ApiResponse
import com.puzzle.network.model.unwrapData
import kotlinx.serialization.json.Json
import okhttp3.Request
import okio.Timeout
import retrofit2.Call
import retrofit2.CallAdapter
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type
import javax.inject.Inject

class PieceCallAdapterFactory @Inject constructor(
    private val json: Json,
) : CallAdapter.Factory() {
    override fun get(
        returnType: Type,
        annotations: Array<Annotation>,
        retrofit: Retrofit
    ): CallAdapter<*, *>? {
        if (getRawType(returnType) != Call::class.java) return null

        val callType = returnType as ParameterizedType
        val innerType = getParameterUpperBound(0, callType)

        if (getRawType(innerType) != ApiResponse::class.java) return null
        return PieceCallAdapter(innerType, json)
    }
}

private class PieceCallAdapter(
    private val resultType: Type,
    private val json: Json,
) : CallAdapter<Any, Call<Any>> {
    override fun responseType(): Type = resultType
    override fun adapt(call: Call<Any>): Call<Any> = PieceCall(call, json)
}

private class PieceCall<T : Any>(
    private val delegate: Call<T>,
    private val json: Json,
) : Call<T> {
    override fun enqueue(callback: Callback<T>) {
        delegate.enqueue(object : Callback<T> {
            override fun onResponse(call: Call<T>, response: Response<T>) {
                if (response.isSuccessful) {
                    // 성공 시: ApiResponse<T> 그대로 넘김
                    callback.onResponse(this@PieceCall, response)
                } else {
                    // 실패 시: errorBody를 ApiErrorResponse로 디코딩
                    val errorBody = response.errorBody()?.string()
                    val errorResponse = try {
                        json.decodeFromString(ApiErrorResponse.serializer(), errorBody ?: "")
                    } catch (e: Exception) {
                        null
                    }

                    val exception = HttpResponseException(
                        status = HttpResponseStatus.create(response.code()),
                        errorCode = PieceErrorCode.create(errorResponse?.code),
                        msg = errorResponse?.errors?.firstOrNull()?.message
                            ?: errorResponse?.message
                            ?: "일시적인 서버 에러입니다. 계속해서 반복될 경우 문의 바랍니다."
                    )

                    callback.onFailure(this@PieceCall, exception)
                }
            }

            override fun onFailure(call: Call<T>, t: Throwable) {
                callback.onFailure(this@PieceCall, t)
            }
        })
    }

    override fun clone(): Call<T> = PieceCall(delegate.clone(), json)
    override fun execute(): Response<T> =
        throw UnsupportedOperationException("execute not supported")

    override fun isExecuted(): Boolean = delegate.isExecuted
    override fun isCanceled(): Boolean = delegate.isCanceled
    override fun request(): Request = delegate.request()
    override fun timeout(): Timeout = delegate.timeout()
    override fun cancel() = delegate.cancel()
}
