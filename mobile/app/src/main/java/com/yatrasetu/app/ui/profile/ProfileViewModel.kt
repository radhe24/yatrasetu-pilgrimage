package com.yatrasetu.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yatrasetu.app.config.AppConfig
import com.yatrasetu.app.data.local.PreferencesManager
import com.yatrasetu.app.data.repository.AuthRepository
import com.yatrasetu.app.data.repository.CatalogRepository
import com.yatrasetu.app.data.seed.FirestoreSeeder
import com.yatrasetu.app.domain.model.CoTraveler
import com.yatrasetu.app.domain.model.LiveCrowd
import com.yatrasetu.app.domain.model.Temple
import com.yatrasetu.app.domain.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val userProfile: UserProfile = UserProfile(),
    val lambdaEndpointUrl: String = AppConfig.FULL_ENDPOINT_URL,
    val temples: List<Temple> = emptyList(),
    val liveCrowdMap: Map<String, LiveCrowd> = emptyMap(),
    val isBusy: Boolean = false,
    val feedbackMessage: String? = null
)

class ProfileViewModel(
    private val uid: String,
    private val authRepository: AuthRepository,
    private val catalogRepository: CatalogRepository,
    private val firestoreSeeder: FirestoreSeeder,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val isBusy = MutableStateFlow(false)
    private val feedbackMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ProfileUiState> = combine(
        authRepository.observeUserProfile(uid),
        preferencesManager.lambdaEndpointUrl,
        catalogRepository.observeTemples(),
        catalogRepository.observeLiveCrowdMap(),
        combine(isBusy, feedbackMessage) { b, m -> b to m }
    ) { profile, lambdaUrl, temples, crowdMap, (busy, msg) ->
        ProfileUiState(
            userProfile = profile,
            lambdaEndpointUrl = lambdaUrl,
            temples = temples,
            liveCrowdMap = crowdMap,
            isBusy = busy,
            feedbackMessage = msg
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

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
                    feedbackMessage.value = "Seeded $count Firestore catalog & crowd documents."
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
            catalogRepository.simulateCrowdUpdate(temple.id, temple.capacity, targetStatus).fold(
                onSuccess = {
                    feedbackMessage.value = "Updated ${temple.city} live_crowd to $targetStatus."
                },
                onFailure = { err ->
                    feedbackMessage.value = err.localizedMessage ?: "Crowd update failed."
                }
            )
        }
    }

    fun clearFeedback() {
        feedbackMessage.value = null
    }

    class Factory(
        private val uid: String,
        private val authRepository: AuthRepository,
        private val catalogRepository: CatalogRepository,
        private val firestoreSeeder: FirestoreSeeder,
        private val preferencesManager: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProfileViewModel(
                uid,
                authRepository,
                catalogRepository,
                firestoreSeeder,
                preferencesManager
            ) as T
        }
    }
}
