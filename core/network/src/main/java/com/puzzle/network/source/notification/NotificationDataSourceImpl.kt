package com.puzzle.network.source.notification

import com.google.firebase.messaging.FirebaseMessaging
import com.puzzle.network.api.PieceApi
import com.puzzle.network.model.notification.GetNotificationResponse
import com.puzzle.network.model.notification.PostDeviceTokenRequest
import com.puzzle.network.model.unwrapData
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class NotificationDataSourceImpl @Inject constructor(
    private val pieceApi: PieceApi,
    private val firebaseMessaging: FirebaseMessaging,
) : NotificationDataSource {
    override suspend fun updateDeviceToken(token: String) =
        pieceApi.postDeviceToken(PostDeviceTokenRequest(token)).unwrapData()

    override suspend fun postDeviceToken() {
        val deviceToken = getDeviceToken()
        return pieceApi.postDeviceToken(PostDeviceTokenRequest(deviceToken)).unwrapData()
    }

    private suspend fun getDeviceToken(): String = suspendCancellableCoroutine { continuation ->
        firebaseMessaging.token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                continuation.resume(task.result)
            } else {
                task.exception?.let { exception ->
                    continuation.resumeWithException(exception)
                } ?: continuation.resumeWithException(
                    Exception("Unknown error occurred while fetching FCM token")
                )
            }
        }
    }

    override suspend fun getNotifications(cursor: Int?): List<GetNotificationResponse> =
        pieceApi.getNotifications(cursor).unwrapData()

    override suspend fun getNotificationCount(): Int = pieceApi.getNotificationsCount().unwrapData()

    override suspend fun readNotification(id: Int): Unit =
        pieceApi.readNotification(id).unwrapData()
}
