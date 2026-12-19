package com.yatrasetu.app.data.repository

import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import com.yatrasetu.app.config.AppConfig
import com.yatrasetu.app.data.local.PreferencesManager
import com.yatrasetu.app.domain.model.CoTraveler
import com.yatrasetu.app.domain.model.UserProfile
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.tasks.await

data class UserSession(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val phoneNumber: String = "",
    val homeStation: String = "Visakhapatnam (VSKP)",
    val role: String = "PILGRIM",
    val isSignedIn: Boolean = false,
    val isDemo: Boolean = false
)

class AuthRepository(
    private val preferencesManager: PreferencesManager
) {
    init {
        AppConfig.ensureFirestorePersistence()
    }

    private val auth get() = Firebase.auth
    private val usersCollection get() = Firebase.firestore.collection("users")

    private val firebaseAuthFlow: Flow<com.google.firebase.auth.FirebaseUser?> = callbackFlow {
        val listener = com.google.firebase.auth.FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        trySend(auth.currentUser)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    val userSession: Flow<UserSession> = combine(
        firebaseAuthFlow,
        preferencesManager.demoSession
    ) { firebaseUser, demo ->
        when {
            demo.isDemoSignedIn -> UserSession(
                uid = demo.uid.ifBlank { firebaseUser?.uid ?: "demo-pilgrim-01" },
                name = demo.name.ifBlank { "Aarav Sharma" },
                email = demo.email.ifBlank { "aarav.pilgrim@yatrasetu.in" },
                homeStation = demo.homeStation,
                isSignedIn = true,
                isDemo = true
            )
            firebaseUser != null -> UserSession(
                uid = firebaseUser.uid,
                name = firebaseUser.displayName?.takeIf { it.isNotBlank() }
                    ?: firebaseUser.email?.substringBefore("@")
                    ?: "Pilgrim",
                email = firebaseUser.email ?: "",
                photoUrl = firebaseUser.photoUrl?.toString().orEmpty(),
                phoneNumber = firebaseUser.phoneNumber.orEmpty(),
                homeStation = demo.homeStation,
                isSignedIn = true,
                isDemo = false
            )
            else -> UserSession(isSignedIn = false)
        }
    }

    val selectedLanguageCode: Flow<String> = preferencesManager.languageCode

    suspend fun setLanguage(code: String) {
        preferencesManager.setLanguage(code)
    }

    suspend fun signInWithEmail(email: String, password: String): Result<Unit> = runCatching {
        preferencesManager.clearDemoSession()
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: error("Authentication returned no user.")
        ensureUserDocument(
            uid = user.uid,
            name = user.displayName ?: email.substringBefore("@"),
            email = user.email ?: email.trim(),
            homeStation = "Visakhapatnam (VSKP)"
        )
    }

    suspend fun signInWithGoogleIdToken(
        idToken: String,
        displayNameHint: String? = null,
        emailHint: String? = null,
        photoUrlHint: String? = null,
        homeStation: String = "Visakhapatnam (VSKP)"
    ): Result<Unit> = runCatching {
        preferencesManager.clearDemoSession()
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = auth.signInWithCredential(credential).await()
        val user = result.user ?: error("Google authentication returned no user.")
        val resolvedName = user.displayName?.takeIf { it.isNotBlank() }
            ?: displayNameHint?.takeIf { it.isNotBlank() }
            ?: user.email?.substringBefore("@")
            ?: "Pilgrim"
        val resolvedEmail = user.email?.takeIf { it.isNotBlank() }
            ?: emailHint.orEmpty()
        val resolvedPhoto = user.photoUrl?.toString()?.takeIf { it.isNotBlank() }
            ?: photoUrlHint.orEmpty()
        val resolvedPhone = user.phoneNumber.orEmpty()

        ensureUserDocument(
            uid = user.uid,
            name = resolvedName,
            email = resolvedEmail,
            photoUrl = resolvedPhoto,
            phoneNumber = resolvedPhone,
            homeStation = homeStation
        )
    }

    suspend fun createAccount(
        fullName: String,
        email: String,
        password: String,
        homeStation: String
    ): Result<Unit> = runCatching {
        preferencesManager.clearDemoSession()
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: error("Account creation returned no user.")
        val profileUpdate = com.google.firebase.auth.userProfileChangeRequest {
            displayName = fullName.trim()
        }
        runCatching { user.updateProfile(profileUpdate).await() }
        ensureUserDocument(
            uid = user.uid,
            name = fullName.trim(),
            email = email.trim(),
            homeStation = homeStation
        )
    }

    suspend fun instantDemoSignIn(homeStation: String = "Visakhapatnam (VSKP)"): Result<Unit> = runCatching {
        // Try anonymous Firebase Auth if enabled so Firestore auth rules requiring request.auth != null also pass
        val anonUid = runCatching {
            auth.currentUser?.uid ?: auth.signInAnonymously().await().user?.uid
        }.getOrNull()

        val uid = anonUid ?: "demo-pilgrim-01"
        val name = "Aarav Sharma"
        val email = "aarav.pilgrim@yatrasetu.in"

        preferencesManager.saveDemoSession(
            uid = uid,
            name = name,
            email = email,
            homeStation = homeStation
        )
        runCatching {
            ensureUserDocument(
                uid = uid,
                name = name,
                email = email,
                homeStation = homeStation,
                defaultCoTravelers = listOf(
                    CoTraveler(name = "Kamala Devi", age = 66, isSenior = true)
                )
            )
        }
    }

    suspend fun signOut() {
        preferencesManager.clearDemoSession()
        runCatching { auth.signOut() }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile> = callbackFlow {
        if (uid.isBlank()) {
            trySend(UserProfile())
            close()
            return@callbackFlow
        }
        val registration = usersCollection.document(uid).addSnapshotListener { snapshot, _ ->
            if (snapshot != null && snapshot.exists()) {
                val rawTravelers = snapshot.get("coTravelers") as? List<*> ?: emptyList<Any>()
                val travelers = rawTravelers.mapNotNull { item ->
                    val map = item as? Map<*, *> ?: return@mapNotNull null
                    val age = (map["age"] as? Number)?.toInt() ?: 30
                    CoTraveler(
                        name = map["name"] as? String ?: "",
                        age = age,
                        isSenior = (map["isSenior"] as? Boolean) ?: (age >= 60)
                    )
                }
                trySend(
                    UserProfile(
                        uid = snapshot.getString("uid") ?: uid,
                        name = snapshot.getString("name") ?: "Pilgrim",
                        email = snapshot.getString("email") ?: "",
                        photoUrl = snapshot.getString("photoUrl") ?: "",
                        phoneNumber = snapshot.getString("phoneNumber") ?: "",
                        age = (snapshot.get("age") as? Number)?.toInt() ?: 0,
                        emergencyContact = snapshot.getString("emergencyContact") ?: "",
                        homeStation = snapshot.getString("homeStation") ?: "Visakhapatnam (VSKP)",
                        language = snapshot.getString("language") ?: "en",
                        role = snapshot.getString("role") ?: "PILGRIM",
                        coTravelers = travelers
                    )
                )
            } else {
                trySend(UserProfile(uid = uid, name = "Pilgrim"))
            }
        }
        awaitClose { registration.remove() }
    }

    suspend fun updateCoTravelers(uid: String, coTravelers: List<CoTraveler>): Result<Unit> = runCatching {
        val mapped = coTravelers.map {
            mapOf(
                "name" to it.name,
                "age" to it.age,
                "isSenior" to (it.age >= 60 || it.isSenior)
            )
        }
        val task = usersCollection.document(uid)
            .set(mapOf("coTravelers" to mapped), SetOptions.merge())
        kotlinx.coroutines.withTimeoutOrNull(2_500L) { task.await() }
    }

    suspend fun updateUserRole(uid: String, role: String): Result<Unit> = runCatching {
        val normalized = com.yatrasetu.app.domain.model.RolePermissions.normalizeRole(role)
        val task = usersCollection.document(uid)
            .set(mapOf("role" to normalized), SetOptions.merge())
        kotlinx.coroutines.withTimeoutOrNull(2_500L) { task.await() }
    }

    suspend fun updateHomeStation(uid: String, homeStation: String): Result<Unit> = runCatching {
        val task = usersCollection.document(uid)
            .set(mapOf("homeStation" to homeStation), SetOptions.merge())
        kotlinx.coroutines.withTimeoutOrNull(2_500L) { task.await() }
    }

    suspend fun updateLanguageInCloud(uid: String, languageCode: String): Result<Unit> = runCatching {
        if (uid.isBlank()) return@runCatching
        val task = usersCollection.document(uid)
            .set(mapOf("language" to languageCode), SetOptions.merge())
        kotlinx.coroutines.withTimeoutOrNull(2_000L) { task.await() }
    }

    suspend fun updateProfileDetails(
        uid: String,
        name: String,
        email: String,
        phoneNumber: String,
        age: Int,
        emergencyContact: String,
        homeStation: String
    ): Result<Unit> = runCatching {
        val cleanName = name.trim().ifBlank { "Pilgrim" }
        val cleanEmail = email.trim()
        val cleanPhone = phoneNumber.trim()
        val cleanAge = age.coerceIn(0, 120)
        val cleanEmergency = emergencyContact.trim()
        val cleanStation = homeStation.trim().ifBlank { "Visakhapatnam (VSKP)" }
        preferencesManager.updateDemoIdentity(cleanName, cleanEmail, cleanStation)
        auth.currentUser?.let { fbUser ->
            val profileUpdate = com.google.firebase.auth.userProfileChangeRequest {
                displayName = cleanName
            }
            runCatching {
                kotlinx.coroutines.withTimeoutOrNull(2_000L) { fbUser.updateProfile(profileUpdate).await() }
            }
        }
        runCatching {
            val task = usersCollection.document(uid)
                .set(
                    mapOf(
                        "uid" to uid,
                        "name" to cleanName,
                        "email" to cleanEmail,
                        "phoneNumber" to cleanPhone,
                        "age" to cleanAge,
                        "emergencyContact" to cleanEmergency,
                        "homeStation" to cleanStation
                    ),
                    SetOptions.merge()
                )
            kotlinx.coroutines.withTimeoutOrNull(2_500L) { task.await() }
        }
    }

    private suspend fun ensureUserDocument(
        uid: String,
        name: String,
        email: String,
        homeStation: String,
        photoUrl: String = "",
        phoneNumber: String = "",
        defaultCoTravelers: List<CoTraveler> = emptyList()
    ) {
        val docRef = usersCollection.document(uid)
        val existing = runCatching {
            kotlinx.coroutines.withTimeoutOrNull(2_000L) { docRef.get().await() }
        }.getOrNull()
        if (existing == null || !existing.exists()) {
            val task = docRef.set(
                mapOf(
                    "uid" to uid,
                    "name" to name,
                    "email" to email,
                    "photoUrl" to photoUrl,
                    "phoneNumber" to phoneNumber,
                    "age" to 0,
                    "emergencyContact" to "",
                    "homeStation" to homeStation,
                    "language" to "en",
                    "role" to "PILGRIM",
                    "coTravelers" to defaultCoTravelers.map {
                        mapOf("name" to it.name, "age" to it.age, "isSenior" to it.isSenior)
                    }
                ),
                SetOptions.merge()
            )
            runCatching {
                kotlinx.coroutines.withTimeoutOrNull(2_000L) { task.await() }
            }
        } else {
            val patch = mutableMapOf<String, Any>()
            if (photoUrl.isNotBlank() && existing.getString("photoUrl").isNullOrBlank()) {
                patch["photoUrl"] = photoUrl
            }
            if (phoneNumber.isNotBlank() && existing.getString("phoneNumber").isNullOrBlank()) {
                patch["phoneNumber"] = phoneNumber
            }
            if (name.isNotBlank() && existing.getString("name").isNullOrBlank()) {
                patch["name"] = name
            }
            if (email.isNotBlank() && existing.getString("email").isNullOrBlank()) {
                patch["email"] = email
            }
            if (patch.isNotEmpty()) {
                runCatching {
                    kotlinx.coroutines.withTimeoutOrNull(2_000L) {
                        docRef.set(patch, SetOptions.merge()).await()
                    }
                }
            }
        }
    }
}
