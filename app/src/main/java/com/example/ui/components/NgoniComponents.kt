package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.NgoniVideoItem
import com.example.ui.theme.NgoniDarkInk
import com.example.ui.theme.NgoniGold
import com.example.ui.theme.NgoniGreen
import com.example.ui.theme.NgoniMuted
import com.example.ui.theme.NgoniOrange
import com.example.ui.theme.NgoniRed
import com.example.ui.theme.NgoniSurface
import com.example.ui.theme.NgoniText
import com.example.ui.theme.parseHexColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val NgoniGradientBrush = Brush.linearGradient(
    colors = listOf(NgoniGold, NgoniOrange)
)

@Composable
fun NgoniLogo(
    size: Dp = 76.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(18.dp, RoundedCornerShape(size * 0.26f), spotColor = NgoniOrange)
            .clip(RoundedCornerShape(size * 0.26f))
            .background(NgoniGradientBrush),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "N",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = (size.value * 0.56f).sp,
                fontWeight = FontWeight.ExtraBold,
                color = NgoniDarkInk
            )
        )
    }
}

@Composable
fun KenteAccentBar(
    modifier: Modifier = Modifier,
    width: Dp = 124.dp,
    height: Dp = 6.dp
) {
    Canvas(
        modifier = modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(50))
    ) {
        val pattern = listOf(NgoniGold, NgoniRed, NgoniGreen, NgoniDarkInk)
        val segWidths = listOf(14.dp.toPx(), 14.dp.toPx(), 14.dp.toPx(), 4.dp.toPx())
        var x = 0f
        var idx = 0
        while (x < size.width) {
            val w = segWidths[idx % segWidths.size]
            drawRect(
                color = pattern[idx % pattern.size],
                topLeft = Offset(x, 0f),
                size = Size(w.coerceAtMost(size.width - x), size.height)
            )
            x += w
            idx++
        }
    }
}

@Composable
fun CreatorAvatar(
    displayName: String,
    username: String,
    colorHex: String,
    avatarUri: String = "",
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val letter = (displayName.ifBlank { username }).trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    val bgColor = parseHexColor(colorHex)
    val context = LocalContext.current

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor)
            .border(2.dp, Color.White.copy(alpha = 0.88f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            color = NgoniDarkInk,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.42f).sp
        )
        if (avatarUri.isNotBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(Uri.parse(avatarUri))
                    .crossfade(true)
                    .build(),
                contentDescription = displayName.ifBlank { username },
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun GradientPrimaryButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val taggedModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = NgoniDarkInk,
            disabledContainerColor = NgoniMuted.copy(alpha = 0.3f),
            disabledContentColor = NgoniDarkInk.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = taggedModifier.height(50.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = if (enabled) NgoniGradientBrush else Brush.linearGradient(
                        listOf(NgoniGold.copy(alpha = 0.4f), NgoniOrange.copy(alpha = 0.4f))
                    ),
                    shape = RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Suppress("DEPRECATION")
@Composable
fun HashtagCaption(
    text: String,
    onTagClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (text.isBlank()) return
    val regex = Regex("#([\\p{L}\\p{N}_]+)")
    val annotated = buildAnnotatedString {
        var lastIndex = 0
        regex.findAll(text).forEach { match ->
            if (match.range.first > lastIndex) {
                append(text.substring(lastIndex, match.range.first))
            }
            val tag = match.groupValues[1].lowercase()
            pushStringAnnotation(tag = "TAG", annotation = tag)
            withStyle(SpanStyle(color = NgoniGold, fontWeight = FontWeight.Bold)) {
                append(match.value)
            }
            pop()
            lastIndex = match.range.last + 1
        }
        if (lastIndex < text.length) {
            append(text.substring(lastIndex))
        }
    }

    ClickableText(
        text = annotated,
        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
        modifier = modifier,
        onClick = { offset ->
            annotated.getStringAnnotations(tag = "TAG", start = offset, end = offset)
                .firstOrNull()
                ?.let { onTagClick(it.item) }
        }
    )
}

@Composable
fun VideoThumbnailGrid(
    videos: List<NgoniVideoItem>,
    onOpenVideo: (List<NgoniVideoItem>, Int) -> Unit,
    emptyText: String,
    modifier: Modifier = Modifier
) {
    if (videos.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyText,
                style = MaterialTheme.typography.bodyMedium,
                color = NgoniMuted,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 600.dp) 4 else 3
        val rows = videos.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            rows.forEachIndexed { rowIdx, rowVideos ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    rowVideos.forEachIndexed { colIdx, video ->
                        val flatIndex = rowIdx * columns + colIdx
                        VideoThumbnailTile(
                            video = video,
                            onClick = { onOpenVideo(videos, flatIndex) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(columns - rowVideos.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoThumbnailTile(
    video: NgoniVideoItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bgTint = parseHexColor(video.authorColorHex, NgoniGold).copy(alpha = 0.26f)
    Box(
        modifier = modifier
            .aspectRatio(9f / 14f)
            .clip(RoundedCornerShape(10.dp))
            .background(NgoniSurface)
            .background(
                Brush.verticalGradient(
                    colors = listOf(bgTint, Color(0xFF0E0916))
                )
            )
            .clickable(onClick = onClick)
            .testTag("video_thumb_${video.id}")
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
                tint = NgoniText.copy(alpha = 0.88f),
                modifier = Modifier
                    .size(34.dp)
                    .align(Alignment.Center)
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.52f))
                .padding(4.dp)
        ) {
            Icon(
                imageVector = if (video.isPhoto) Icons.Filled.Image else Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f))
                    )
                )
                .padding(6.dp)
        ) {
            if (video.caption.isNotBlank()) {
                Text(
                    text = video.caption,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.92f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = NgoniRed,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = fmtCount(video.likesCount),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }
    }
}

fun fmtCount(n: Long): String {
    return when {
        n >= 1_000_000 -> {
            val v = n / 1_000_000.0
            String.format(Locale.US, "%.1f", v).removeSuffix(".0") + "M"
        }
        n >= 1_000 -> {
            val v = n / 1_000.0
            String.format(Locale.US, "%.1f", v).removeSuffix(".0") + "K"
        }
        else -> n.toString()
    }
}

fun timeAgoSwahili(timestampMs: Long): String {
    val s = ((System.currentTimeMillis() - timestampMs) / 1000L).coerceAtLeast(0L)
    if (s < 60) return "sasa hivi"
    val m = s / 60
    if (m < 60) return "dakika $m zilizopita"
    val h = m / 60
    if (h < 24) return "saa $h zilizopita"
    val d = h / 24
    if (d < 30) return "siku $d zilizopita"
    return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(timestampMs))
}

fun shareVideoIntent(context: Context, video: NgoniVideoItem) {
    val shareText = buildString {
        append("@${video.authorUsername} kwenye Ngoni")
        if (video.caption.isNotBlank()) {
            append(":\n${video.caption}")
        }
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Ngoni")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "Shiriki chapisho"))
}
