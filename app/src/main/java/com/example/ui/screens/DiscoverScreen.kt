package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.NgoniCreatorUi
import com.example.model.NgoniVideoItem
import com.example.ui.NgoniDashboardData
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.VideoThumbnailGrid
import com.example.ui.components.fmtCount
import com.example.ui.theme.NgoniBg
import com.example.ui.theme.NgoniDarkInk
import com.example.ui.theme.NgoniGold
import com.example.ui.theme.NgoniLine
import com.example.ui.theme.NgoniMuted
import com.example.ui.theme.NgoniSurface
import com.example.ui.theme.NgoniSurfaceVariant
import com.example.ui.theme.NgoniText

private enum class DiscoverFilter { ALL, VIDEOS, PHOTOS }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiscoverScreen(
    data: NgoniDashboardData,
    query: String,
    bottomContentInset: Dp,
    onQueryChange: (String) -> Unit,
    onOpenProfile: (String) -> Unit,
    onToggleFollow: (String, Boolean) -> Unit,
    onOpenVideos: (List<NgoniVideoItem>, Int) -> Unit
) {
    var mediaFilter by remember { mutableStateOf(DiscoverFilter.ALL) }

    val normalizedQuery = remember(query) {
        query.trim().lowercase().removePrefix("#").removePrefix("@")
    }

    val filterPosts: (List<NgoniVideoItem>) -> List<NgoniVideoItem> = { list ->
        when (mediaFilter) {
            DiscoverFilter.ALL -> list
            DiscoverFilter.VIDEOS -> list.filter { !it.isPhoto }
            DiscoverFilter.PHOTOS -> list.filter { it.isPhoto }
        }
    }

    val searchResults = remember(normalizedQuery, data.allCreators, data.allVideos, mediaFilter) {
        if (normalizedQuery.isEmpty()) {
            null
        } else {
            val users = data.allCreators.filter {
                it.username.lowercase().contains(normalizedQuery) ||
                    it.displayName.lowercase().contains(normalizedQuery)
            }
            val posts = filterPosts(
                data.allVideos.filter { v ->
                    v.caption.lowercase().contains(normalizedQuery) ||
                        v.tags.any { it.contains(normalizedQuery) }
                }
            )
            Pair(users, posts)
        }
    }

    val popularPosts = remember(data.allVideos, mediaFilter) {
        filterPosts(data.allVideos.sortedByDescending { it.likesCount })
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NgoniBg)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = bottomContentInset + 24.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text(stringResource(R.string.search_placeholder)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = NgoniMuted
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.testTag("discover_clear_search")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.action_close),
                                tint = NgoniMuted
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NgoniGold,
                    unfocusedBorderColor = NgoniLine,
                    focusedContainerColor = NgoniSurface,
                    unfocusedContainerColor = NgoniSurface,
                    focusedTextColor = NgoniText,
                    unfocusedTextColor = NgoniText
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("discover_search_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Lightweight media filter pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                DiscoverFilterPill(
                    label = stringResource(R.string.filter_all),
                    selected = mediaFilter == DiscoverFilter.ALL,
                    onClick = { mediaFilter = DiscoverFilter.ALL }
                )
                DiscoverFilterPill(
                    label = stringResource(R.string.filter_videos),
                    selected = mediaFilter == DiscoverFilter.VIDEOS,
                    onClick = { mediaFilter = DiscoverFilter.VIDEOS }
                )
                DiscoverFilterPill(
                    label = stringResource(R.string.filter_photos),
                    selected = mediaFilter == DiscoverFilter.PHOTOS,
                    onClick = { mediaFilter = DiscoverFilter.PHOTOS }
                )
            }

            if (searchResults == null) {
                if (data.trendingTags.isNotEmpty()) {
                    SectionHeader(stringResource(R.string.section_trending))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        data.trendingTags.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = NgoniSurfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { onQueryChange("#$tag") }
                                    .testTag("trending_chip_$tag")
                            ) {
                                Text(
                                    text = "#$tag",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = NgoniText,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
                }

                if (data.suggestedCreators.isNotEmpty()) {
                    SectionHeader(stringResource(R.string.section_suggested))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        data.suggestedCreators.forEach { creator ->
                            CreatorPersonRow(
                                creator = creator,
                                isSelf = creator.userId == data.currentUserId,
                                onOpenProfile = { onOpenProfile(creator.userId) },
                                onToggleFollow = { onToggleFollow(creator.userId, creator.followedByMe) }
                            )
                        }
                    }
                }

                SectionHeader(stringResource(R.string.section_popular_videos))
                VideoThumbnailGrid(
                    videos = popularPosts,
                    onOpenVideo = onOpenVideos,
                    emptyText = stringResource(R.string.empty_videos)
                )
            } else {
                val (matchedUsers, matchedPosts) = searchResults
                if (matchedUsers.isNotEmpty()) {
                    SectionHeader(stringResource(R.string.section_people))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        matchedUsers.forEach { creator ->
                            CreatorPersonRow(
                                creator = creator,
                                isSelf = creator.userId == data.currentUserId,
                                onOpenProfile = { onOpenProfile(creator.userId) },
                                onToggleFollow = { onToggleFollow(creator.userId, creator.followedByMe) }
                            )
                        }
                    }
                }

                SectionHeader(stringResource(R.string.section_videos))
                VideoThumbnailGrid(
                    videos = matchedPosts,
                    onOpenVideo = onOpenVideos,
                    emptyText = stringResource(R.string.no_videos_found)
                )
            }
        }
    }
}

@Composable
private fun DiscoverFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) NgoniGold else NgoniSurface,
        modifier = Modifier
            .border(1.dp, if (selected) NgoniGold else NgoniLine, RoundedCornerShape(999.dp))
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = if (selected) NgoniDarkInk else NgoniText,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = NgoniGold,
        modifier = Modifier.padding(top = 20.dp, bottom = 10.dp)
    )
}

@Composable
private fun CreatorPersonRow(
    creator: NgoniCreatorUi,
    isSelf: Boolean,
    onOpenProfile: () -> Unit,
    onToggleFollow: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = NgoniSurface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, NgoniLine, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenProfile)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CreatorAvatar(
                    displayName = creator.displayName,
                    username = creator.username,
                    colorHex = creator.avatarColorHex,
                    avatarUri = creator.avatarUri,
                    size = 46.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "@${creator.username}",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = NgoniText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${creator.displayName} · wafuasi ${fmtCount(creator.followersCount)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NgoniMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!isSelf) {
                Spacer(modifier = Modifier.width(10.dp))
                if (creator.followedByMe) {
                    Button(
                        onClick = onToggleFollow,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NgoniSurfaceVariant,
                            contentColor = NgoniText
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("discover_follow_${creator.userId}")
                    ) {
                        Text(
                            text = stringResource(R.string.action_following),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                } else {
                    GradientPrimaryButton(
                        text = stringResource(R.string.action_follow),
                        onClick = onToggleFollow,
                        modifier = Modifier
                            .height(40.dp)
                            .widthIn(min = 84.dp),
                        testTag = "discover_follow_${creator.userId}"
                    )
                }
            }
        }
    }
}
