package com.yatrasetu.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yatrasetu.app.config.AppConfig
import com.yatrasetu.app.data.local.AppUiSettings
import com.yatrasetu.app.data.local.PreferencesManager
import com.yatrasetu.app.data.repository.AuthRepository
import com.yatrasetu.app.data.repository.BookingRepository
import com.yatrasetu.app.data.repository.CatalogRepository
import com.yatrasetu.app.data.repository.CommunityRepository
import com.yatrasetu.app.data.seed.FirestoreSeeder
import com.yatrasetu.app.domain.model.AppLanguage
import com.yatrasetu.app.domain.model.CoTraveler
import com.yatrasetu.app.domain.model.LiveCrowd
import com.yatrasetu.app.domain.model.Temple
import com.yatrasetu.app.domain.model.TripRecord
import com.yatrasetu.app.domain.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val userProfile: UserProfile = UserProfile(),
    val uiSettings: AppUiSettings = AppUiSettings(),
    val language: AppLanguage = AppLanguage.ENGLISH,
    val lambdaEndpointUrl: String = AppConfig.FULL_ENDPOINT_URL,
    val temples: List<Temple> = emptyList(),
    val liveCrowdMap: Map<String, LiveCrowd> = emptyMap(),
    val savedTrips: List<TripRecord> = emptyList(),
    val isBusy: Boolean = false,
    val feedbackMessage: String? = null
)

