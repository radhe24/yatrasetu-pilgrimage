package com.yatrasetu.app.data.repository

import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.yatrasetu.app.config.AppConfig
import com.yatrasetu.app.data.local.PreferencesManager
import com.yatrasetu.app.data.seed.FirestoreSeeder
import com.yatrasetu.app.domain.model.CommunityComment
import com.yatrasetu.app.domain.model.CommunityPost
import com.yatrasetu.app.domain.model.HelpRequestRecord
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs

class CommunityRepository(
    private val preferencesManager: PreferencesManager
) {
    init {
        AppConfig.ensureFirestorePersistence()
    }

    private val db get() = Firebase.firestore
    private val gson = Gson()
    private val listType = object : TypeToken<List<CommunityPost>>() {}.type
    private val localHelpRequests = MutableStateFlow<Map<String, HelpRequestRecord>>(emptyMap())

    fun observeUserHelpRequests(uid: String): Flow<List<HelpRequestRecord>> {
        if (uid.isBlank()) return kotlinx.coroutines.flow.flowOf(emptyList())
        val remoteFlow = callbackFlow {
            val reg = db.collection("help_requests")
                .whereEqualTo("uid", uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snapshot?.documents?.mapNotNull { doc ->
                        val reqId = doc.getString("requestId") ?: doc.id
                        val cat = doc.getString("category") ?: return@mapNotNull null
                        HelpRequestRecord(
                            requestId = reqId,
                            uid = doc.getString("uid") ?: "",
                            userName = doc.getString("userName") ?: "Pilgrim",
                            templeId = doc.getString("templeId") ?: "",
                            templeName = doc.getString("templeName") ?: "",
                            category = cat,
                            locationNote = doc.getString("locationNote") ?: "",
                            description = doc.getString("description") ?: "",
                            status = doc.getString("status") ?: "Active",
                            createdAt = doc.getLong("createdAt") ?: 0L
                        )
                    }.orEmpty()
                    trySend(list)
                }
            awaitClose { reg.remove() }
        }
        return combine(remoteFlow, localHelpRequests) { remote, local ->
            val merged = linkedMapOf<String, HelpRequestRecord>()
            remote.forEach { merged[it.requestId] = it }
            local.values.filter { it.uid == uid }.forEach { req ->
                if (!merged.containsKey(req.requestId)) {
                    merged[req.requestId] = req
                }
            }
            merged.values.sortedByDescending { it.createdAt }
        }
    }

    suspend fun submitHelpRequest(
        uid: String,
        userName: String,
        templeId: String,
        templeName: String,
        category: String,
        locationNote: String,
        description: String
    ): Result<HelpRequestRecord> = runCatching {
        val now = System.currentTimeMillis()
        val reqId = "help_${abs((uid + now + category).hashCode())}"
        val record = HelpRequestRecord(
            requestId = reqId,
            uid = uid,
            userName = userName.ifBlank { "Pilgrim" },
            templeId = templeId,
            templeName = templeName.ifBlank { "Temple Corridor" },
            category = category,
            locationNote = locationNote.trim().ifBlank { "Main Gate" },
            description = description.trim().ifBlank { "Assistance requested" },
            status = "Active",
            createdAt = now
        )
        localHelpRequests.update { it + (reqId to record) }

        val task = db.collection("help_requests").document(reqId)
            .set(
                mapOf(
                    "requestId" to record.requestId,
                    "uid" to record.uid,
                    "userName" to record.userName,
                    "templeId" to record.templeId,
                    "templeName" to record.templeName,
                    "category" to record.category,
                    "locationNote" to record.locationNote,
                    "description" to record.description,
                    "status" to record.status,
                    "createdAt" to record.createdAt
                ),
                SetOptions.merge()
            )
        withTimeoutOrNull(2_500L) { task.await() }

        // Forward to temple security_alerts so CCTV Admin Console receives it in real time
        if (templeId.isNotBlank()) {
            val isCritical = category.contains("Emergency", ignoreCase = true) ||
                category.contains("Medical", ignoreCase = true)
            val alertTask = db.collection("temples")
                .document(templeId)
                .collection("security_alerts")
                .document(reqId)
                .set(
                    mapOf(
                        "severity" to if (isCritical) "Critical" else "Warning",
                        "location" to record.locationNote,
                        "currentCount" to 0,
                        "threshold" to 0,
                        "instruction" to "Pilgrim Help ($category): ${record.description}",
                        "status" to "Active",
                        "source" to "pilgrim_help",
                        "createdAt" to now
                    ),
                    SetOptions.merge()
                )
            withTimeoutOrNull(2_500L) { alertTask.await() }
        }
        record
    }

    private val firestorePostsFlow: Flow<List<CommunityPost>> = callbackFlow {
        val reg = db.collection("community_posts")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val posts = snapshot?.documents?.mapNotNull { it.toCommunityPost() }.orEmpty()
                trySend(posts)
            }
        awaitClose { reg.remove() }
    }

    val posts: Flow<List<CommunityPost>> = combine(
        firestorePostsFlow,
        preferencesManager.communityCacheJson
    ) { remotePosts, localJson ->
        val localPosts = decodePosts(localJson)
        val merged = linkedMapOf<String, CommunityPost>()
        // Seed defaults if neither remote nor local has entries
        if (remotePosts.isEmpty() && localPosts.isEmpty()) {
            FirestoreSeeder.starterPosts().forEach { merged[it.postId] = it }
        } else {
            localPosts.forEach { merged[it.postId] = it }
            remotePosts.forEach { merged[it.postId] = it }
        }
        merged.values.sortedByDescending { it.createdAt }
    }

    suspend fun createPost(
        uid: String,
        authorName: String,
        templeTag: String,
        content: String
    ): Result<CommunityPost> = runCatching {
        val now = System.currentTimeMillis()
        val id = "post_${abs((uid + now + content).hashCode())}"
        val post = CommunityPost(
            postId = id,
            uid = uid,
            authorName = authorName.ifBlank { "Pilgrim" },
            templeTag = templeTag.trim(),
            content = content.trim(),
            likesCount = 0,
            likedByUids = emptyList(),
            comments = emptyList(),
            createdAt = now
        )
        upsertLocalPost(post)
        runCatching { writePostToFirestore(post) }
        post
    }

    suspend fun toggleLike(post: CommunityPost, uid: String): Result<Unit> = runCatching {
        val alreadyLiked = uid in post.likedByUids
        val updatedLikedBy = if (alreadyLiked) {
            post.likedByUids.filterNot { it == uid }
        } else {
            (post.likedByUids + uid).distinct()
        }
        val updatedCount = if (alreadyLiked) {
            (post.likesCount - 1).coerceAtLeast(0)
        } else {
            post.likesCount + 1
        }
        val updated = post.copy(
            likesCount = updatedCount,
            likedByUids = updatedLikedBy
        )
        upsertLocalPost(updated)
        runCatching {
            db.collection("community_posts").document(post.postId)
                .set(
                    mapOf(
                        "likesCount" to updated.likesCount,
                        "likedByUids" to updated.likedByUids
                    ),
                    SetOptions.merge()
                )
                .await()
        }
    }

    suspend fun addComment(
        post: CommunityPost,
        authorName: String,
        text: String
    ): Result<Unit> = runCatching {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return@runCatching
        val comment = CommunityComment(
            id = "cmt_${System.currentTimeMillis()}",
            authorName = authorName.ifBlank { "Pilgrim" },
            text = trimmed,
            createdAt = System.currentTimeMillis()
        )
        val updated = post.copy(comments = post.comments + comment)
        upsertLocalPost(updated)
        runCatching { writePostToFirestore(updated) }
    }

    suspend fun submitFeedback(uid: String, authorName: String, message: String): Result<Unit> = runCatching {
        val now = System.currentTimeMillis()
        db.collection("feedback").document("fb_$now")
            .set(
                mapOf(
                    "uid" to uid,
                    "authorName" to authorName,
                    "message" to message.trim(),
                    "createdAt" to now
                ),
                SetOptions.merge()
            )
            .await()
    }

    private suspend fun writePostToFirestore(post: CommunityPost) {
        db.collection("community_posts").document(post.postId)
            .set(
                mapOf(
                    "postId" to post.postId,
                    "uid" to post.uid,
                    "authorName" to post.authorName,
                    "templeTag" to post.templeTag,
                    "content" to post.content,
                    "likesCount" to post.likesCount,
                    "likedByUids" to post.likedByUids,
                    "comments" to post.comments.map { c ->
                        mapOf(
                            "id" to c.id,
                            "authorName" to c.authorName,
                            "text" to c.text,
                            "createdAt" to c.createdAt
                        )
                    },
                    "createdAt" to post.createdAt
                ),
                SetOptions.merge()
            )
            .await()
    }

    private suspend fun upsertLocalPost(post: CommunityPost) {
        val current = decodePosts(preferencesManager.communityCacheJson.first()).toMutableList()
        val idx = current.indexOfFirst { it.postId == post.postId }
        if (idx >= 0) current[idx] = post else current.add(0, post)
        preferencesManager.setCommunityCacheJson(gson.toJson(current))
    }

    private fun decodePosts(json: String): List<CommunityPost> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            gson.fromJson<List<CommunityPost>>(json, listType).orEmpty()
        }.getOrDefault(emptyList())
    }

    private fun DocumentSnapshot.toCommunityPost(): CommunityPost? {
        val contentVal = getString("content") ?: return null
        val rawComments = get("comments") as? List<*> ?: emptyList<Any>()
        val parsedComments = rawComments.mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            CommunityComment(
                id = m["id"] as? String ?: "",
                authorName = m["authorName"] as? String ?: "Pilgrim",
                text = m["text"] as? String ?: "",
                createdAt = (m["createdAt"] as? Number)?.toLong() ?: 0L
            )
        }
        return CommunityPost(
            postId = getString("postId") ?: id,
            uid = getString("uid") ?: "",
            authorName = getString("authorName") ?: "Pilgrim",
            templeTag = getString("templeTag") ?: "",
            content = contentVal,
            likesCount = (getLong("likesCount") ?: 0L).toInt(),
            likedByUids = (get("likedByUids") as? List<*>)?.mapNotNull { it as? String }.orEmpty(),
            comments = parsedComments,
            createdAt = getLong("createdAt") ?: 0L
        )
    }
}
