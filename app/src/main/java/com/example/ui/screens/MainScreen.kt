package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.NgoniNotificationType
import com.example.model.NgoniNotificationUi
import com.example.model.NgoniVideoItem
import com.example.notifications.NgoniNotificationManager
import com.example.ui.NgoniDashboardData
import com.example.ui.NgoniViewModel
import com.example.ui.components.HeadsUpNotificationBanner
import com.example.ui.components.NgoniGradientBrush
import com.example.ui.components.NotificationsBottomSheet
import com.example.ui.theme.NgoniBg
import com.example.ui.theme.NgoniDarkInk
import com.example.ui.theme.NgoniGold
import com.example.ui.theme.NgoniGreen
import com.example.ui.theme.NgoniLine
import com.example.ui.theme.NgoniMuted
import com.example.ui.theme.NgoniRed
import com.example.ui.theme.NgoniText

private enum class MainTab { HOME, DISCOVER, UPLOAD, PROFILE }

private data class VideoViewerPayload(
    val videos: List<NgoniVideoItem>,
    val startIndex: Int
)

data class NotificationDeepLink(
    val notifId: String,
    val type: String,
    val targetId: String
)

/**
 * Main screen component implementing the vertical scrolling feed of video & photo posts
 * alongside heads-up WhatsApp-style notifications, creation tools, and adaptive navigation.
 */
