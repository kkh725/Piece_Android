package com.puzzle.network.source.configure

import android.util.Log
import com.google.firebase.remoteconfig.ConfigUpdate
import com.google.firebase.remoteconfig.ConfigUpdateListener
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.google.firebase.remoteconfig.FirebaseRemoteConfigValue
import com.google.firebase.remoteconfig.get
import com.google.firebase.remoteconfig.remoteConfigSettings
import com.puzzle.network.BuildConfig
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Singleton
class ConfigDataSource @Inject constructor(
    private val remoteConfig: FirebaseRemoteConfig,
    val json: Json,
) {

    init {
        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = if (BuildConfig.BUILD_TYPE == "release") REMOTE_CONFIG_REFRESH_RELEASE else REMOTE_CONFIG_REFRESH_DEBUG
        }
        remoteConfig.setConfigSettingsAsync(configSettings)
        remoteConfig.addOnConfigUpdateListener(object : ConfigUpdateListener {
            override fun onUpdate(configUpdate: ConfigUpdate) {
                remoteConfig.activate()
            }
            override fun onError(error: FirebaseRemoteConfigException) {
                Log.e("ConfigDataSource", "RemoteConfig Update Error: ${error.message}", error)
            }
        })
    }

    suspend inline fun <reified T> getReferenceType(key: String, defaultValue: T): T {
        return getReferenceType<T>(key) ?: defaultValue
    }

    suspend inline fun <reified T> getReferenceType(key: String): T? {
        return json.decodeFromString<T>(getString(key, ""))
    }

    suspend fun getString(key: String, defaultValue: String): String =
        getValue(key)?.asString() ?: defaultValue

    suspend fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        getValue(key)?.asBoolean() ?: defaultValue

    suspend fun getValue(key: String): FirebaseRemoteConfigValue? =
        suspendCancellableCoroutine { continuation ->
            remoteConfig.fetchAndActivate().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    continuation.resume(remoteConfig[key])
                } else {
                    task.exception?.let { continuation.resumeWithException(it) }
                        ?: continuation.resumeWithException(Exception("Unknown error occurred when use remoteConfig"))
                }
            }
        }

    companion object Key {
        const val FORCE_UPDATE = "force_update"
        const val MAINTENANCE_PERIOD = "maintenance_period"

        const val REMOTE_CONFIG_REFRESH_DEBUG = 0L
        const val REMOTE_CONFIG_REFRESH_RELEASE = 600L
        fun getKey(key: String): String = "${key}_AN_${BuildConfig.BUILD_TYPE}"
    }
}
