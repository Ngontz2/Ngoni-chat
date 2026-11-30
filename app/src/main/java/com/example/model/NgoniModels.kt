package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

object NgoniMediaType {
    const val VIDEO = "video"
    const val IMAGE = "image"
}

@Keep
@IgnoreExtraProperties
data class CreatorProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val displayName: String = "",
    val bio: String = "",
    val avatarColorHex: String = "#FFC145",
    val avatarUri: String = "",
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "username" to username,
        "displayName" to displayName,
        "bio" to bio,
        "avatarColorHex" to avatarColorHex,
        "avatarUri" to avatarUri,
        "visibility" to "public",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class VideoPost(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorUsername: String = "",
    val authorDisplayName: String = "",
    val authorColorHex: String = "#FFC145",
    val videoUri: String = "",
    val mediaType: String = NgoniMediaType.VIDEO,
    val caption: String = "",
    val tags: List<String> = emptyList(),
    val visibility: String = "public",
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val sharesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "authorUsername" to authorUsername,
        "authorDisplayName" to authorDisplayName,
        "authorColorHex" to authorColorHex,
        "videoUri" to videoUri,
        "mediaType" to mediaType,
        "caption" to caption,
        "tags" to tags.take(10),
        "visibility" to "public",
        "likesCount" to 0L,
        "commentsCount" to 0L,
        "sharesCount" to 0L,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class VideoComment(
    @DocumentId val id: String = "",
    val videoId: String = "",
    val userId: String = "",
    val authorUsername: String = "",
    val authorColorHex: String = "#FFC145",
    val text: String = "",
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "videoId" to videoId,
        "userId" to userId,
        "authorUsername" to authorUsername,
        "authorColorHex" to authorColorHex,
        "text" to text,
        "visibility" to "public",
        "createdAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class UserLike(
    @DocumentId val id: String = "",
    val videoId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserFollow(
    @DocumentId val id: String = "",
    val targetUserId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

object NgoniNotificationType {
    const val FOLLOW = "follow"
    const val POST = "post"
}

@Keep
@IgnoreExtraProperties
data class CreatorNotification(
    @DocumentId val id: String = "",
    val recipientId: String = "",
    val actorId: String = "",
    val actorUsername: String = "",
    val actorDisplayName: String = "",
    val actorColorHex: String = "#FFC145",
    val actorAvatarUri: String = "",
    val type: String = NgoniNotificationType.FOLLOW,
    val targetId: String = "",
    val previewText: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "recipientId" to recipientId,
        "actorId" to actorId,
        "actorUsername" to actorUsername,
        "actorDisplayName" to actorDisplayName,
        "actorColorHex" to actorColorHex,
        "actorAvatarUri" to actorAvatarUri,
        "type" to type,
        "targetId" to targetId,
        "previewText" to previewText,
        "read" to false,
        "createdAt" to FieldValue.serverTimestamp()
    )
}

data class NgoniNotificationUi(
    val id: String,
    val type: String,
    val actorId: String,
    val actorUsername: String,
    val actorDisplayName: String,
    val actorColorHex: String,
    val actorAvatarUri: String = "",
    val targetId: String,
    val previewText: String,
    val read: Boolean,
    val createdAtMillis: Long,
    val isLocalPostAlert: Boolean = false,
    val isPhotoPost: Boolean = false
)

data class NgoniVideoItem(
    val id: String,
    val userId: String,
    val authorUsername: String,
    val authorDisplayName: String,
    val authorColorHex: String,
    val authorAvatarUri: String = "",
    val videoUri: String,
    val mediaType: String = NgoniMediaType.VIDEO,
    val caption: String,
    val tags: List<String>,
    val likesCount: Long,
    val commentsCount: Long,
    val sharesCount: Long,
    val createdAtMillis: Long,
    val likedByMe: Boolean,
    val followingAuthor: Boolean,
    val communityPost: Boolean
) {
    val isPhoto: Boolean get() = mediaType == NgoniMediaType.IMAGE
}

data class NgoniCreatorUi(
    val userId: String,
    val username: String,
    val displayName: String,
    val bio: String,
    val avatarColorHex: String,
    val avatarUri: String = "",
    val followersCount: Long,
    val followingCount: Long,
    val totalLikesCount: Long,
    val followedByMe: Boolean
)

data class NgoniCommentUi(
    val id: String,
    val videoId: String,
    val userId: String,
    val authorUsername: String,
    val authorColorHex: String,
    val authorAvatarUri: String = "",
    val text: String,
    val createdAtMillis: Long
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

object NgoniValidation {
    private val usernameRegex = Regex("^[a-z0-9_.]{3,20}$")
    private val hashtagRegex = Regex("#([\\p{L}\\p{N}_]+)")

    fun normalizeUsername(raw: String): String =
        raw.trim().lowercase().removePrefix("@")

    fun validUsername(username: String): Boolean =
        usernameRegex.matches(username)

    fun extractTags(text: String): List<String> =
        hashtagRegex.findAll(text)
            .map { it.groupValues[1].lowercase() }
            .distinct()
            .take(10)
            .toList()

    fun suggestUsernames(displayName: String): List<String> {
        val base = displayName
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), ".")
            .trim('.')
            .take(14)
            .ifBlank { "ngoni" }
        val candidates = listOf(
            base,
            "${base.take(12)}.tz",
            "${base.take(11)}_ngoni"
        ).map { normalizeUsername(it) }.distinct().filter { validUsername(it) }
        return candidates.ifEmpty { listOf("ngoni.star", "amani.tz") }
    }
}