class ProfileViewModel(
    private val uid: String,
    private val authRepository: AuthRepository,
    catalogRepository: CatalogRepository,
    bookingRepository: BookingRepository,
    private val communityRepository: CommunityRepository,
    private val firestoreSeeder: FirestoreSeeder,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val isBusy = MutableStateFlow(false)
    private val feedbackMessage = MutableStateFlow<String?>(null)
    private val catalogRepo = catalogRepository

    private val settingsFlow = combine(
        preferencesManager.appUiSettings,
        preferencesManager.languageCode,
        preferencesManager.lambdaEndpointUrl
    ) { ui, langCode, lambdaUrl ->
        Triple(ui, AppLanguage.fromCode(langCode), lambdaUrl)
    }

    val uiState: StateFlow<ProfileUiState> = combine(
        authRepository.observeUserProfile(uid),
        settingsFlow,
        combine(
            catalogRepository.observeTemples(),
            catalogRepository.observeLiveCrowdMap(),
            bookingRepository.observeUserTrips(uid)
        ) { t, c, trips -> Triple(t, c, trips) },
        combine(isBusy, feedbackMessage) { b, m -> b to m }
    ) { profile, (uiSettings, lang, lambdaUrl), (temples, crowdMap, trips), (busy, msg) ->
        ProfileUiState(
            userProfile = profile,
            uiSettings = uiSettings,
            language = lang,
            lambdaEndpointUrl = lambdaUrl,
            temples = temples,
            liveCrowdMap = crowdMap,
            savedTrips = trips,
            isBusy = busy,
            feedbackMessage = msg
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setDarkMode(enabled) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setNotificationsEnabled(enabled) }
    }

    fun setAccessibilityLargeText(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setAccessibilityLargeText(enabled) }
    }

    fun setIncognitoMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setIncognitoMode(enabled)
            feedbackMessage.value = if (enabled) {
                "Incognito Identity Shield ON — your identity is hidden in presence & help logs."
            } else {
                "Incognito Identity Shield OFF."
            }
        }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch {
            preferencesManager.setLanguage(lang.code)
            authRepository.updateLanguageInCloud(uid, lang.code)
            feedbackMessage.value = "Language set to ${lang.nativeLabel}."
        }
    }

    fun updateUserRole(role: String) {
        val normalized = com.yatrasetu.app.domain.model.RolePermissions.normalizeRole(role)
        viewModelScope.launch {
            authRepository.updateUserRole(uid, normalized).fold(
                onSuccess = { feedbackMessage.value = "Active RBAC role set to $normalized." },
                onFailure = { feedbackMessage.value = it.localizedMessage }
            )
        }
    }

    fun updatePersonalInfo(
        name: String,
        email: String,
        phoneNumber: String,
        age: Int,
        emergencyContact: String,
        homeStation: String
    ) {
        viewModelScope.launch {
            authRepository.updateProfileDetails(
                uid = uid,
                name = name,
                email = email,
                phoneNumber = phoneNumber,
                age = age,
                emergencyContact = emergencyContact,
                homeStation = homeStation
            ).fold(
                onSuccess = { feedbackMessage.value = "Profile saved to Cloud Firestore." },
                onFailure = { feedbackMessage.value = it.localizedMessage }
            )
        }
    }

    fun updateVerifiedId(label: String) {
        if (label.isBlank()) return
        viewModelScope.launch {
            preferencesManager.setVerifiedIdLabel(label)
            feedbackMessage.value = "Verified ID updated."
        }
    }

    fun addCoTraveler(name: String, age: Int) {
        if (name.isBlank()) return
        val current = uiState.value.userProfile.coTravelers
        val updated = current + CoTraveler(name = name.trim(), age = age, isSenior = age >= 60)
        viewModelScope.launch {
            authRepository.updateCoTravelers(uid, updated).fold(
                onSuccess = { feedbackMessage.value = "Added ${name.trim()} to co-travelers." },
                onFailure = { feedbackMessage.value = it.localizedMessage }
            )
        }
    }

    fun removeCoTraveler(index: Int) {
        val current = uiState.value.userProfile.coTravelers
        if (index !in current.indices) return
        val updated = current.filterIndexed { idx, _ -> idx != index }
        viewModelScope.launch {
            authRepository.updateCoTravelers(uid, updated)
        }
    }

    fun saveLambdaEndpointUrl(url: String) {
        viewModelScope.launch {
            preferencesManager.setLambdaEndpointUrl(url)
            feedbackMessage.value = "Updated AWS Lambda endpoint URL."
        }
    }

    fun resetLambdaEndpointUrl() {
        viewModelScope.launch {
            preferencesManager.setLambdaEndpointUrl("")
            feedbackMessage.value = "Reset endpoint to default AWS Lambda URL."
        }
    }

    fun seedOrResetFirestore() {
        if (isBusy.value) return
        viewModelScope.launch {
            isBusy.value = true
            firestoreSeeder.seedAll().fold(
                onSuccess = { count ->
                    feedbackMessage.value = "Synced $count Firestore catalog, guides, posts & crowd docs."
                },
                onFailure = { err ->
                    feedbackMessage.value = err.localizedMessage ?: "Firestore seed failed."
                }
            )
            isBusy.value = false
        }
    }

    fun simulateCrowd(temple: Temple, targetStatus: String) {
        viewModelScope.launch {
            catalogRepo.simulateCrowdUpdate(temple.id, temple.capacity, targetStatus).fold(
                onSuccess = {
                    feedbackMessage.value = "Updated ${temple.city} live_crowd to $targetStatus."
                },
                onFailure = { err ->
                    feedbackMessage.value = err.localizedMessage ?: "Crowd update failed."
                }
            )
        }
    }

    fun sendFeedback(message: String) {
        if (message.isBlank()) return
        viewModelScope.launch {
            val author = uiState.value.userProfile.name.ifBlank { "Pilgrim" }
            communityRepository.submitFeedback(uid, author, message)
            feedbackMessage.value = "Thank you! Your feedback has been recorded."
        }
    }

    fun clearFeedback() {
        feedbackMessage.value = null
    }

    class Factory(
        private val uid: String,
        private val authRepository: AuthRepository,
        private val catalogRepository: CatalogRepository,
        private val bookingRepository: BookingRepository,
        private val communityRepository: CommunityRepository,
        private val firestoreSeeder: FirestoreSeeder,
        private val preferencesManager: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProfileViewModel(
                uid,
                authRepository,
                catalogRepository,
                bookingRepository,
                communityRepository,
                firestoreSeeder,
                preferencesManager
            ) as T
        }
    }
}
