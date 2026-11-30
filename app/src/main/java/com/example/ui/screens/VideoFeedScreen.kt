package com.example.ui.screens

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.NgoniCommentUi
import com.example.model.NgoniVideoItem
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.HashtagCaption
import com.example.ui.components.NgoniGradientBrush
import com.example.ui.components.VideoPlayerSurface
import com.example.ui.components.fmtCount
import com.example.ui.components.shareVideoIntent
import com.example.ui.components.timeAgoSwahili
import com.example.ui.theme.NgoniDarkInk
import com.example.ui.theme.NgoniGold
import com.example.ui.theme.NgoniMuted
import com.example.ui.theme.NgoniRed
import com.example.ui.theme.parseHexColor
import kotlin.math.roundToInt

enum class HomeFeedTab { FOLLOWING, FOR_YOU }

@Composable
fun HomeFeedScreen(
    allVideos: List<NgoniVideoItem>,
    commentsByVideoId: Map<String, List<NgoniCommentUi>>,
    currentUserId: String,
    isScreenActive: Boolean,
    scrollToTopTrigger: Int,
    bottomContentInset: Dp,
    onToggleLike: (NgoniVideoItem) -> Unit,
    onAddComment: (NgoniVideoItem, String) -> Unit,
    onToggleFollow: (String, Boolean) -> Unit,
    onShare: (NgoniVideoItem) -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenTag: (String) -> Unit,
    onQuickUpload: () -> Unit,
    unreadNotificationsCount: Int,
    onOpenNotifications: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(HomeFeedTab.FOR_YOU) }

    val displayedVideos = remember(allVideos, selectedTab) {
        if (selectedTab == HomeFeedTab.FOR_YOU) {
            allVideos
        } else {
            allVideos.filter { it.followingAuthor }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        VideoFeedPager(
            videos = displayedVideos,
            commentsByVideoId = commentsByVideoId,
            currentUserId = currentUserId,
            isScreenActive = isScreenActive,
            startIndex = 0,
            scrollToTopTrigger = scrollToTopTrigger,
            bottomContentInset = bottomContentInset,
            emptyMessage = stringResource(R.string.empty_following),
            onToggleLike = onToggleLike,
            onAddComment = onAddComment,
            onToggleFollow = onToggleFollow,
            onShare = onShare,
            onOpenProfile = onOpenProfile,
            onOpenTag = onOpenTag
        )

        // Top overlay header: notification bell (left), feed tabs (center), + Pakia pill (right)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.68f), Color.Transparent)
                    )
                )
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                    .clickable(onClick = onOpenNotifications)
                    .testTag("home_notifications_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = stringResource(R.string.notifications_title),
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                if (unreadNotificationsCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 6.dp, end = 6.dp)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(NgoniRed)
                    )
                }
            }

            Row(
                modifier = Modifier.align(Alignment.Center),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FeedTabButton(
                    title = stringResource(R.string.tab_following),
                    selected = selectedTab == HomeFeedTab.FOLLOWING,
                    onClick = { selectedTab = HomeFeedTab.FOLLOWING },
                    testTag = "feed_tab_following"
                )
                Spacer(modifier = Modifier.width(18.dp))
                FeedTabButton(
                    title = stringResource(R.string.tab_for_you),
                    selected = selectedTab == HomeFeedTab.FOR_YOU,
                    onClick = { selectedTab = HomeFeedTab.FOR_YOU },
                    testTag = "feed_tab_for_you"
                )
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.Black.copy(alpha = 0.48f),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .border(1.dp, NgoniGold.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onQuickUpload)
                    .testTag("home_quick_upload_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.nav_upload),
                        tint = NgoniGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = stringResource(R.string.nav_upload),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun FeedTabButton(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
            ),
            color = if (selected) Color.White else Color.White.copy(alpha = 0.68f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(if (selected) 36.dp else 0.dp)
                .height(3.dp)
                .background(NgoniGold, CircleShape)
        )
    }
}

private data class HeartBurst(
    val id: Long,
    val offset: Offset
)