@Composable
fun MainScreen(
    data: NgoniDashboardData,
    isSubmitting: Boolean,
    actionError: String?,
    pendingDeepLink: NotificationDeepLink? = null,
    onConsumeDeepLink: () -> Unit = {},
    viewModel: NgoniViewModel,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var discoverQuery by rememberSaveable { mutableStateOf("") }
    var overlayProfileId by rememberSaveable { mutableStateOf<String?>(null) }
    var videoViewer by remember { mutableStateOf<VideoViewerPayload?>(null) }
    var uploadQuickMode by remember { mutableStateOf<UploadQuickMode?>(null) }
    var showNotificationsSheet by remember { mutableStateOf(false) }

    var hasNotifPermission by remember {
        mutableStateOf(NgoniNotificationManager.hasNotificationPermission(context))
    }
    var permissionRequestedOnce by rememberSaveable { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted || NgoniNotificationManager.hasNotificationPermission(context)
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !hasNotifPermission &&
            !permissionRequestedOnce
        ) {
            permissionRequestedOnce = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val scrollToTopTrigger by viewModel.feedScrollToTopTrigger.collectAsStateWithLifecycle()
    val activeHeadsUp by viewModel.activeHeadsUpBanner.collectAsStateWithLifecycle()

    val hasOverlay = overlayProfileId != null || videoViewer != null

    val openProfile: (String) -> Unit = { targetId ->
        videoViewer = null
        if (targetId == data.currentUserId) {
            overlayProfileId = null
            selectedTab = MainTab.PROFILE
        } else {
            overlayProfileId = targetId
        }
    }

    val openTag: (String) -> Unit = { tag ->
        videoViewer = null
        overlayProfileId = null
        discoverQuery = "#$tag"
        selectedTab = MainTab.DISCOVER
    }

    val openUpload: (UploadQuickMode?) -> Unit = { mode ->
        overlayProfileId = null
        videoViewer = null
        uploadQuickMode = mode
        selectedTab = MainTab.UPLOAD
    }

    val openVideos: (List<NgoniVideoItem>, Int) -> Unit = { list, idx ->
        videoViewer = VideoViewerPayload(list, idx)
    }

    val openNotificationTarget: (String, String) -> Unit = { type, targetId ->
        if (type == NgoniNotificationType.FOLLOW) {
            openProfile(targetId)
        } else {
            val idx = data.allVideos.indexOfFirst { it.id == targetId }
            if (idx >= 0) {
                overlayProfileId = null
                videoViewer = VideoViewerPayload(data.allVideos, idx)
            } else {
                overlayProfileId = null
                videoViewer = null
                selectedTab = MainTab.HOME
            }
        }
    }

    val handleNotificationClick: (NgoniNotificationUi) -> Unit = { notif ->
        viewModel.markNotificationRead(notif)
        viewModel.dismissHeadsUpBanner()
        showNotificationsSheet = false
        openNotificationTarget(notif.type, notif.targetId)
    }

    LaunchedEffect(pendingDeepLink) {
        val link = pendingDeepLink ?: return@LaunchedEffect
        onConsumeDeepLink()
        data.notifications.firstOrNull { it.id == link.notifId }?.let {
            viewModel.markNotificationRead(it)
        }
        openNotificationTarget(link.type, link.targetId)
    }

    if (videoViewer != null) {
        BackHandler { videoViewer = null }
    } else if (overlayProfileId != null) {
        BackHandler { overlayProfileId = null }
    } else if (selectedTab != MainTab.HOME) {
        BackHandler { selectedTab = MainTab.HOME }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_screen")
    ) {
        val useRail = maxWidth >= 600.dp
        val bottomInset = if (useRail) 0.dp else 68.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                MainNavigationRail(
                    selectedTab = selectedTab,
                    onSelectTab = { tab ->
                        overlayProfileId = null
                        videoViewer = null
                        selectedTab = tab
                    }
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                // Vertical scrolling feed of Media3 PlayerView & photo containers
                HomeFeedScreen(
                    allVideos = data.allVideos,
                    commentsByVideoId = data.commentsByVideoId,
                    currentUserId = data.currentUserId,
                    isScreenActive = selectedTab == MainTab.HOME && !hasOverlay,
                    scrollToTopTrigger = scrollToTopTrigger,
                    bottomContentInset = bottomInset,
                    onToggleLike = viewModel::toggleLike,
                    onAddComment = viewModel::addComment,
                    onToggleFollow = viewModel::toggleFollow,
                    onShare = viewModel::recordShare,
                    onOpenProfile = openProfile,
                    onOpenTag = openTag,
                    onQuickUpload = { openUpload(null) },
                    unreadNotificationsCount = data.unreadNotificationsCount,
                    onOpenNotifications = { showNotificationsSheet = true }
                )

                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(150))
                    },
                    label = "tabOverlay"
                ) { tab ->
                    when (tab) {
                        MainTab.HOME -> Unit
                        MainTab.DISCOVER -> DiscoverScreen(
                            data = data,
                            query = discoverQuery,
                            bottomContentInset = bottomInset,
                            onQueryChange = { discoverQuery = it },
                            onOpenProfile = openProfile,
                            onToggleFollow = viewModel::toggleFollow,
                            onOpenVideos = openVideos
                        )

                        MainTab.UPLOAD -> UploadScreen(
                            isPublishing = isSubmitting,
                            errorMessage = actionError,
                            bottomContentInset = bottomInset,
                            quickMode = uploadQuickMode,
                            onConsumeQuickMode = { uploadQuickMode = null },
                            onPublish = { uri, caption, mediaType, onDone ->
                                viewModel.publishVideo(uri, caption, mediaType, onDone)
                            },
                            onNavigateHome = { selectedTab = MainTab.HOME }
                        )

                        MainTab.PROFILE -> ProfileScreen(
                            data = data,
                            profileUserId = data.currentUserId,
                            bottomContentInset = bottomInset,
                            onBack = null,
                            onEditProfile = viewModel::updateProfile,
                            onToggleFollow = viewModel::toggleFollow,
                            onLogout = onLogout,
                            onOpenUpload = openUpload,
                            onDeletePost = viewModel::deletePost,
                            onOpenVideos = openVideos
                        )
                    }
                }

                if (!useRail) {
                    MainBottomBar(
                        selectedTab = selectedTab,
                        transparent = selectedTab == MainTab.HOME,
                        onSelectTab = { tab ->
                            overlayProfileId = null
                            videoViewer = null
                            selectedTab = tab
                        },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }

                val profId = overlayProfileId
                if (profId != null) {
                    ProfileScreen(
                        data = data,
                        profileUserId = profId,
                        bottomContentInset = 0.dp,
                        onBack = { overlayProfileId = null },
                        onEditProfile = viewModel::updateProfile,
                        onToggleFollow = viewModel::toggleFollow,
                        onLogout = onLogout,
                        onOpenUpload = openUpload,
                        onDeletePost = viewModel::deletePost,
                        onOpenVideos = openVideos
                    )
                }

                val viewer = videoViewer
                if (viewer != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black)
                    ) {
                        VideoFeedPager(
                            videos = viewer.videos,
                            commentsByVideoId = data.commentsByVideoId,
                            currentUserId = data.currentUserId,
                            isScreenActive = true,
                            startIndex = viewer.startIndex,
                            bottomContentInset = 0.dp,
                            emptyMessage = stringResource(R.string.empty_videos),
                            onToggleLike = viewModel::toggleLike,
                            onAddComment = viewModel::addComment,
                            onToggleFollow = viewModel::toggleFollow,
                            onShare = viewModel::recordShare,
                            onOpenProfile = openProfile,
                            onOpenTag = openTag
                        )
                        IconButton(
                            onClick = { videoViewer = null },
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .statusBarsPadding()
                                .padding(12.dp)
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                                .testTag("viewer_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                                tint = Color.White
                            )
                        }
                    }
                }

                // WhatsApp-style floating heads-up banner at top of screen
                HeadsUpNotificationBanner(
                    notification = activeHeadsUp,
                    onOpen = handleNotificationClick,
                    onDismiss = viewModel::dismissHeadsUpBanner,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }
    }

    if (showNotificationsSheet) {
        NotificationsBottomSheet(
            notifications = data.notifications,
            hasSystemNotificationPermission = hasNotifPermission,
            onRequestNotificationPermission = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            onOpenNotification = handleNotificationClick,
            onMarkAllRead = viewModel::markAllNotificationsRead,
            onClearAll = viewModel::clearAllNotifications,
            onDismiss = { showNotificationsSheet = false }
        )
    }
}

