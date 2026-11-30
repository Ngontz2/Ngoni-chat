package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.NgoniRepository
import com.example.model.NgoniCreatorUi
import com.example.model.NgoniVideoItem
import com.example.model.UiState
import com.example.ui.UserProfileData
import com.example.ui.UserProfileViewModel
import com.example.ui.screens.UploadQuickMode
import com.example.ui.theme.NgoniBg
import com.example.ui.theme.NgoniDarkInk
import com.example.ui.theme.NgoniGold
import com.example.ui.theme.NgoniGreen
import com.example.ui.theme.NgoniLine
import com.example.ui.theme.NgoniMuted
import com.example.ui.theme.NgoniRed
import com.example.ui.theme.NgoniSurface
import com.example.ui.theme.NgoniSurfaceVariant
import com.example.ui.theme.NgoniText
import com.example.ui.theme.parseHexColor

private enum class ProfilePostFilter { ALL, VIDEOS, PHOTOS }

@Composable
fun UserProfileComponent(
    targetUserId: String,
    currentUserId: String,
    bottomContentInset: Dp,
    onBack: (() -> Unit)?,
    onEditProfile: (
        displayName: String,
        bio: String,
        avatarColorHex: String,
        newAvatarUri: Uri?,
        clearAvatarPhoto: Boolean
    ) -> Unit,
    onToggleFollow: (String, Boolean) -> Unit,
    onLogout: () -> Unit,
    onOpenUpload: (UploadQuickMode?) -> Unit,
    onDeletePost: (NgoniVideoItem) -> Unit,
    onOpenVideos: (List<NgoniVideoItem>, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: UserProfileViewModel = viewModel(
        key = "${currentUserId}_profile_$targetUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                UserProfileViewModel(
                    repository = NgoniRepository(app),
                    currentUserId = currentUserId,
                    targetUserId = targetUserId
                )
            }
        }
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NgoniBg)
            .statusBarsPadding()
            .testTag("user_profile_component"),
        contentAlignment = Alignment.TopCenter
    ) {
        when (val s = state) {
            UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (onBack != null) {
                        ProfileBackButton(onBack, Modifier.align(Alignment.TopStart))
                    }
                    CircularProgressIndicator(
                        color = NgoniGold,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (onBack != null) {
                        ProfileBackButton(onBack, Modifier.align(Alignment.TopStart))
                    }
                    Text(
                        text = s.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = NgoniRed,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                    )
                }
            }

            is UiState.Success -> {
                UserProfileContent(
                    data = s.data,
                    bottomContentInset = bottomContentInset,
                    onBack = onBack,
                    onEditProfile = onEditProfile,
                    onToggleFollow = onToggleFollow,
                    onLogout = onLogout,
                    onOpenUpload = onOpenUpload,
                    onDeletePost = onDeletePost,
                    onOpenVideos = onOpenVideos
                )
            }
        }
    }
}

@Composable
private fun ProfileBackButton(onBack: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = onBack,
        modifier = modifier
            .padding(8.dp)
            .testTag("profile_back_button")
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.action_back),
            tint = NgoniText
        )
    }
}

