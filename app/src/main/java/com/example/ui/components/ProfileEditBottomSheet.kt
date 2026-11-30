package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.NgoniCreatorUi
import com.example.ui.theme.AvatarPaletteHex
import com.example.ui.theme.NgoniDarkInk
import com.example.ui.theme.NgoniGold
import com.example.ui.theme.NgoniLine
import com.example.ui.theme.NgoniMuted
import com.example.ui.theme.NgoniRed
import com.example.ui.theme.NgoniSurface
import com.example.ui.theme.NgoniSurfaceVariant
import com.example.ui.theme.NgoniText
import com.example.ui.theme.parseHexColor

private val QUICK_BIO_SUGGESTIONS = listOf(
    "Muundaji wa Ngoni 🎬",
    "Muziki & Dansi 🎶",
    "Mpiga Picha & Staili 📸",
    "Vichekesho & Maisha 😂"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileEditBottomSheet(
    creator: NgoniCreatorUi,
    onDismiss: () -> Unit,
    onSave: (
        displayName: String,
        bio: String,
        avatarColorHex: String,
        newAvatarUri: Uri?,
        clearAvatarPhoto: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember(creator.userId) { mutableStateOf(creator.displayName) }
    var bio by remember(creator.userId) { mutableStateOf(creator.bio) }
    var selectedColorHex by remember(creator.userId) { mutableStateOf(creator.avatarColorHex) }
    var pickedAvatarUri by remember(creator.userId) { mutableStateOf<Uri?>(null) }
    var clearAvatarPhoto by remember(creator.userId) { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedAvatarUri = uri
            clearAvatarPhoto = false
        }
    }

    val previewAvatarUri = when {
        clearAvatarPhoto -> ""
        pickedAvatarUri != null -> pickedAvatarUri.toString()
        else -> creator.avatarUri
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NgoniSurface,
        contentColor = NgoniText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.edit_profile),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = NgoniText
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("edit_profile_close")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = NgoniMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Profile Photo Picker Preview
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .clickable {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("edit_profile_avatar_picker"),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    CreatorAvatar(
                        displayName = name.ifBlank { creator.displayName },
                        username = creator.username,
                        colorHex = selectedColorHex,
                        avatarUri = previewAvatarUri,
                        size = 92.dp
                    )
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

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NgoniSurfaceVariant,
                            contentColor = NgoniGold
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("edit_profile_pick_photo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhotoCamera,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.edit_profile_photo),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    if (previewAvatarUri.isNotBlank()) {
                        TextButton(
                            onClick = {
                                pickedAvatarUri = null
                                clearAvatarPhoto = true
                            },
                            modifier = Modifier.testTag("edit_profile_remove_photo_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = null,
                                tint = NgoniRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.remove_profile_photo),
                                color = NgoniRed
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Avatar Color Swatches
            Text(
                text = stringResource(R.string.avatar_color_label),
                style = MaterialTheme.typography.labelLarge,
                color = NgoniMuted
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AvatarPaletteHex.forEach { hex ->
                    val swatchColor = parseHexColor(hex)
                    val isSelected = selectedColorHex.equals(hex, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(swatchColor)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) NgoniText else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { selectedColorHex = hex }
                            .testTag("avatar_color_${hex.removePrefix("#")}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = NgoniDarkInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(30) },
                label = { Text(stringResource(R.string.display_name_label)) },
                singleLine = true,
                trailingIcon = {
                    if (name.isNotEmpty()) {
                        IconButton(onClick = { name = "" }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = null,
                                tint = NgoniMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NgoniGold,
                    unfocusedBorderColor = NgoniLine,
                    focusedContainerColor = NgoniSurfaceVariant,
                    unfocusedContainerColor = NgoniSurfaceVariant,
                    focusedTextColor = NgoniText,
                    unfocusedTextColor = NgoniText
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_profile_name_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it.take(120) },
                label = { Text(stringResource(R.string.bio_label)) },
                placeholder = { Text(stringResource(R.string.bio_empty_prompt)) },
                minLines = 3,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NgoniGold,
                    unfocusedBorderColor = NgoniLine,
                    focusedContainerColor = NgoniSurfaceVariant,
                    unfocusedContainerColor = NgoniSurfaceVariant,
                    focusedTextColor = NgoniText,
                    unfocusedTextColor = NgoniText
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_profile_bio_input")
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${bio.length}/120",
                style = MaterialTheme.typography.bodySmall,
                color = NgoniMuted,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.quick_bio_label),
                style = MaterialTheme.typography.labelMedium,
                color = NgoniMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QUICK_BIO_SUGGESTIONS.forEach { preset ->
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = NgoniSurfaceVariant,
                        modifier = Modifier
                            .border(1.dp, NgoniLine, RoundedCornerShape(999.dp))
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { bio = preset }
                    ) {
                        Text(
                            text = preset,
                            style = MaterialTheme.typography.bodySmall,
                            color = NgoniText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            GradientPrimaryButton(
                text = stringResource(R.string.save_changes),
                onClick = {
                    onSave(name, bio, selectedColorHex, pickedAvatarUri, clearAvatarPhoto)
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "edit_profile_save_button"
            )
        }
    }
}
