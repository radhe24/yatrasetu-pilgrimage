package com.yatrasetu.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yatrasetu.app.data.repository.AuthRepository
import com.yatrasetu.app.data.repository.UserSession
import com.yatrasetu.app.domain.model.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isSignUpMode: Boolean = false,
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val homeStation: String = "Visakhapatnam (VSKP)",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val userSession: StateFlow<UserSession?> = authRepository.userSession
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val selectedLanguage: StateFlow<AppLanguage> = authRepository.selectedLanguageCode
        .map { AppLanguage.fromCode(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppLanguage.ENGLISH)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun selectLanguage(language: AppLanguage) {
        viewModelScope.launch {
            authRepository.setLanguage(language.code)
        }
    }

    fun setSignUpMode(signUp: Boolean) {
        _uiState.update { it.copy(isSignUpMode = signUp, errorMessage = null) }
    }

    fun onFullNameChange(value: String) {
        _uiState.update { it.copy(fullName = value, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onHomeStationChange(value: String) {
        _uiState.update { it.copy(homeStation = value) }
    }

    fun submitCredentials() {
        val state = _uiState.value
        if (state.email.isBlank() || !state.email.contains("@")) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid email address.") }
            return
        }
        if (state.password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Password must be at least 6 characters.") }
            return
        }
        if (state.isSignUpMode && state.fullName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter your full name.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (state.isSignUpMode) {
                authRepository.createAccount(
                    fullName = state.fullName,
                    email = state.email,
                    password = state.password,
                    homeStation = state.homeStation
                )
            } else {
                authRepository.signInWithEmail(
                    email = state.email,
                    password = state.password
                )
            }
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, errorMessage = null) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.localizedMessage ?: "Authentication failed. Please check your email and password."
                        )
                    }
                }
            )
        }
    }

    fun setLoading(loading: Boolean) {
        _uiState.update {
            it.copy(
                isLoading = loading,
                errorMessage = if (loading) null else it.errorMessage
            )
        }
    }

    fun setAuthError(message: String?) {
        _uiState.update { it.copy(isLoading = false, errorMessage = message) }
    }

    fun signInWithGoogleAccount(account: GoogleAccountResult) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.signInWithGoogleIdToken(
                idToken = account.idToken,
                displayNameHint = account.displayName,
                emailHint = account.email,
                photoUrlHint = account.photoUrl,
                homeStation = _uiState.value.homeStation
            ).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, errorMessage = null) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.localizedMessage ?: "Firebase Google Sign-In failed."
                        )
                    }
                }
            )
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }

    class Factory(private val authRepository: AuthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(authRepository) as T
        }
    }
}