@Composable
private fun UserProfileContent(
    data: UserProfileData,
    bottomContentInset: Dp,
    onBack: (() -> Unit)?,
    onEditProfile: (String, String, String, Uri?, Boolean) -> Unit,
    onToggleFollow: (String, Boolean) -> Unit,
    onLogout: () -> Unit,
    onOpenUpload: (UploadQuickMode?) -> Unit,
    onDeletePost: (NgoniVideoItem) -> Unit,
    onOpenVideos: (List<NgoniVideoItem>, Int) -> Unit
) {
    val creator: NgoniCreatorUi? = data.creator
    var showEditSheet by remember { mutableStateOf(false) }
    var showListView by remember { mutableStateOf(true) }
    var postFilter by remember { mutableStateOf(ProfilePostFilter.ALL) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var postPendingDelete by remember { mutableStateOf<NgoniVideoItem?>(null) }

    if (creator == null) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (onBack != null) {
                ProfileBackButton(onBack, Modifier.align(Alignment.TopStart))
            }
            Text(
                text = "Mtumiaji hajapatikana.",
                style = MaterialTheme.typography.bodyLarge,
                color = NgoniMuted,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        return
    }

    val filteredPosts = remember(data.uploadedVideos, postFilter) {
        when (postFilter) {
            ProfilePostFilter.ALL -> data.uploadedVideos
            ProfilePostFilter.VIDEOS -> data.uploadedVideos.filter { !it.isPhoto }
            ProfilePostFilter.PHOTOS -> data.uploadedVideos.filter { it.isPhoto }
        }
    }

    val accentColor = parseHexColor(creator.avatarColorHex, NgoniGold)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp)
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomContentInset + 24.dp)
    ) {
        // Header with subtle radial glow & top action buttons
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(accentColor.copy(alpha = 0.14f), NgoniSurface)
                    )
                )
                .border(1.dp, NgoniLine, RoundedCornerShape(24.dp))
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .testTag("profile_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = NgoniText
                    )
                }
            }

            if (data.isCurrentUser) {
                IconButton(
                    onClick = { showLogoutConfirm = true },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("profile_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = stringResource(R.string.logout),
                        tint = NgoniMuted
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .let { mod ->
                            if (data.isCurrentUser) {
                                mod.clickable { showEditSheet = true }
                            } else {
                                mod
                            }
                        }
                        .testTag("profile_avatar_box"),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    CreatorAvatar(
                        displayName = creator.displayName,
                        username = creator.username,
                        colorHex = creator.avatarColorHex,
                        avatarUri = creator.avatarUri,
                        size = 94.dp
                    )
                    if (data.isCurrentUser) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(NgoniGold)
                                .border(2.dp, NgoniSurface, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhotoCamera,
                                contentDescription = stringResource(R.string.edit_profile_photo),
                                tint = NgoniDarkInk,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "@${creator.username}",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = NgoniText,
                    modifier = Modifier.testTag("profile_username")
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = creator.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NgoniMuted,
                    modifier = Modifier.testTag("profile_display_name")
                )

                if (creator.bio.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = creator.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NgoniText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .widthIn(max = 320.dp)
                            .let { mod ->
                                if (data.isCurrentUser) mod.clickable { showEditSheet = true } else mod
                            }
                            .testTag("profile_bio")
                    )
                } else if (data.isCurrentUser) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = NgoniSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { showEditSheet = true }
                            .testTag("profile_add_bio_prompt")
                    ) {
                        Text(
                            text = stringResource(R.string.bio_empty_prompt),
                            style = MaterialTheme.typography.bodySmall,
                            color = NgoniGold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NgoniBg.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NgoniLine, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatColumn(fmtCount(creator.followingCount), stringResource(R.string.stat_following))
                        StatColumn(fmtCount(creator.followersCount), stringResource(R.string.stat_followers))
                        StatColumn(fmtCount(creator.totalLikesCount), stringResource(R.string.stat_likes))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (data.isCurrentUser) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showEditSheet = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NgoniSurfaceVariant,
                                contentColor = NgoniText
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("profile_edit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                tint = NgoniGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.edit_profile),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        GradientPrimaryButton(
                            text = "+ ${stringResource(R.string.nav_upload)}",
                            onClick = { onOpenUpload(null) },
                            modifier = Modifier
                                .weight(0.8f)
                                .height(48.dp),
                            testTag = "profile_quick_upload_button"
                        )
                    }
                } else {
                    if (creator.followedByMe) {
                        Button(
                            onClick = { onToggleFollow(creator.userId, true) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NgoniSurfaceVariant,
                                contentColor = NgoniText
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .widthIn(min = 160.dp)
                                .testTag("profile_follow_button")
                        ) {
                            Text(stringResource(R.string.action_following))
                        }
                    } else {
                        GradientPrimaryButton(
                            text = stringResource(R.string.action_follow),
                            onClick = { onToggleFollow(creator.userId, false) },
                            modifier = Modifier.width(160.dp),
                            testTag = "profile_follow_button"
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Filter & view bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChipPill(
                    label = "${stringResource(R.string.filter_all)} (${data.uploadedVideos.size})",
                    selected = postFilter == ProfilePostFilter.ALL,
                    onClick = { postFilter = ProfilePostFilter.ALL }
                )
                FilterChipPill(
                    label = stringResource(R.string.filter_videos),
                    selected = postFilter == ProfilePostFilter.VIDEOS,
                    onClick = { postFilter = ProfilePostFilter.VIDEOS }
                )
                FilterChipPill(
                    label = stringResource(R.string.filter_photos),
                    selected = postFilter == ProfilePostFilter.PHOTOS,
                    onClick = { postFilter = ProfilePostFilter.PHOTOS }
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(
                    onClick = { showListView = true },
                    modifier = Modifier.testTag("profile_view_list")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ViewList,
                        contentDescription = "Orodha",
                        tint = if (showListView) NgoniGold else NgoniMuted
                    )
                }
                IconButton(
                    onClick = { showListView = false },
                    modifier = Modifier.testTag("profile_view_grid")
                ) {
                    Icon(
                        imageVector = Icons.Filled.GridView,
                        contentDescription = "Gridi",
                        tint = if (!showListView) NgoniGold else NgoniMuted
                    )
                }
            }
        }

        if (filteredPosts.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = NgoniSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NgoniLine, RoundedCornerShape(18.dp))
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(vertical = 28.dp, horizontal = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Movie,
                        contentDescription = null,
                        tint = NgoniMuted,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = if (data.isCurrentUser && data.uploadedVideos.isEmpty()) {
                            stringResource(R.string.empty_my_videos)
                        } else {
                            stringResource(R.string.empty_videos)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = NgoniMuted,
                        textAlign = TextAlign.Center
                    )
                    if (data.isCurrentUser) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onOpenUpload(UploadQuickMode.VIDEO) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NgoniGold,
                                    contentColor = NgoniDarkInk
                                ),
                                modifier = Modifier.testTag("profile_empty_upload_video")
                            ) {
                                Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.upload_pick_video))
                            }
                            Button(
                                onClick = { onOpenUpload(UploadQuickMode.IMAGE) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NgoniGreen,
                                    contentColor = NgoniDarkInk
                                ),
                                modifier = Modifier.testTag("profile_empty_upload_photo")
                            ) {
                                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.upload_pick_photo))
                            }
                        }
                    }
                }
            }
        } else if (showListView) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filteredPosts.forEachIndexed { index, post ->
                    UploadedVideoPostRow(
                        video = post,
                        canDelete = data.isCurrentUser && post.communityPost,
                        onDelete = { postPendingDelete = post },
                        onClick = { onOpenVideos(filteredPosts, index) }
                    )
                }
            }
        } else {
            VideoThumbnailGrid(
                videos = filteredPosts,
                onOpenVideo = onOpenVideos,
                emptyText = stringResource(R.string.empty_videos)
            )
        }
    }

    if (showEditSheet) {
        ProfileEditBottomSheet(
            creator = creator,
            onDismiss = { showEditSheet = false },
            onSave = { name, bio, colorHex, avatarUri, clearAvatar ->
                onEditProfile(name, bio, colorHex, avatarUri, clearAvatar)
                showEditSheet = false
            }
        )
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            containerColor = NgoniSurface,
            titleContentColor = NgoniText,
            textContentColor = NgoniMuted,
            title = { Text(stringResource(R.string.logout_confirm_title)) },
            text = { Text(stringResource(R.string.logout_confirm_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirm = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NgoniRed,
                        contentColor = Color.White
                    )
                ) {
                    Text(stringResource(R.string.logout))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text(stringResource(R.string.cancel), color = NgoniText)
                }
            }
        )
    }

    val pendingDelete = postPendingDelete
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { postPendingDelete = null },
            containerColor = NgoniSurface,
            titleContentColor = NgoniText,
            textContentColor = NgoniMuted,
            title = { Text(stringResource(R.string.delete_post)) },
            text = { Text(stringResource(R.string.delete_post_confirm)) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePost(pendingDelete)
                        postPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NgoniRed,
                        contentColor = Color.White
                    )
                ) {
                    Text(stringResource(R.string.delete_post))
                }
            },
            dismissButton = {
                TextButton(onClick = { postPendingDelete = null }) {
                    Text(stringResource(R.string.cancel), color = NgoniText)
                }
            }
        )
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) NgoniGold else NgoniSurfaceVariant,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (selected) NgoniDarkInk else NgoniText,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun UploadedVideoPostRow(
    video: NgoniVideoItem,
    canDelete: Boolean,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val accent = parseHexColor(video.authorColorHex, NgoniGold)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NgoniSurface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, NgoniLine, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("uploaded_video_row_${video.id}")
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(68.dp)
                    .aspectRatio(9f / 14f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(accent.copy(alpha = 0.28f), Color(0xFF0E0916))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (video.isPhoto) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(Uri.parse(video.videoUri))
                            .crossfade(true)
                            .build(),
                        contentDescription = video.caption.ifBlank { "Picha" },
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = video.caption.ifBlank { "Video" },
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(30.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(3.dp)
                ) {
                    Icon(
                        imageVector = if (video.isPhoto) Icons.Filled.Image else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = video.caption.ifBlank {
                        if (video.isPhoto) "Picha kwenye Ngoni" else "Video fupi kwenye Ngoni"
                    },
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = NgoniText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${if (video.isPhoto) stringResource(R.string.badge_photo) else stringResource(R.string.badge_video)} · ${timeAgoSwahili(video.createdAtMillis)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NgoniMuted
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = NgoniRed,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = fmtCount(video.likesCount),
                            style = MaterialTheme.typography.bodySmall,
                            color = NgoniText
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                            tint = NgoniMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = fmtCount(video.commentsCount),
                            style = MaterialTheme.typography.bodySmall,
                            color = NgoniMuted
                        )
                    }
                }
            }

            if (canDelete) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_post_${video.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = stringResource(R.string.delete_post),
                        tint = NgoniMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun StatColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = NgoniText
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = NgoniMuted
        )
    }
}
