package com.yatrasetu.app.config

import com.google.firebase.Firebase
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.firestoreSettings

object AppConfig {
    const val BASE_URL = "https://88yhba6bgl.execute-api.ap-southeast-2.amazonaws.com/default/"
    const val FULL_ENDPOINT_URL = "${BASE_URL}piligrim"
    const val HTTP_TIMEOUT_SECONDS = 20L

    @Volatile
    private var firestoreConfigured = false

    fun ensureFirestorePersistence() {
        if (firestoreConfigured) return
        synchronized(this) {
            if (firestoreConfigured) return
            runCatching {
                val db = Firebase.firestore
                db.firestoreSettings = firestoreSettings {
                    setLocalCacheSettings(
                        PersistentCacheSettings.newBuilder()
                            .setSizeBytes(100L * 1024L * 1024L)
                            .build()
                    )
                }
            }
            firestoreConfigured = true
        }
    }
}
