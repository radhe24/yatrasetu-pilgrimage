package com.yatrasetu.app.di

import android.content.Context
import com.yatrasetu.app.config.AppConfig
import com.yatrasetu.app.data.local.PreferencesManager
import com.yatrasetu.app.data.remote.TripPlannerApi
import com.yatrasetu.app.data.repository.AiPlannerRepository
import com.yatrasetu.app.data.repository.AuthRepository
import com.yatrasetu.app.data.repository.BookingRepository
import com.yatrasetu.app.data.repository.CartRepository
import com.yatrasetu.app.data.repository.CatalogRepository
import com.yatrasetu.app.data.repository.CommunityRepository
import com.yatrasetu.app.data.seed.FirestoreSeeder

class AppContainer(context: Context) {
    init {
        AppConfig.ensureFirestorePersistence()
    }

    val preferencesManager = PreferencesManager(context.applicationContext)
    val firestoreSeeder = FirestoreSeeder()
    val authRepository = AuthRepository(preferencesManager)
    val catalogRepository = CatalogRepository()
    val bookingRepository = BookingRepository()
    val cartRepository = CartRepository(preferencesManager)
    val communityRepository = CommunityRepository(preferencesManager)
    val tripPlannerApi: TripPlannerApi = TripPlannerApi.create()
    val aiPlannerRepository = AiPlannerRepository(
        tripPlannerApi = tripPlannerApi,
        preferencesManager = preferencesManager,
        bookingRepository = bookingRepository
    )
}