@Composable
private fun MainBottomBar(
    selectedTab: MainTab,
    transparent: Boolean,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                if (transparent) {
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(NgoniBg.copy(alpha = 0.96f), NgoniBg)
                    )
                }
            )
            .navigationBarsPadding()
    ) {
        if (!transparent) {
            HorizontalDivider(color = NgoniLine)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            MainNavBarItem(
                label = stringResource(R.string.nav_home),
                selected = selectedTab == MainTab.HOME,
                icon = if (selectedTab == MainTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                onClick = { onSelectTab(MainTab.HOME) },
                testTag = "nav_home",
                modifier = Modifier.weight(1f)
            )
            MainNavBarItem(
                label = stringResource(R.string.nav_discover),
                selected = selectedTab == MainTab.DISCOVER,
                icon = if (selectedTab == MainTab.DISCOVER) Icons.Filled.Search else Icons.Outlined.Search,
                onClick = { onSelectTab(MainTab.DISCOVER) },
                testTag = "nav_discover",
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clickable { onSelectTab(MainTab.UPLOAD) }
                    .testTag("nav_upload"),
                contentAlignment = Alignment.Center
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .offset(x = (-3).dp)
                            .size(width = 48.dp, height = 34.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(NgoniGreen)
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = 3.dp)
                            .size(width = 48.dp, height = 34.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(NgoniRed)
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 48.dp, height = 34.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(NgoniGradientBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = stringResource(R.string.nav_upload),
                            tint = NgoniDarkInk,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            MainNavBarItem(
                label = stringResource(R.string.nav_profile),
                selected = selectedTab == MainTab.PROFILE,
                icon = if (selectedTab == MainTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                onClick = { onSelectTab(MainTab.PROFILE) },
                testTag = "nav_profile",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MainNavBarItem(
    label: String,
    selected: Boolean,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) NgoniGold else NgoniMuted,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) NgoniGold else NgoniMuted
        )
    }
}

@Composable
private fun MainNavigationRail(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationRail(
        containerColor = NgoniBg,
        contentColor = NgoniText,
        modifier = Modifier.statusBarsPadding()
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        val items = listOf(
            Triple(MainTab.HOME, stringResource(R.string.nav_home), Icons.Filled.Home),
            Triple(MainTab.DISCOVER, stringResource(R.string.nav_discover), Icons.Filled.Search),
            Triple(MainTab.UPLOAD, stringResource(R.string.nav_upload), Icons.Filled.Add),
            Triple(MainTab.PROFILE, stringResource(R.string.nav_profile), Icons.Filled.Person)
        )
        items.forEach { (tab, label, icon) ->
            NavigationRailItem(
                selected = selectedTab == tab,
                onClick = { onSelectTab(tab) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = NgoniDarkInk,
                    selectedTextColor = NgoniGold,
                    indicatorColor = NgoniGold,
                    unselectedIconColor = NgoniMuted,
                    unselectedTextColor = NgoniMuted
                )
            )
        }
    }
}
