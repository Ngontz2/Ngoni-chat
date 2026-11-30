package com.example.ui

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.NgoniRepository
import com.example.data.NgoniSeedData
import com.example.model.CreatorNotification
import com.example.model.CreatorProfile
import com.example.model.NgoniCommentUi
import com.example.model.NgoniCreatorUi
import com.example.model.NgoniMediaType
import com.example.model.NgoniNotificationType
import com.example.model.NgoniNotificationUi
import com.example.model.NgoniVideoItem
import com.example.model.UiState
import com.example.notifications.NgoniNotificationManager
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NgoniDashboardData(
    val currentUserId: String,
    val myProfile: CreatorProfile?,
    val needsProfileSetup: Boolean,
    val allCreators: List<NgoniCreatorUi>,
    val allVideos: List<NgoniVideoItem>,
    val commentsByVideoId: Map<String, List<NgoniCommentUi>>,
    val trendingTags: List<String>,
    val suggestedCreators: List<NgoniCreatorUi>,
    val notifications: List<NgoniNotificationUi>,
    val unreadNotificationsCount: Int
)

class NgoniViewModel(
    private val repository: NgoniRepository,
    private val currentUserId: String,
    private val appContext: Context? = null
) : ViewModel() {

    private val seedShareIncrements = MutableStateFlow<Map<String, Long>>(emptyMap())
    private val localPostAlerts = MutableStateFlow<List<NgoniNotificationUi>>(emptyList())

    private val _activeHeadsUpBanner = MutableStateFlow<NgoniNotificationUi?>(null)
    val activeHeadsUpBanner: StateFlow<NgoniNotificationUi?> = _activeHeadsUpBanner.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _feedScrollToTopTrigger = MutableStateFlow(0)
    val feedScrollToTopTrigger: StateFlow<Int> = _feedScrollToTopTrigger.asStateFlow()

    // Session state to detect newly arrived follow notifications and followed-creator posts
    private var baselineRemoteNotifsLoaded = false
    private val alertedRemoteNotifIds = mutableSetOf<String>()
    private var baselineCommunityVideoIds: MutableSet<String>? = null
    private val alertedPostIds = mutableSetOf<String>()

    val uiState: StateFlow<UiState<NgoniDashboardData>> = combine(
        repository.observeProfiles(),
        repository.observeVideos(),
        repository.observeComments(),
        repository.observeUserLikes(currentUserId),
        repository.observeUserFollows(currentUserId),
        repository.observeNotifications(currentUserId),
        seedShareIncrements,
        localPostAlerts
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val profiles = values[0] as List<CreatorProfile>
        @Suppress("UNCHECKED_CAST")
        val communityVideos = values[1] as List<VideoPostListItem>
        @Suppress("UNCHECKED_CAST")
        val communityComments = values[2] as List<com.example.model.VideoComment>
        @Suppress("UNCHECKED_CAST")
        val userLikes = values[3] as List<com.example.model.UserLike>
        @Suppress("UNCHECKED_CAST")
        val userFollows = values[4] as List<com.example.model.UserFollow>
        @Suppress("UNCHECKED_CAST")
        val remoteNotifications = values[5] as List<CreatorNotification>
        @Suppress("UNCHECKED_CAST")
        val localShareDeltas = values[6] as Map<String, Long>
        @Suppress("UNCHECKED_CAST")
        val inMemoryPostAlerts = values[7] as List<NgoniNotificationUi>

        buildDashboard(
            profiles = profiles,
            communityVideos = communityVideos,
            communityComments = communityComments,
            likedIds = userLikes.map { it.videoId.ifBlank { it.id } }.toSet(),
            followingIds = userFollows.map { it.targetUserId.ifBlank { it.id } }.toSet(),
            remoteNotifications = remoteNotifications,
            localShareDeltas = localShareDeltas,
            inMemoryPostAlerts = inMemoryPostAlerts
        )
    }
        .map<NgoniDashboardData, UiState<NgoniDashboardData>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing Ngoni streams", rootError)
            emit(UiState.Error(rootError.message ?: "Imeshindikana kupakia data."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private fun buildDashboard(
        profiles: List<CreatorProfile>,
        communityVideos: List<com.example.model.VideoPost>,
        communityComments: List<com.example.model.VideoComment>,
        likedIds: Set<String>,
        followingIds: Set<String>,
        remoteNotifications: List<CreatorNotification>,
        localShareDeltas: Map<String, Long>,
        inMemoryPostAlerts: List<NgoniNotificationUi>
    ): NgoniDashboardData {
        val myProfile = profiles.firstOrNull { it.userId == currentUserId || it.id == currentUserId }
        val profileById = profiles.associateBy { it.userId.ifBlank { it.id } }

        val communityCommentsUi = communityComments.map { c ->
            val liveProfile = profileById[c.userId]
            NgoniCommentUi(
                id = c.id,
                videoId = c.videoId,
                userId = c.userId,
                authorUsername = c.authorUsername,
                authorColorHex = liveProfile?.avatarColorHex ?: c.authorColorHex,
                authorAvatarUri = liveProfile?.avatarUri ?: "",
                text = c.text,
                createdAtMillis = c.createdAt?.toDate()?.time ?: System.currentTimeMillis()
            )
        }

        val allCommentsByVideo = (NgoniSeedData.comments + communityCommentsUi)
            .groupBy { it.videoId }
            .mapValues { (_, list) -> list.sortedByDescending { it.createdAtMillis } }

        val seedItems = NgoniSeedData.videos.map { seed ->
            val extraComments = communityCommentsUi.count { it.videoId == seed.id }.toLong()
            NgoniSeedData.toSeedVideoItem(
                seed = seed,
                likedByMe = likedIds.contains(seed.id),
                followingAuthor = followingIds.contains(seed.userId),
                extraCommentsCount = extraComments,
                extraSharesCount = localShareDeltas[seed.id] ?: 0L
            )
        }

        val communityItems = communityVideos.map { v ->
            val id = v.id
            val createdMs = v.createdAt?.toDate()?.time ?: System.currentTimeMillis()
            val liveProfile = profileById[v.userId]
            NgoniVideoItem(
                id = id,
                userId = v.userId,
                authorUsername = v.authorUsername,
                authorDisplayName = liveProfile?.displayName?.ifBlank { v.authorDisplayName }
                    ?: v.authorDisplayName,
                authorColorHex = liveProfile?.avatarColorHex ?: v.authorColorHex,
                authorAvatarUri = liveProfile?.avatarUri ?: "",
                videoUri = v.videoUri,
                mediaType = v.mediaType.ifBlank { NgoniMediaType.VIDEO },
                caption = v.caption,
                tags = v.tags,
                likesCount = v.likesCount.coerceAtLeast(0L),
                commentsCount = v.commentsCount.coerceAtLeast(0L),
                sharesCount = v.sharesCount.coerceAtLeast(0L),
                createdAtMillis = createdMs,
                likedByMe = likedIds.contains(id),
                followingAuthor = followingIds.contains(v.userId),
                communityPost = true
            )
        }

        val allVideos = (communityItems + seedItems).sortedByDescending { it.createdAtMillis }

        val likesByUser = allVideos.groupBy { it.userId }
            .mapValues { (_, list) -> list.sumOf { it.likesCount } }

        val communityCreators = profiles.map { p ->
            val uid = p.userId.ifBlank { p.id }
            val followed = followingIds.contains(uid)
            NgoniCreatorUi(
                userId = uid,
                username = p.username,
                displayName = p.displayName,
                bio = p.bio,
                avatarColorHex = p.avatarColorHex,
                avatarUri = p.avatarUri,
                followersCount = if (followed) 1L else 0L,
                followingCount = if (uid == currentUserId) followingIds.size.toLong() else 0L,
                totalLikesCount = likesByUser[uid] ?: 0L,
                followedByMe = followed
            )
        }

        val seedCreators = NgoniSeedData.creators.map { seed ->
            NgoniSeedData.toSeedCreatorUi(
                seed = seed,
                followedByMe = followingIds.contains(seed.userId),
                totalLikesCount = likesByUser[seed.userId] ?: 0L
            )
        }

        val allCreators = (communityCreators + seedCreators).distinctBy { it.userId }

        val tagScores = mutableMapOf<String, Long>()
        allVideos.forEach { video ->
            video.tags.forEach { tag ->
                tagScores[tag] = (tagScores[tag] ?: 0L) + 1L + video.likesCount
            }
        }
        val trendingTags = tagScores.entries
            .sortedByDescending { it.value }
            .take(8)
            .map { it.key }

        val suggestedCreators = allCreators
            .filter { it.userId != currentUserId && !followingIds.contains(it.userId) }
            .sortedByDescending { it.totalLikesCount }
            .take(6)

        val remoteNotifUis = remoteNotifications.map { n ->
            val liveActor = profileById[n.actorId]
            NgoniNotificationUi(
                id = n.id,
                type = n.type,
                actorId = n.actorId,
                actorUsername = n.actorUsername,
                actorDisplayName = liveActor?.displayName?.ifBlank { n.actorDisplayName }
                    ?: n.actorDisplayName,
                actorColorHex = liveActor?.avatarColorHex ?: n.actorColorHex,
                actorAvatarUri = liveActor?.avatarUri ?: n.actorAvatarUri,
                targetId = n.targetId,
                previewText = n.previewText,
                read = n.read,
                createdAtMillis = n.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                isLocalPostAlert = false
            )
        }

        detectNewNotifications(
            remoteNotifUis = remoteNotifUis,
            communityItems = communityItems,
            followingIds = followingIds
        )

        val mergedNotifications = (remoteNotifUis + inMemoryPostAlerts)
            .sortedByDescending { it.createdAtMillis }
        val unreadCount = mergedNotifications.count { !it.read }

        return NgoniDashboardData(
            currentUserId = currentUserId,
            myProfile = myProfile,
            needsProfileSetup = myProfile == null,
            allCreators = allCreators,
            allVideos = allVideos,
            commentsByVideoId = allCommentsByVideo,
            trendingTags = trendingTags,
            suggestedCreators = suggestedCreators,
            notifications = mergedNotifications,
            unreadNotificationsCount = unreadCount
        )
    }

    private fun detectNewNotifications(
        remoteNotifUis: List<NgoniNotificationUi>,
        communityItems: List<NgoniVideoItem>,
        followingIds: Set<String>
    ) {
        val now = System.currentTimeMillis()
        if (!baselineRemoteNotifsLoaded) {
            baselineRemoteNotifsLoaded = true
            val recentUnread = remoteNotifUis
                .filter { !it.read && (now - it.createdAtMillis) < 90_000L }
                .maxByOrNull { it.createdAtMillis }
            remoteNotifUis.forEach { alertedRemoteNotifIds.add(it.id) }
            if (recentUnread != null) {
                dispatchHeadsUp(recentUnread)
            }
        } else {
            val newlyArrived = remoteNotifUis
                .filter { !it.read && !alertedRemoteNotifIds.contains(it.id) }
                .sortedBy { it.createdAtMillis }
            newlyArrived.forEach { notif ->
                alertedRemoteNotifIds.add(notif.id)
                dispatchHeadsUp(notif)
            }
        }

        val knownIds = baselineCommunityVideoIds
        if (knownIds == null) {
            baselineCommunityVideoIds = communityItems.map { it.id }.toMutableSet()
        } else {
            val freshPosts = communityItems.filter { post ->
                post.id !in knownIds &&
                    post.id !in alertedPostIds &&
                    post.userId != currentUserId &&
                    followingIds.contains(post.userId)
            }.sortedBy { it.createdAtMillis }

            communityItems.forEach { knownIds.add(it.id) }

            freshPosts.forEach { post ->
                alertedPostIds.add(post.id)
                val bodyPrefix = if (post.isPhoto) {
                    "amechapisha picha mpya"
                } else {
                    "amechapisha video mpya"
                }
                val preview = if (post.caption.isNotBlank()) {
                    "$bodyPrefix: ${post.caption.take(60)}"
                } else {
                    bodyPrefix
                }
                val alert = NgoniNotificationUi(
                    id = "post_${post.id}",
                    type = NgoniNotificationType.POST,
                    actorId = post.userId,
                    actorUsername = post.authorUsername,
                    actorDisplayName = post.authorDisplayName,
                    actorColorHex = post.authorColorHex,
                    actorAvatarUri = post.authorAvatarUri,
                    targetId = post.id,
                    previewText = preview,
                    read = false,
                    createdAtMillis = post.createdAtMillis,
                    isLocalPostAlert = true,
                    isPhotoPost = post.isPhoto
                )
                localPostAlerts.value = (listOf(alert) + localPostAlerts.value).take(30)
                dispatchHeadsUp(alert)
            }
        }
    }

    private fun dispatchHeadsUp(notification: NgoniNotificationUi) {
        _activeHeadsUpBanner.value = notification
        val ctx = appContext
        if (ctx != null) {
            NgoniNotificationManager.showHeadsUpNotification(ctx, notification)
        }
    }

    fun dismissHeadsUpBanner() {
        _activeHeadsUpBanner.value = null
    }

    fun markNotificationRead(notification: NgoniNotificationUi) {
        if (notification.isLocalPostAlert) {
            localPostAlerts.value = localPostAlerts.value.map {
                if (it.id == notification.id) it.copy(read = true) else it
            }
        } else if (!notification.read) {
            viewModelScope.launch {
                repository.markNotificationRead(notification.id)
            }
        }
    }

    fun markAllNotificationsRead() {
        val currentData = (uiState.value as? UiState.Success)?.data ?: return
        localPostAlerts.value = localPostAlerts.value.map { it.copy(read = true) }
        val remoteIds = currentData.notifications
            .filter { !it.isLocalPostAlert && !it.read }
            .map { it.id }
        if (remoteIds.isNotEmpty()) {
            viewModelScope.launch {
                repository.markAllNotificationsRead(remoteIds)
            }
        }
    }

    fun clearAllNotifications() {
        val currentData = (uiState.value as? UiState.Success)?.data ?: return
        localPostAlerts.value = emptyList()
        _activeHeadsUpBanner.value = null
        val remoteIds = currentData.notifications
            .filter { !it.isLocalPostAlert }
            .map { it.id }
        if (remoteIds.isNotEmpty()) {
            viewModelScope.launch {
                repository.clearAllNotifications(remoteIds)
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun clearError() {
        _actionError.value = null
    }

    fun createProfile(username: String, displayName: String) {
        val current = (uiState.value as? UiState.Success)?.data
        val taken = current?.allCreators?.map { it.username.lowercase() }?.toSet() ?: emptySet()
        viewModelScope.launch {
            _isSubmitting.value = true
            _actionError.value = null
            repository.createProfile(username, displayName, taken)
                .onFailure { err ->
                    _actionError.value = err.message ?: "Imeshindikana kutengeneza wasifu."
                }
            _isSubmitting.value = false
        }
    }

    fun updateProfile(
        displayName: String,
        bio: String,
        avatarColorHex: String? = null,
        newAvatarUri: Uri? = null,
        clearAvatarPhoto: Boolean = false
    ) {
        val myProfile = (uiState.value as? UiState.Success)?.data?.myProfile ?: return
        viewModelScope.launch {
            _isSubmitting.value = true
            repository.updateProfile(
                displayNameInput = displayName,
                bioInput = bio,
                avatarColorHexInput = avatarColorHex ?: myProfile.avatarColorHex,
                newAvatarUri = newAvatarUri,
                clearAvatarPhoto = clearAvatarPhoto,
                currentAvatarUri = myProfile.avatarUri,
                fallbackUsername = myProfile.username
            )
                .onSuccess { _toastMessage.value = "Wasifu umesasishwa ✨" }
                .onFailure { err -> _actionError.value = err.message ?: "Imeshindikana kuhifadhi." }
            _isSubmitting.value = false
        }
    }

    fun publishVideo(
        pickedUri: Uri,
        caption: String,
        mediaType: String = NgoniMediaType.VIDEO,
        onPublished: () -> Unit
    ) {
        val myProfile = (uiState.value as? UiState.Success)?.data?.myProfile ?: return
        viewModelScope.launch {
            _isSubmitting.value = true
            _actionError.value = null
            repository.publishVideo(pickedUri, caption, myProfile, mediaType)
                .onSuccess {
                    _toastMessage.value = if (mediaType == NgoniMediaType.IMAGE) {
                        "Picha imepakiwa! 🎉"
                    } else {
                        "Video imepakiwa! 🎉"
                    }
                    _feedScrollToTopTrigger.value += 1
                    onPublished()
                }
                .onFailure { err ->
                    _actionError.value = err.message ?: "Imeshindikana kupakia chapisho."
                }
            _isSubmitting.value = false
        }
    }

    fun deletePost(video: NgoniVideoItem) {
        if (!video.communityPost || video.userId != currentUserId) return
        viewModelScope.launch {
            repository.deletePost(video.id)
                .onSuccess { _toastMessage.value = "Chapisho limefutwa" }
                .onFailure { err -> _toastMessage.value = err.message ?: "Imeshindikana kufuta." }
        }
    }

    fun toggleLike(video: NgoniVideoItem) {
        viewModelScope.launch {
            repository.toggleLike(
                videoId = video.id,
                currentlyLiked = video.likedByMe,
                isCommunityVideo = video.communityPost,
                currentLikesCount = video.likesCount
            ).onFailure { err ->
                _toastMessage.value = err.message ?: "Imeshindikana kupenda chapisho."
            }
        }
    }

    fun addComment(video: NgoniVideoItem, text: String) {
        val myProfile = (uiState.value as? UiState.Success)?.data?.myProfile ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.addComment(
                videoId = video.id,
                textInput = text,
                authorProfile = myProfile,
                isCommunityVideo = video.communityPost
            ).onFailure { err ->
                _toastMessage.value = err.message ?: "Imeshindikana kutuma maoni."
            }
        }
    }

    fun toggleFollow(targetUserId: String, currentlyFollowing: Boolean) {
        if (targetUserId == currentUserId) return
        val myProfile = (uiState.value as? UiState.Success)?.data?.myProfile
        viewModelScope.launch {
            repository.toggleFollow(targetUserId, currentlyFollowing, myProfile)
                .onFailure { err ->
                    _toastMessage.value = err.message ?: "Imeshindikana kusasisha ufuatiliaji."
                }
        }
    }

    fun recordShare(video: NgoniVideoItem) {
        if (video.communityPost) {
            viewModelScope.launch {
                repository.recordShare(video.id)
            }
        } else {
            seedShareIncrements.value = seedShareIncrements.value.toMutableMap().apply {
                put(video.id, (this[video.id] ?: 0L) + 1L)
            }
        }
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    private companion object {
        const val TAG = "NgoniVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}

private typealias VideoPostListItem = com.example.model.VideoPost