@Composable
fun VideoFeedPager(
    videos: List<NgoniVideoItem>,
    commentsByVideoId: Map<String, List<NgoniCommentUi>>,
    currentUserId: String,
    isScreenActive: Boolean,
    startIndex: Int = 0,
    scrollToTopTrigger: Int = 0,
    bottomContentInset: Dp = 0.dp,
    emptyMessage: String,
    onToggleLike: (NgoniVideoItem) -> Unit,
    onAddComment: (NgoniVideoItem, String) -> Unit,
    onToggleFollow: (String, Boolean) -> Unit,
    onShare: (NgoniVideoItem) -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenTag: (String) -> Unit
) {
    var isMuted by remember { mutableStateOf(false) }
    var commentsVideoId by remember { mutableStateOf<String?>(null) }

    if (videos.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Movie,
                    contentDescription = null,
                    tint = NgoniMuted,
                    modifier = Modifier.size(56.dp)
                )
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    color = NgoniMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    val safeStart = startIndex.coerceIn(0, (videos.size - 1).coerceAtLeast(0))
    val pagerState = rememberPagerState(
        initialPage = safeStart,
        pageCount = { videos.size }
    )

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0 && videos.isNotEmpty()) {
            pagerState.animateScrollToPage(0)
        }
    }

    VerticalPager(
        state = pagerState,
        beyondViewportPageCount = 1,
        modifier = Modifier.fillMaxSize()
    ) { page ->
        val video = videos[page]
        val isPageActive = isScreenActive &&
            pagerState.currentPage == page &&
            commentsVideoId == null

        VideoFeedCard(
            video = video,
            currentUserId = currentUserId,
            isActive = isPageActive,
            isMuted = isMuted,
            bottomContentInset = bottomContentInset,
            onToggleMute = { isMuted = !isMuted },
            onToggleLike = { onToggleLike(video) },
            onOpenComments = { commentsVideoId = video.id },
            onShare = { onShare(video) },
            onFollowAuthor = { onToggleFollow(video.userId, video.followingAuthor) },
            onOpenProfile = { onOpenProfile(video.userId) },
            onOpenTag = onOpenTag
        )
    }

    val activeCommentsVideo = videos.firstOrNull { it.id == commentsVideoId }
    if (activeCommentsVideo != null) {
        CommentsBottomSheet(
            comments = commentsByVideoId[activeCommentsVideo.id].orEmpty(),
            onDismiss = { commentsVideoId = null },
            onSendComment = { text -> onAddComment(activeCommentsVideo, text) },
            onOpenProfile = { uid ->
                commentsVideoId = null
                onOpenProfile(uid)
            }
        )
    }
}

