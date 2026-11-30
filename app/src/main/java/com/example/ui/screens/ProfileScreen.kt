package com.example.ui.screens

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import com.example.model.NgoniVideoItem
import com.example.ui.NgoniDashboardData
import com.example.ui.components.UserProfileComponent

@Composable
fun ProfileScreen(
    data: NgoniDashboardData,
    profileUserId: String,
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
    onOpenVideos: (List<NgoniVideoItem>, Int) -> Unit
) {
    UserProfileComponent(
        targetUserId = profileUserId,
        currentUserId = data.currentUserId,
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
