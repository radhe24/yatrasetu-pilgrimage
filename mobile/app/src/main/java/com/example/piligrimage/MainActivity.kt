package com.example.piligrimage

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yatrasetu.app.di.AppContainer
import com.yatrasetu.app.ui.auth.AuthScreen
import com.yatrasetu.app.ui.auth.AuthViewModel
import com.yatrasetu.app.ui.auth.WelcomeSplashScreen
import com.yatrasetu.app.ui.navigation.YatraMainShell
import com.yatrasetu.app.ui.theme.DeepTempleTerracotta
import com.yatrasetu.app.ui.theme.WarmSandstoneIvory
import com.yatrasetu.app.ui.theme.YatraSetuTheme

class MainActivity : ComponentActivity() {
    private val appContainer by lazy { AppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            YatraSetuTheme {
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.Factory(appContainer.authRepository)
                )
                val session by authViewModel.userSession.collectAsStateWithLifecycle()
                val language by authViewModel.selectedLanguage.collectAsStateWithLifecycle()
                val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()

                var showAuthScreen by remember { mutableStateOf(false) }

                when {
                    session == null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(WarmSandstoneIvory),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = DeepTempleTerracotta)
                        }
                    }
                    session?.isSignedIn == true -> {
                        YatraMainShell(
                            appContainer = appContainer,
                            userSession = session!!,
                            language = language,
                            onSignOut = {
                                showAuthScreen = true
                                authViewModel.signOut()
                            }
                        )
                    }
                    !showAuthScreen -> {
                        WelcomeSplashScreen(
                            selectedLanguage = language,
                            onLanguageSelected = authViewModel::selectLanguage,
                            onContinue = { showAuthScreen = true }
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
                            onInstantDemoSignIn = authViewModel::instantDemoSignIn
                        )
                    }
                }
            }
        }
    }
}
