package com.example.piligrimage

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yatrasetu.app.data.local.AppUiSettings
import com.yatrasetu.app.di.AppContainer
import com.yatrasetu.app.ui.auth.AuthScreen
import com.yatrasetu.app.ui.auth.AuthViewModel
import com.yatrasetu.app.ui.auth.GoogleSignInHelper
import com.yatrasetu.app.ui.auth.WelcomeSplashScreen
import com.yatrasetu.app.ui.navigation.YatraMainShell
import com.yatrasetu.app.ui.theme.YatraSetuTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val appContainer by lazy { AppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiSettings by appContainer.preferencesManager.appUiSettings
                .collectAsStateWithLifecycle(initialValue = AppUiSettings())
            val hasCompletedOnboarding by appContainer.preferencesManager.hasCompletedOnboarding
                .collectAsStateWithLifecycle(initialValue = null)

            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModel.Factory(appContainer.authRepository)
            )
            val session by authViewModel.userSession.collectAsStateWithLifecycle()
            val language by authViewModel.selectedLanguage.collectAsStateWithLifecycle()
            val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()
            val appScope = rememberCoroutineScope()

            YatraSetuTheme(
                darkTheme = uiSettings.darkModeEnabled,
                largeText = uiSettings.accessibilityLargeText,
                language = language
            ) {

                when {
                    session == null || hasCompletedOnboarding == null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    session?.isSignedIn == true -> {
                        YatraMainShell(
                            appContainer = appContainer,
                            userSession = session!!,
                            language = language,
                            onSignOut = {
                                appScope.launch {
                                    GoogleSignInHelper.clearCredentialState(applicationContext)
                                }
                                authViewModel.signOut()
                            }
                        )
                    }
                    hasCompletedOnboarding == false -> {
                        WelcomeSplashScreen(
                            selectedLanguage = language,
                            onLanguageSelected = authViewModel::selectLanguage,
                            onContinue = {
                                appScope.launch {
                                    appContainer.preferencesManager.markOnboardingCompleted()
                                }
                            }
                        )
                    }
                    else -> {
                        AuthScreen(
                            uiState = authUiState,
                            onToggleMode = authViewModel::setSignUpMode,
                            onFullNameChange = authViewModel::onFullNameChange,
                            onEmailChange = authViewModel::onEmailChange,
                            onPasswordChange = authViewModel::onPasswordChange,
                            onHomeStationChange = authViewModel::onHomeStationChange,
                            onSubmitCredentials = authViewModel::submitCredentials,
                            onGoogleAccountResult = authViewModel::signInWithGoogleAccount,
                            onGoogleLoading = authViewModel::setLoading,
                            onGoogleError = authViewModel::setAuthError
                        )
                    }
                }
            }
        }
    }
}
