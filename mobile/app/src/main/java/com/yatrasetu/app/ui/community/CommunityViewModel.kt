package com.yatrasetu.app.ui.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yatrasetu.app.data.repository.CatalogRepository
import com.yatrasetu.app.data.repository.CommunityRepository
import com.yatrasetu.app.domain.model.CommunityPost
import com.yatrasetu.app.domain.model.HelpRequestRecord
import com.yatrasetu.app.domain.model.LiveCrowd
import com.yatrasetu.app.domain.model.Temple
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class CommunitySort(val label: String) {
    NEWEST("Newest"),
    MOST_LIKED("Most Liked")
}

data class CommunityUiState(
    val posts: List<CommunityPost> = emptyList(),
    val helpRequests: List<HelpRequestRecord> = emptyList(),
    val temples: List<Temple> = emptyList(),
    val liveCrowdMap: Map<String, LiveCrowd> = emptyMap(),
    val searchQuery: String = "",
    val sortBy: CommunitySort = CommunitySort.NEWEST,
    val isPosting: Boolean = false,
    val isSendingHelp: Boolean = false,
    val helpStatusMessage: String? = null
)

class CommunityViewModel(
    private val uid: String,
    private val userName: String,
    private val communityRepository: CommunityRepository,
    catalogRepository: CatalogRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val sortBy = MutableStateFlow(CommunitySort.NEWEST)
    private val isPosting = MutableStateFlow(false)
    private val isSendingHelp = MutableStateFlow(false)
    private val helpStatusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CommunityUiState> = combine(
        communityRepository.posts,
        communityRepository.observeUserHelpRequests(uid),
        catalogRepository.observeTemples(),
        catalogRepository.observeLiveCrowdMap(),
        combine(
            combine(searchQuery, sortBy) { q, s -> q to s },
            combine(isPosting, isSendingHelp, helpStatusMessage) { p, h, msg -> Triple(p, h, msg) }
        ) { a, b -> a to b }
    ) { posts, helpReqs, temples, crowdMap, meta ->
        val (filterPair, helpTriple) = meta
        val (query, sort) = filterPair
        val (posting, sendingHelp, helpMsg) = helpTriple
        val trimmed = query.trim()
        val filtered = posts.filter { post ->
            trimmed.isEmpty() ||
                post.authorName.contains(trimmed, ignoreCase = true) ||
                post.content.contains(trimmed, ignoreCase = true) ||
                post.templeTag.contains(trimmed, ignoreCase = true)
        }
        val sorted = when (sort) {
            CommunitySort.NEWEST -> filtered.sortedByDescending { it.createdAt }
            CommunitySort.MOST_LIKED -> filtered.sortedByDescending { it.likesCount }
        }
        CommunityUiState(
            posts = sorted,
            helpRequests = helpReqs,
            temples = temples,
            liveCrowdMap = crowdMap,
            searchQuery = query,
            sortBy = sort,
            isPosting = posting,
            isSendingHelp = sendingHelp,
            helpStatusMessage = helpMsg
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CommunityUiState())

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onSortChange(sort: CommunitySort) {
        sortBy.value = sort
    }

    fun createPost(templeTag: String, content: String) {
        if (content.isBlank() || isPosting.value) return
        viewModelScope.launch {
            isPosting.value = true
            communityRepository.createPost(
                uid = uid,
                authorName = userName,
                templeTag = templeTag,
                content = content
            )
            isPosting.value = false
        }
    }

    fun toggleLike(post: CommunityPost) {
        viewModelScope.launch {
            communityRepository.toggleLike(post, uid)
        }
    }

    fun addComment(post: CommunityPost, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            communityRepository.addComment(post, userName, text)
        }
    }

    fun submitHelpRequest(
        templeId: String,
        templeName: String,
        category: String,
        locationNote: String,
        description: String
    ) {
        if (isSendingHelp.value) return
        viewModelScope.launch {
            isSendingHelp.value = true
            helpStatusMessage.value = null
            communityRepository.submitHelpRequest(
                uid = uid,
                userName = userName,
                templeId = templeId,
                templeName = templeName,
                category = category,
                locationNote = locationNote,
                description = description
            ).fold(
                onSuccess = { req ->
                    helpStatusMessage.value = "Help request (${req.category}) sent to temple security desk."
                },
                onFailure = { err ->
                    helpStatusMessage.value = err.localizedMessage ?: "Failed to send help request."
                }
            )
            isSendingHelp.value = false
        }
    }

    fun clearHelpStatusMessage() {
        helpStatusMessage.value = null
    }

    class Factory(
        private val uid: String,
        private val userName: String,
        private val communityRepository: CommunityRepository,
        private val catalogRepository: CatalogRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CommunityViewModel(uid, userName, communityRepository, catalogRepository) as T
        }
    }
}
