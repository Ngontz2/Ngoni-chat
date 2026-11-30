package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.NgoniRepository
import com.example.model.UiState
import com.example.notifications.NgoniNotificationManager
import com.example.ui.NgoniViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreateProfileOnboardingScreen
import com.example.ui.screens.MainScreen
import com.example.ui.screens.NotificationDeepLink
import com.example.ui.theme.NgoniBg
import com.example.ui.theme.NgoniGold
import com.example.ui.theme.NgoniRed
import com.example.ui.theme.NgoniSurfaceVariant
import com.example.ui.theme.NgoniText
import com.example.ui.theme.NgoniTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainActivity : ComponentActivity() {
    private val pendingDeepLinkFlow = MutableStateFlow<NotificationDeepLink?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NgoniNotificationManager.ensureChannel(this)
        handleNotificationIntent(intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            NgoniTheme {
                val deepLink by pendingDeepLinkFlow.asStateFlow().collectAsStateWithLifecycle()
                AppContent(
                    pendingDeepLink = deepLink,
                    onConsumeDeepLink = { pendingDeepLinkFlow.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val type = intent?.getStringExtra(NgoniNotificationManager.EXTRA_NOTIF_TYPE)
        val targetId = intent?.getStringExtra(NgoniNotificationManager.EXTRA_NOTIF_TARGET_ID)
        val notifId = intent?.getStringExtra(NgoniNotificationManager.EXTRA_NOTIF_ID).orEmpty()
        if (!type.isNullOrBlank() && !targetId.isNullOrBlank()) {
            pendingDeepLinkFlow.value = NotificationDeepLink(
                notifId = notifId,
                type = type,
                targetId = targetId
            )
            intent.removeExtra(NgoniNotificationManager.EXTRA_NOTIF_TYPE)
            intent.removeExtra(NgoniNotificationManager.EXTRA_NOTIF_TARGET_ID)
            intent.removeExtra(NgoniNotificationManager.EXTRA_NOTIF_ID)
        }
    }
}

@Composable
fun AppContent(
    pendingDeepLink: NotificationDeepLink? = null,
    onConsumeDeepLink: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    var autoSignInChecked by remember { mutableStateOf(Firebase.auth.currentUser != null) }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { autoSignInChecked = true },
                onUnauthenticated = { autoSignInChecked = true },
                scope = scope
            )
        } else {
            autoSignInChecked = true
        }
    }

    val user = currentUser
    if (!autoSignInChecked && user == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NgoniBg),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = NgoniGold)
        }
    } else if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        val uid = user.uid
        key(uid) {
            val viewModel: NgoniViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        NgoniViewModel(
                            repository = NgoniRepository(app),
                            currentUserId = uid,
                            appContext = app.applicationContext
                        )
                    }
                }
            )
            NgoniAuthenticatedShell(
                viewModel = viewModel,
                suggestedDisplayName = user.displayName ?: "",
                pendingDeepLink = pendingDeepLink,
                onConsumeDeepLink = onConsumeDeepLink,
                onLogout = {
                    signOut(credentialManager = credentialManager, scope = scope)
                }
            )
        }
    }
}

@Composable
private fun NgoniAuthenticatedShell(
    viewModel: NgoniViewModel,
    suggestedDisplayName: String,
    pendingDeepLink: NotificationDeepLink?,
    onConsumeDeepLink: () -> Unit,
    onLogout: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NgoniBg)
    ) {
        when (val s = state) {
            UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = NgoniGold)
                }
            }

            is UiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = s.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = NgoniRed,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onLogout,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NgoniSurfaceVariant,
                            contentColor = NgoniText
                        )
                    ) {
                        Text(stringResource(R.string.logout))
                    }
                }
            }

            is UiState.Success -> {
                val data = s.data
                if (data.needsProfileSetup) {
                    CreateProfileOnboardingScreen(
                        suggestedDisplayName = suggestedDisplayName,
                        isSubmitting = isSubmitting,
                        serverError = actionError,
                        onCreateProfile = { username, displayName ->
                            viewModel.createProfile(username, displayName)
                        }
                    )
                } else {
                    MainScreen(
                        data = data,
                        isSubmitting = isSubmitting,
                        actionError = actionError,
                        pendingDeepLink = pendingDeepLink,
                        onConsumeDeepLink = onConsumeDeepLink,
                        viewModel = viewModel,
                        onLogout = onLogout
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 84.dp, start = 16.dp, end = 16.dp)
        )
    }
}