@Composable
private fun VideoFeedCard(
    video: NgoniVideoItem,
    currentUserId: String,
    isActive: Boolean,
    isMuted: Boolean,
    bottomContentInset: Dp,
    onToggleMute: () -> Unit,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onShare: () -> Unit,
    onFollowAuthor: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenTag: (String) -> Unit
) {
    val context = LocalContext.current
    var isPaused by remember(video.id) { mutableStateOf(false) }
    var progress by remember(video.id) { mutableFloatStateOf(0f) }
    val bursts = remember { mutableStateListOf<HeartBurst>() }

    val likeScale by animateFloatAsState(
        targetValue = if (video.likedByMe) 1.15f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "likeScale"
    )

    LaunchedEffect(isActive) {
        if (!isActive) {
            isPaused = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (video.isPhoto) {
            val accent = parseHexColor(video.authorColorHex, NgoniGold)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(accent.copy(alpha = 0.2f), Color.Black, accent.copy(alpha = 0.14f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(Uri.parse(video.videoUri))
                        .crossfade(true)
                        .build(),
                    contentDescription = video.caption.ifBlank { "Picha" },
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            VideoPlayerSurface(
                videoUri = video.videoUri,
                isActive = isActive,
                isPaused = isPaused,
                isMuted = isMuted,
                cropToFill = true,
                onProgressChanged = { progress = it },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Tap / Double-Tap Gesture Layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(video.id, video.likedByMe, video.isPhoto) {
                    detectTapGestures(
                        onTap = {
                            if (!video.isPhoto) {
                                isPaused = !isPaused
                            }
                        },
                        onDoubleTap = { offset ->
                            if (!video.likedByMe) {
                                onToggleLike()
                            }
                            bursts.add(HeartBurst(id = System.nanoTime(), offset = offset))
                        }
                    )
                }
        )

        // Bottom readability scrim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.42f)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.80f))
                    )
                )
        )

        // Center pause indicator (videos only)
        AnimatedVisibility(
            visible = isPaused && !video.isPhoto,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(150)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.42f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Imesimama",
                    tint = Color.White.copy(alpha = 0.92f),
                    modifier = Modifier.size(56.dp)
                )
            }
        }

        // Double-tap heart burst animations
        val density = LocalDensity.current
        bursts.forEach { burst ->
            val scale = remember(burst.id) { Animatable(0.3f) }
            val alpha = remember(burst.id) { Animatable(1f) }
            val yOffset = remember(burst.id) { Animatable(0f) }

            LaunchedEffect(burst.id) {
                scale.animateTo(1.25f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                yOffset.animateTo(with(density) { -64.dp.toPx() }, tween(520))
                alpha.animateTo(0f, tween(250))
                bursts.removeAll { it.id == burst.id }
            }

            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = NgoniRed,
                modifier = Modifier
                    .offset {
                        val half = with(density) { 36.dp.toPx() }
                        IntOffset(
                            (burst.offset.x - half).roundToInt(),
                            (burst.offset.y - half + yOffset.value).roundToInt()
                        )
                    }
                    .size(72.dp)
                    .scale(scale.value)
                    .alpha(alpha.value)
            )
        }

        // Right Action Rail
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 10.dp, bottom = bottomContentInset + 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier.padding(bottom = 8.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onOpenProfile)
                        .testTag("feed_avatar_${video.id}")
                ) {
                    CreatorAvatar(
                        displayName = video.authorDisplayName,
                        username = video.authorUsername,
                        colorHex = video.authorColorHex,
                        avatarUri = video.authorAvatarUri,
                        size = 48.dp
                    )
                }
                if (video.userId != currentUserId && !video.followingAuthor) {
                    Box(
                        modifier = Modifier
                            .offset(y = 10.dp)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(NgoniGold)
                            .clickable(onClick = onFollowAuthor)
                            .testTag("feed_follow_${video.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = stringResource(R.string.action_follow),
                            tint = NgoniDarkInk,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            RailActionButton(
                icon = if (video.likedByMe) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                label = fmtCount(video.likesCount),
                contentDescription = stringResource(R.string.action_like),
                tint = if (video.likedByMe) NgoniRed else Color.White,
                iconScale = likeScale,
                onClick = onToggleLike,
                testTag = "feed_like_${video.id}"
            )

            RailActionButton(
                icon = Icons.AutoMirrored.Filled.Chat,
                label = fmtCount(video.commentsCount),
                contentDescription = stringResource(R.string.action_comments),
                tint = Color.White,
                onClick = onOpenComments,
                testTag = "feed_comments_${video.id}"
            )

            RailActionButton(
                icon = Icons.Filled.Share,
                label = fmtCount(video.sharesCount),
                contentDescription = stringResource(R.string.action_share),
                tint = Color.White,
                onClick = {
                    onShare()
                    shareVideoIntent(context, video)
                },
                testTag = "feed_share_${video.id}"
            )

            if (video.isPhoto) {
                RailActionButton(
                    icon = Icons.Filled.Image,
                    label = stringResource(R.string.badge_photo),
                    contentDescription = stringResource(R.string.badge_photo),
                    tint = NgoniGold,
                    onClick = {},
                    testTag = "feed_photo_badge_${video.id}"
                )
            } else {
                RailActionButton(
                    icon = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    label = stringResource(if (isMuted) R.string.label_mute else R.string.label_sound),
                    contentDescription = stringResource(if (isMuted) R.string.label_mute else R.string.label_sound),
                    tint = Color.White,
                    onClick = onToggleMute,
                    testTag = "feed_mute_${video.id}"
                )
            }
        }

        // Bottom-left metadata overlay
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .navigationBarsPadding()
                .padding(start = 14.dp, end = 86.dp, bottom = bottomContentInset + 20.dp)
        ) {
            Text(
                text = "@${video.authorUsername}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White,
                modifier = Modifier
                    .clickable(onClick = onOpenProfile)
                    .padding(vertical = 2.dp)
            )
            if (video.caption.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                HashtagCaption(
                    text = video.caption,
                    onTagClick = onOpenTag
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = timeAgoSwahili(video.createdAtMillis),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.72f)
            )
        }

        // Playback progress bar at bottom edge (videos only)
        if (!video.isPhoto) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = bottomContentInset)
                    .height(3.dp)
                    .background(Color.White.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .background(NgoniGradientBrush)
                )
            }
        }
    }
}

@Composable
private fun RailActionButton(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    tint: Color,
    iconScale: Float = 1f,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.34f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier
                    .size(26.dp)
                    .scale(iconScale)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            ),
            color = Color.White
        )
    }
}
