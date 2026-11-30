package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.onGoogleSignInClicked
import com.example.model.NgoniValidation
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.KenteAccentBar
import com.example.ui.components.NgoniLogo
import com.example.ui.theme.NgoniBg
import com.example.ui.theme.NgoniDarkInk
import com.example.ui.theme.NgoniGold
import com.example.ui.theme.NgoniGreen
import com.example.ui.theme.NgoniLine
import com.example.ui.theme.NgoniMuted
import com.example.ui.theme.NgoniOrange
import com.example.ui.theme.NgoniRed
import com.example.ui.theme.NgoniSurface
import com.example.ui.theme.NgoniSurfaceVariant
import com.example.ui.theme.NgoniText

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NgoniBg)
            .background(
                Brush.radialGradient(
                    colors = listOf(NgoniGold.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(180f, 180f),
                    radius = 700f
                )
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(NgoniGreen.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(900f, 1700f),
                    radius = 750f
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            NgoniLogo(size = 86.dp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayLarge,
                color = NgoniText
            )
            Spacer(modifier = Modifier.height(10.dp))
            KenteAccentBar()
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.tagline),
                style = MaterialTheme.typography.bodyLarge,
                color = NgoniMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            Spacer(modifier = Modifier.height(32.dp))

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NgoniRed,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 14.dp)
                )
            }

            Button(
                onClick = {
                    isLoading = true
                    errorMessage = null
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                        }
                    )
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NgoniGold,
                    contentColor = NgoniDarkInk,
                    disabledContainerColor = NgoniGold.copy(alpha = 0.6f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = NgoniDarkInk,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text(
                        text = stringResource(R.string.sign_in_google),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.terms_notice),
                style = MaterialTheme.typography.bodySmall,
                color = NgoniMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateProfileOnboardingScreen(
    suggestedDisplayName: String,
    isSubmitting: Boolean,
    serverError: String?,
    onCreateProfile: (username: String, displayName: String) -> Unit
) {
    var username by rememberSaveable { mutableStateOf("") }
    var displayName by rememberSaveable { mutableStateOf(suggestedDisplayName.take(30)) }
    var localError by remember { mutableStateOf<String?>(null) }

    val submitAction = {
        val normalized = NgoniValidation.normalizeUsername(username)
        if (!NgoniValidation.validUsername(normalized)) {
            localError = "Jina la mtumiaji liwe na herufi 3–20 (a-z, 0-9, _ au .)."
        } else {
            localError = null
            onCreateProfile(normalized, displayName)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NgoniBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NgoniLogo(size = 64.dp)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.create_profile_title),
                style = MaterialTheme.typography.headlineMedium,
                color = NgoniText
            )
            Spacer(modifier = Modifier.height(8.dp))
            KenteAccentBar(width = 92.dp)
            Spacer(modifier = Modifier.height(24.dp))

            val suggestions = remember(suggestedDisplayName) {
                NgoniValidation.suggestUsernames(suggestedDisplayName)
            }
            if (suggestions.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.username_suggestions),
                    style = MaterialTheme.typography.labelMedium,
                    color = NgoniMuted,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestions.forEach { candidate ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (username == candidate) {
                                NgoniGold.copy(alpha = 0.22f)
                            } else {
                                NgoniSurfaceVariant
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    username = candidate
                                    localError = null
                                }
                                .testTag("onboarding_suggestion_$candidate")
                        ) {
                            Text(
                                text = "@$candidate",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (username == candidate) NgoniGold else NgoniText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            OutlinedTextField(
                value = username,
                onValueChange = { username = it.lowercase().take(20) },
                label = { Text(stringResource(R.string.username_label)) },
                placeholder = { Text(stringResource(R.string.username_placeholder)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NgoniGold,
                    unfocusedBorderColor = NgoniLine,
                    focusedContainerColor = NgoniSurface,
                    unfocusedContainerColor = NgoniSurface,
                    focusedTextColor = NgoniText,
                    unfocusedTextColor = NgoniText
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_username_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it.take(30) },
                label = { Text(stringResource(R.string.display_name_label)) },
                placeholder = { Text(stringResource(R.string.display_name_placeholder)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submitAction() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NgoniGold,
                    unfocusedBorderColor = NgoniLine,
                    focusedContainerColor = NgoniSurface,
                    unfocusedContainerColor = NgoniSurface,
                    focusedTextColor = NgoniText,
                    unfocusedTextColor = NgoniText
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_display_name_input")
            )

            val displayedError = localError ?: serverError
            if (!displayedError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = displayedError,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NgoniRed,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            GradientPrimaryButton(
                text = if (isSubmitting) "Inahifadhi…" else stringResource(R.string.finish_signup),
                onClick = submitAction,
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth(),
                testTag = "onboarding_submit_button"
            )
        }
    }
}
