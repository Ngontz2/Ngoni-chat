package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.NgoniRepository
import com.example.data.NgoniSeedData
import com.example.model.CreatorProfile
import com.example.model.NgoniCreatorUi
import com.example.model.NgoniVideoItem
import com.example.model.UiState
import com.example.model.VideoPost
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class UserProfileData(
    val profileUserId: String,
    val isCurrentUser: Boolean,
    val creator: NgoniCreatorUi?,
    val uploadedVideos: List<NgoniVideoItem>
)

class UserProfileViewModel(
    private val repository: NgoniRepository,
    private val currentUserId: String,
    private val targetUserId: String
) : ViewModel() {

    val uiState: StateFlow<UiState<UserProfileData>> = combine(
        repository.observeUserProfile(targetUserId),
        repository.observeUserVideos(targetUserId),
        repository.observeUserLikes(currentUserId),
        repository.observeUserFollows(currentUserId)
    ) { remoteProfile, remoteVideos, userLikes, userFollows ->
        buildUserProfileData(
            remoteProfile = remoteProfile,
            remoteVideos = remoteVideos,
            likedIds = userLikes.map { it.videoId.ifBlank { it.id } }.toSet(),
            followingIds = userFollows.map { it.targetUserId.ifBlank { it.id } }.toSet()
        )
    }
        .map<UserProfileData, UiState<UserProfileData>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing user profile $targetUserId", rootError)
            emit(UiState.Error(rootError.message ?: "Imeshindikana kupakia wasifu."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private fun buildUserProfileData(
        remoteProfile: CreatorProfile?,
        remoteVideos: List<VideoPost>,
        likedIds: Set<String>,
        followingIds: Set<String>
    ): UserProfileData {
        val isFollowing = followingIds.contains(targetUserId)

        val communityVideos = remoteVideos.map { v ->
            val id = v.id
            val createdMs = v.createdAt?.toDate()?.time ?: System.currentTimeMillis()
            NgoniVideoItem(
                id = id,
                userId = v.userId,
                authorUsername = v.authorUsername,
                authorDisplayName = remoteProfile?.displayName?.ifBlank { v.authorDisplayName }
                    ?: v.authorDisplayName,
                authorColorHex = remoteProfile?.avatarColorHex ?: v.authorColorHex,
                authorAvatarUri = remoteProfile?.avatarUri ?: "",
                videoUri = v.videoUri,
                mediaType = v.mediaType.ifBlank { com.example.model.NgoniMediaType.VIDEO },
                caption = v.caption,
                tags = v.tags,
                likesCount = v.likesCount.coerceAtLeast(0L),
                commentsCount = v.commentsCount.coerceAtLeast(0L),
                sharesCount = v.sharesCount.coerceAtLeast(0L),
                createdAtMillis = createdMs,
                likedByMe = likedIds.contains(id),
                followingAuthor = isFollowing,
                communityPost = true
            )
        }

        val seedVideos = NgoniSeedData.videos
            .filter { it.userId == targetUserId }
            .map { seed ->
                NgoniSeedData.toSeedVideoItem(
                    seed = seed,
                    likedByMe = likedIds.contains(seed.id),
                    followingAuthor = isFollowing,
                    extraCommentsCount = 0L,
                    extraSharesCount = 0L
                )
            }

        val allUserVideos = (communityVideos + seedVideos)
            .sortedByDescending { it.createdAtMillis }

        val totalLikes = allUserVideos.sumOf { it.likesCount }

        val creatorUi = when {
            remoteProfile != null -> {
                NgoniCreatorUi(
                    userId = remoteProfile.userId.ifBlank { targetUserId },
                    username = remoteProfile.username,
                    displayName = remoteProfile.displayName,
                    bio = remoteProfile.bio,
                    avatarColorHex = remoteProfile.avatarColorHex,
                    avatarUri = remoteProfile.avatarUri,
                    followersCount = if (isFollowing) 1L else 0L,
                    followingCount = if (targetUserId == currentUserId) followingIds.size.toLong() else 0L,
                    totalLikesCount = totalLikes,
                    followedByMe = isFollowing
                )
            }
            else -> {
                NgoniSeedData.creators.firstOrNull { it.userId == targetUserId }?.let { seed ->
                    NgoniSeedData.toSeedCreatorUi(
                        seed = seed,
                        followedByMe = isFollowing,
                        totalLikesCount = totalLikes
                    )
                }
            }
        }

        return UserProfileData(
            profileUserId = targetUserId,
            isCurrentUser = targetUserId == currentUserId,
            creator = creatorUi,
            uploadedVideos = allUserVideos
        )
    }

    private companion object {
        const val TAG = "UserProfileVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
