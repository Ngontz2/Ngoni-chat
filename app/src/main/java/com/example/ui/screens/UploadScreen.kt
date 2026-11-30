package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.NgoniMediaType
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.VideoPlayerSurface
import com.example.ui.theme.NgoniBg
import com.example.ui.theme.NgoniGold
import com.example.ui.theme.NgoniGreen
import com.example.ui.theme.NgoniLine
import com.example.ui.theme.NgoniMuted
import com.example.ui.theme.NgoniOrange
import com.example.ui.theme.NgoniRed
import com.example.ui.theme.NgoniSurface
import com.example.ui.theme.NgoniSurfaceVariant
import com.example.ui.theme.NgoniText

enum class UploadQuickMode { VIDEO, IMAGE }

private val QUICK_UPLOAD_HASHTAGS = listOf(
    "#ngoni", "#burudani", "#muziki", "#dansi", "#vichekesho", "#picha", "#maisha"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UploadScreen(
    isPublishing: Boolean,
    errorMessage: String?,
    bottomContentInset: Dp,
    quickMode: UploadQuickMode? = null,
    onConsumeQuickMode: () -> Unit = {},
    onPublish: (Uri, String, String, onDone: () -> Unit) -> Unit,
    onNavigateHome: () -> Unit
) {
    val context = LocalContext.current
    var pickedUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var pickedMediaType by rememberSaveable { mutableStateOf(NgoniMediaType.VIDEO) }
    var caption by rememberSaveable { mutableStateOf("") }
    var previewMuted by remember { mutableStateOf(false) }

    val pickedUri = remember(pickedUriString) { pickedUriString?.let { Uri.parse(it) } }

    // Zero-permission Android Photo Picker (Google Play policy compliant)
    val visualMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty()
            pickedMediaType = if (mime.startsWith("image/")) {
                NgoniMediaType.IMAGE
            } else {
                NgoniMediaType.VIDEO
            }
            pickedUriString = uri.toString()
        }
    }

    val launchVideoPicker = {
        visualMediaPicker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
        )
    }
    val launchPhotoPicker = {
        visualMediaPicker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }
    val launchAnyMediaPicker = {
        visualMediaPicker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
        )
    }

    LaunchedEffect(quickMode) {
        when (quickMode) {
            UploadQuickMode.VIDEO -> {
                onConsumeQuickMode()
                launchVideoPicker()
            }
            UploadQuickMode.IMAGE -> {
                onConsumeQuickMode()
                launchPhotoPicker()
            }
            null -> Unit
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NgoniBg)
            .statusBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = bottomContentInset + 24.dp)
        ) {
            Text(
                text = stringResource(R.string.upload_title),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = NgoniText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.upload_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = NgoniMuted
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (pickedUri != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .aspectRatio(9f / 12f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black)
                        .border(1.dp, NgoniLine, RoundedCornerShape(20.dp))
                ) {
                    if (pickedMediaType == NgoniMediaType.IMAGE) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(pickedUri)
                                .crossfade(true)
                                .build(),
                            contentDescription = stringResource(R.string.badge_photo),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        VideoPlayerSurface(
                            videoUri = pickedUri.toString(),
                            isActive = true,
                            isPaused = false,
                            isMuted = previewMuted,
                            cropToFill = false,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Media badge + quick controls overlay
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.Black.copy(alpha = 0.6f)
                        ) {
                            Text(
                                text = if (pickedMediaType == NgoniMediaType.IMAGE) {
                                    stringResource(R.string.badge_photo)
                                } else {
                                    stringResource(R.string.badge_video)
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = NgoniGold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (pickedMediaType == NgoniMediaType.VIDEO) {
                                IconButton(
                                    onClick = { previewMuted = !previewMuted },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.6f))
                                ) {
                                    Icon(
                                        imageVector = if (previewMuted) {
                                            Icons.AutoMirrored.Filled.VolumeOff
                                        } else {
                                            Icons.AutoMirrored.Filled.VolumeUp
                                        },
                                        contentDescription = stringResource(
                                            if (previewMuted) R.string.label_mute else R.string.label_sound
                                        ),
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { pickedUriString = null },
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.6f))
                                    .testTag("upload_remove_media")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.upload_remove),
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = launchVideoPicker,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NgoniSurfaceVariant,
                            contentColor = NgoniText
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("upload_change_video")
                    ) {
                        Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.upload_pick_video))
                    }
                    Button(
                        onClick = launchPhotoPicker,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NgoniSurfaceVariant,
                            contentColor = NgoniText
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("upload_change_photo")
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.upload_pick_photo))
                    }
                }
            } else {
                // Two vibrant side-by-side picker cards for Video and Photo
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    UploadChoiceCard(
                        title = stringResource(R.string.upload_pick_video),
                        subtitle = stringResource(R.string.upload_hint_video),
                        icon = Icons.Filled.Videocam,
                        accentColors = listOf(NgoniGold.copy(alpha = 0.22f), NgoniOrange.copy(alpha = 0.08f)),
                        iconTint = NgoniGold,
                        borderColor = NgoniGold.copy(alpha = 0.45f),
                        onClick = launchVideoPicker,
                        testTag = "upload_pick_video_card",
                        modifier = Modifier.weight(1f)
                    )
                    UploadChoiceCard(
                        title = stringResource(R.string.upload_pick_photo),
                        subtitle = stringResource(R.string.upload_hint_photo),
                        icon = Icons.Filled.AddPhotoAlternate,
                        accentColors = listOf(NgoniGreen.copy(alpha = 0.22f), Color(0xFF0E2924)),
                        iconTint = NgoniGreen,
                        borderColor = NgoniGreen.copy(alpha = 0.45f),
                        onClick = launchPhotoPicker,
                        testTag = "upload_pick_photo_card",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NgoniSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NgoniLine, RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = launchAnyMediaPicker)
                        .testTag("upload_dropzone")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PermMedia,
                            contentDescription = null,
                            tint = NgoniText,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.upload_pick_any),
                            style = MaterialTheme.typography.labelLarge,
                            color = NgoniText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(R.string.caption_label),
                style = MaterialTheme.typography.labelLarge,
                color = NgoniMuted
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it.take(150) },
                placeholder = { Text(stringResource(R.string.caption_placeholder)) },
                minLines = 3,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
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
                    .testTag("upload_caption_input")
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${caption.length}/150",
                style = MaterialTheme.typography.bodySmall,
                color = NgoniMuted,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.quick_tags_label),
                style = MaterialTheme.typography.labelMedium,
                color = NgoniMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QUICK_UPLOAD_HASHTAGS.forEach { tag ->
                    val alreadyPresent = caption.lowercase().contains(tag)
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (alreadyPresent) NgoniGold.copy(alpha = 0.22f) else NgoniSurfaceVariant,
                        modifier = Modifier
                            .border(
                                1.dp,
                                if (alreadyPresent) NgoniGold else NgoniLine,
                                RoundedCornerShape(999.dp)
                            )
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                if (!alreadyPresent) {
                                    val prefix = if (caption.isBlank() || caption.endsWith(" ")) "" else " "
                                    caption = (caption + prefix + tag).take(150)
                                }
                            }
                            .testTag("upload_hashtag_${tag.removePrefix("#")}")
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (alreadyPresent) NgoniGold else NgoniText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NgoniRed
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (isPublishing) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(NgoniSurfaceVariant),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = NgoniGold,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.upload_publishing),
                        style = MaterialTheme.typography.labelLarge,
                        color = NgoniGold
                    )
                }
            } else {
                GradientPrimaryButton(
                    text = stringResource(R.string.upload_publish),
                    onClick = {
                        val uri = pickedUri ?: return@GradientPrimaryButton
                        onPublish(uri, caption, pickedMediaType) {
                            pickedUriString = null
                            caption = ""
                            onNavigateHome()
                        }
                    },
                    enabled = pickedUri != null,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "upload_publish_button"
                )
            }
        }
    }
}

@Composable
private fun UploadChoiceCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColors: List<Color>,
    iconTint: Color,
    borderColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .heightIn(min = 148.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(accentColors))
            .border(1.5.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = NgoniText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = NgoniMuted,
            textAlign = TextAlign.Center
        )
    }
}
