package com.example.data

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import com.example.R
import com.example.model.CreatorNotification
import com.example.model.CreatorProfile
import com.example.model.NgoniNotificationType
import com.example.model.NgoniValidation
import com.example.model.UserFollow
import com.example.model.UserLike
import com.example.model.VideoComment
import com.example.model.VideoPost
import com.example.ui.theme.AvatarPaletteHex
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class NgoniRepository(
    private val db: FirebaseFirestore,
    private val videosDir: File? = null,
    private val contentResolver: ContentResolver? = null,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        videosDir = File(context.applicationContext.filesDir, "ngoni_videos"),
        contentResolver = context.applicationContext.contentResolver
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Ingia kwanza kwa akaunti ya Google.")
    }

    private fun <T> guardedStream(path: String, stream: () -> Flow<T>): Flow<T> = flow {
        val uid = requireUserId()
        emitAll(
            stream().catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                throw error
            }
        )
    }

    fun observeProfiles(): Flow<List<CreatorProfile>> = guardedStream("profiles") {
        db.collection("profiles")
            .whereEqualTo("visibility", "public")
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    CreatorProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
    }

    fun observeVideos(): Flow<List<VideoPost>> = guardedStream("videos") {
        db.collection("videos")
            .whereEqualTo("visibility", "public")
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    VideoPost::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
    }

    fun observeUserProfile(userId: String): Flow<CreatorProfile?> =
        guardedStream("profiles/$userId") {
            require(userId.isNotBlank()) { "User ID must not be blank" }
            db.collection("profiles").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(
                            CreatorProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
        }

    fun observeUserVideos(userId: String): Flow<List<VideoPost>> =
        guardedStream("videos?userId=$userId") {
            require(userId.isNotBlank()) { "User ID must not be blank" }
            db.collection("videos")
                .whereEqualTo("visibility", "public")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        VideoPost::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
        }

    fun observeComments(): Flow<List<VideoComment>> = guardedStream("comments") {
        db.collection("comments")
            .whereEqualTo("visibility", "public")
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    VideoComment::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
    }

    fun observeUserLikes(userId: String): Flow<List<UserLike>> =
        guardedStream("users/$userId/likes") {
            require(userId.isNotBlank()) { "User ID must not be blank" }
            db.collection("users").document(userId).collection("likes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        UserLike::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
        }

    fun observeUserFollows(userId: String): Flow<List<UserFollow>> =
        guardedStream("users/$userId/follows") {
            require(userId.isNotBlank()) { "User ID must not be blank" }
            db.collection("users").document(userId).collection("follows")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        UserFollow::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
        }

    fun observeNotifications(userId: String): Flow<List<CreatorNotification>> =
        guardedStream("users/$userId/notifications") {
            require(userId.isNotBlank()) { "User ID must not be blank" }
            db.collection("users").document(userId).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CreatorNotification::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
        }

    suspend fun createProfile(
        usernameInput: String,
        displayNameInput: String,
        existingUsernames: Set<String>
    ): Result<Unit> {
        var docPath = "profiles"
        return try {
            val uid = requireUserId()
            val username = NgoniValidation.normalizeUsername(usernameInput)
            require(NgoniValidation.validUsername(username)) {
                "Jina la mtumiaji liwe na herufi 3–20 (a-z, 0-9, _ au .)."
            }
            require(!existingUsernames.contains(username)) {
                "Jina hili tayari limechukuliwa."
            }
            val displayName = displayNameInput.trim().take(30).ifBlank { username }
            val colorHex = AvatarPaletteHex[Math.abs(uid.hashCode()) % AvatarPaletteHex.size]

            val docRef = db.collection("profiles").document(uid)
            docPath = docRef.path
            val profile = CreatorProfile(
                userId = uid,
                username = username,
                displayName = displayName,
                bio = "",
                avatarColorHex = colorHex,
                visibility = "public"
            )
            docRef.set(profile.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        displayNameInput: String,
        bioInput: String,
        avatarColorHexInput: String,
        newAvatarUri: Uri?,
        clearAvatarPhoto: Boolean,
        currentAvatarUri: String,
        fallbackUsername: String
    ): Result<Unit> {
        var docPath = "profiles"
        return try {
            val uid = requireUserId()
            val displayName = displayNameInput.trim().take(30).ifBlank { fallbackUsername.ifBlank { "Mtumiaji" } }
            val bio = bioInput.trim().take(120)
            val colorHex = if (Regex("^#[0-9A-Fa-f]{6}$").matches(avatarColorHexInput)) {
                avatarColorHexInput
            } else {
                AvatarPaletteHex.first()
            }
            val finalAvatarUri = when {
                clearAvatarPhoto -> ""
                newAvatarUri != null -> copyMediaToAppStorage(
                    sourceUri = newAvatarUri,
                    subFolder = "ngoni_avatars",
                    fileName = "avatar_${uid}_${UUID.randomUUID().toString().replace("-", "").take(8)}.jpg"
                ).toString()
                else -> currentAvatarUri.take(600)
            }

            val docRef = db.collection("profiles").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "displayName" to displayName,
                    "bio" to bio,
                    "avatarColorHex" to colorHex,
                    "avatarUri" to finalAvatarUri,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun publishVideo(
        pickedUri: Uri,
        captionInput: String,
        authorProfile: CreatorProfile,
        mediaTypeInput: String = com.example.model.NgoniMediaType.VIDEO
    ): Result<String> {
        var docPath = "videos"
        return try {
            val uid = requireUserId()
            val postId = "vid_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val detectedMime = runCatching { contentResolver?.getType(pickedUri) }.getOrNull().orEmpty()
            val resolvedType = when {
                mediaTypeInput == com.example.model.NgoniMediaType.IMAGE -> com.example.model.NgoniMediaType.IMAGE
                detectedMime.startsWith("image/") -> com.example.model.NgoniMediaType.IMAGE
                else -> com.example.model.NgoniMediaType.VIDEO
            }
            val ext = if (resolvedType == com.example.model.NgoniMediaType.IMAGE) "jpg" else "mp4"
            val localUri = copyMediaToAppStorage(
                sourceUri = pickedUri,
                subFolder = "ngoni_videos",
                fileName = "$postId.$ext"
            )
            val caption = captionInput.trim().take(150)
            val tags = NgoniValidation.extractTags(caption)

            val docRef = db.collection("videos").document(postId)
            docPath = docRef.path
            val post = VideoPost(
                userId = uid,
                authorUsername = authorProfile.username,
                authorDisplayName = authorProfile.displayName.ifBlank { authorProfile.username },
                authorColorHex = authorProfile.avatarColorHex,
                videoUri = localUri.toString(),
                mediaType = resolvedType,
                caption = caption,
                tags = tags,
                visibility = "public",
                likesCount = 0L,
                commentsCount = 0L,
                sharesCount = 0L
            )
            docRef.set(post.toCreateMap()).await()
            Result.success(postId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePost(videoId: String): Result<Unit> {
        var docPath = "videos/$videoId"
        return try {
            requireUserId()
            require(videoId.isNotBlank()) { "Video ID must not be blank" }
            val docRef = db.collection("videos").document(videoId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun copyMediaToAppStorage(
        sourceUri: Uri,
        subFolder: String,
        fileName: String
    ): Uri = withContext(Dispatchers.IO) {
        val resolver = contentResolver
        val baseDir = videosDir?.parentFile
        if (resolver == null || baseDir == null) {
            return@withContext sourceUri
        }
        val targetDir = File(baseDir, subFolder)
        if (!targetDir.exists()) {
            targetDir.mkdirs()
        }
        val destFile = File(targetDir, fileName)
        resolver.openInputStream(sourceUri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: throw IllegalStateException("Imeshindikana kusoma faili ulilochagua.")
        Uri.fromFile(destFile)
    }

    suspend fun toggleLike(
        videoId: String,
        currentlyLiked: Boolean,
        isCommunityVideo: Boolean,
        currentLikesCount: Long
    ): Result<Unit> {
        var path = "users/likes/$videoId"
        return try {
            val uid = requireUserId()
            require(videoId.isNotBlank()) { "Video ID must not be blank" }
            val likeRef = db.collection("users").document(uid)
                .collection("likes").document(videoId)
            path = likeRef.path

            if (currentlyLiked) {
                likeRef.delete().await()
            } else {
                likeRef.set(
                    mapOf(
                        "videoId" to videoId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            if (isCommunityVideo) {
                val delta = if (currentlyLiked) {
                    if (currentLikesCount > 0L) -1L else 0L
                } else {
                    1L
                }
                if (delta != 0L) {
                    val videoRef = db.collection("videos").document(videoId)
                    path = videoRef.path
                    videoRef.update(
                        mapOf(
                            "likesCount" to FieldValue.increment(delta),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addComment(
        videoId: String,
        textInput: String,
        authorProfile: CreatorProfile,
        isCommunityVideo: Boolean
    ): Result<Unit> {
        var path = "comments"
        return try {
            val uid = requireUserId()
            val text = textInput.trim().take(200)
            require(text.isNotEmpty()) { "Maoni hayawezi kuwa tupu." }
            require(videoId.isNotBlank()) { "Video ID must not be blank" }

            val commentId = "c_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val docRef = db.collection("comments").document(commentId)
            path = docRef.path
            val comment = VideoComment(
                videoId = videoId,
                userId = uid,
                authorUsername = authorProfile.username,
                authorColorHex = authorProfile.avatarColorHex,
                text = text,
                visibility = "public"
            )
            docRef.set(comment.toCreateMap()).await()

            if (isCommunityVideo) {
                val videoRef = db.collection("videos").document(videoId)
                path = videoRef.path
                videoRef.update(
                    mapOf(
                        "commentsCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFollow(
        targetUserId: String,
        currentlyFollowing: Boolean,
        actorProfile: CreatorProfile? = null
    ): Result<Unit> {
        var path = "users/follows/$targetUserId"
        return try {
            val uid = requireUserId()
            require(targetUserId.isNotBlank() && targetUserId != uid) {
                "Mtumiaji si sahihi."
            }
            val followRef = db.collection("users").document(uid)
                .collection("follows").document(targetUserId)
            path = followRef.path

            if (currentlyFollowing) {
                followRef.delete().await()
            } else {
                followRef.set(
                    mapOf(
                        "targetUserId" to targetUserId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()

                if (actorProfile != null && actorProfile.username.length >= 3) {
                    val notifId = "n_${UUID.randomUUID().toString().replace("-", "").take(16)}"
                    val notifRef = db.collection("users").document(targetUserId)
                        .collection("notifications").document(notifId)
                    val notification = CreatorNotification(
                        recipientId = targetUserId,
                        actorId = uid,
                        actorUsername = actorProfile.username,
                        actorDisplayName = actorProfile.displayName.ifBlank { actorProfile.username },
                        actorColorHex = actorProfile.avatarColorHex,
                        actorAvatarUri = actorProfile.avatarUri,
                        type = NgoniNotificationType.FOLLOW,
                        targetId = uid,
                        previewText = "ameanza kukufollow kwenye Ngoni",
                        read = false
                    )
                    runCatching { notifRef.set(notification.toCreateMap()).await() }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        var path = "users/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            require(notificationId.isNotBlank())
            val docRef = db.collection("users").document(uid)
                .collection("notifications").document(notificationId)
            path = docRef.path
            docRef.update(mapOf("read" to true)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(notificationIds: List<String>): Result<Unit> {
        var path = "users/notifications"
        return try {
            val uid = requireUserId()
            if (notificationIds.isEmpty()) return Result.success(Unit)
            val batch = db.batch()
            val col = db.collection("users").document(uid).collection("notifications")
            path = col.path
            notificationIds.distinct().forEach { id ->
                batch.update(col.document(id), mapOf("read" to true))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearAllNotifications(notificationIds: List<String>): Result<Unit> {
        var path = "users/notifications"
        return try {
            val uid = requireUserId()
            if (notificationIds.isEmpty()) return Result.success(Unit)
            val batch = db.batch()
            val col = db.collection("users").document(uid).collection("notifications")
            path = col.path
            notificationIds.distinct().forEach { id ->
                batch.delete(col.document(id))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun recordShare(videoId: String): Result<Unit> {
        var path = "videos/$videoId"
        return try {
            requireUserId()
            val videoRef = db.collection("videos").document(videoId)
            path = videoRef.path
            videoRef.update(
                mapOf(
                    "sharesCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
