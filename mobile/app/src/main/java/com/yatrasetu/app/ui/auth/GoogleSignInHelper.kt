package com.yatrasetu.app.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.piligrimage.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CancellationException

private const val FALLBACK_WEB_CLIENT_ID =
    "308082982105-pl5s4fco66qq3tfbn6v0ti7tqi9shqvl.apps.googleusercontent.com"

data class GoogleAccountResult(
    val idToken: String,
    val displayName: String? = null,
    val email: String? = null,
    val photoUrl: String? = null
)

object GoogleSignInHelper {

    suspend fun requestGoogleAccount(context: Context): Result<GoogleAccountResult> {
        val activityContext = context.findActivity() ?: context
        val credentialManager = CredentialManager.create(activityContext)
        val webClientId = resolveWebClientId(activityContext)

        // 1. Primary button flow: GetSignInWithGoogleOption (Firebase Auth omits nonce)
        val buttonOption = GetSignInWithGoogleOption.Builder(webClientId)
            .build()
        val primaryRequest = GetCredentialRequest.Builder()
            .addCredentialOption(buttonOption)
            .build()

        val firstAttempt = runCatching {
            credentialManager.getCredential(
                context = activityContext,
                request = primaryRequest,
            )
        }

        val response = firstAttempt.getOrElse { primaryErr ->
            when (primaryErr) {
                is GetCredentialCancellationException -> {
                    return Result.failure(CancellationException("Google Sign-In cancelled."))
                }
                is NoCredentialException -> {
                    // 2. Fallback: bottom-sheet GetGoogleIdOption with all accounts
                    val fallbackOption = GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(false)
                        .setServerClientId(webClientId)
                        .setAutoSelectEnabled(false)
                        .build()
                    val fallbackRequest = GetCredentialRequest.Builder()
                        .addCredentialOption(fallbackOption)
                        .build()
                    runCatching {
                        credentialManager.getCredential(
                            context = activityContext,
                            request = fallbackRequest,
                        )
                    }.getOrElse { fallbackErr ->
                        if (fallbackErr is GetCredentialCancellationException) {
                            return Result.failure(CancellationException("Google Sign-In cancelled."))
                        }
                        return Result.failure(
                            IllegalStateException(formatGoogleSignInError(fallbackErr), fallbackErr)
                        )
                    }
                }
                else -> {
                    return Result.failure(
                        IllegalStateException(formatGoogleSignInError(primaryErr), primaryErr)
                    )
                }
            }
        }

        return extractGoogleAccount(response)
    }

    private fun formatGoogleSignInError(err: Throwable): String {
        val raw = err.localizedMessage.orEmpty()
        return when {
            raw.contains("reauth failed", ignoreCase = true) ||
                raw.contains("UNREGISTERED", ignoreCase = true) ||
                raw.contains("[16]", ignoreCase = true) ||
                raw.contains("[10]", ignoreCase = true) ||
                raw.contains("DEVELOPER_ERROR", ignoreCase = true) -> {
                "Google Sign-In setup incomplete: add debug SHA-1 (64:50:F1:92:AC:28:BA:46:60:6B:F0:9E:73:84:CE:11:6D:E3:83:70) in Firebase Console → Project Settings → Your Android app."
            }
            err is NoCredentialException -> {
                "No Google account available on device or debug SHA-1 needs to be added in Firebase Console."
            }
            else -> raw.ifBlank { "Google Sign-In failed. Check internet connection & Firebase SHA-1." }
        }
    }

    suspend fun clearCredentialState(context: Context) {
        runCatching {
            val credentialManager = CredentialManager.create(context)
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        }
    }

    private fun extractGoogleAccount(response: GetCredentialResponse): Result<GoogleAccountResult> {
        val credential = response.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            return runCatching {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                GoogleAccountResult(
                    idToken = googleCred.idToken,
                    displayName = googleCred.displayName,
                    email = googleCred.id.takeIf { it.isNotBlank() },
                    photoUrl = googleCred.profilePictureUri?.toString()
                )
            }
        }
        return Result.failure(IllegalStateException("Unexpected credential type returned by Google."))
    }

    private fun resolveWebClientId(context: Context): String {
        return runCatching { context.getString(R.string.default_web_client_id) }
            .getOrNull()
            ?.takeIf { it.isNotBlank() }
            ?: FALLBACK_WEB_CLIENT_ID
    }

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}

/**
 * Custom-drawn 4-color Google "G" mark without external image or stock icon dependencies.
 */
@Composable
fun GoogleLogoMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.2f
        val inset = strokeWidth / 2f
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val topLeft = Offset(inset, inset)

        // Red top-left arc
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = -145f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Yellow left arc
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 145f,
            sweepAngle = 72f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Green bottom arc
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 38f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Blue right-bottom arc
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -8f,
            sweepAngle = 50f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Blue horizontal bar
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.50f, size.height * 0.50f),
            end = Offset(size.width - inset * 0.6f, size.height * 0.50f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Butt
        )
    }
}
