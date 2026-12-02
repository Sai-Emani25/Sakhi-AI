package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.model.IndianLanguage
import com.example.data.model.IndianLanguages
import com.example.data.remote.UserProfileRepository
import com.example.security.SakhiPrivacyGuard
import com.example.ui.screens.CalculatorDisguiseScreen
import com.example.ui.screens.CycleAndPcosTrackerScreen
import com.example.ui.screens.DiscreetServicesScreen
import com.example.ui.screens.LanguageOnboardingScreen
import com.example.ui.screens.SakhiAiChatScreen
import com.example.ui.screens.SakhiAuthScreen
import com.example.ui.screens.SakhiDashboardScreen
import com.example.ui.screens.SakhiTopHeader
import com.example.ui.screens.signOutFromSakhi
import com.example.ui.theme.MathBuddyAppTheme
import com.example.ui.viewmodel.CalculatorViewModel
import com.example.ui.viewmodel.ProfileUiState
import com.example.ui.viewmodel.SakhiViewModel
import com.example.ui.viewmodel.UserProfileViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.serialization.Serializable

@Serializable
data object CalculatorDisguiseRoute

@Serializable
data object SakhiVaultRoute

private enum class SakhiTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home),
    CYCLE("Cycle", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    CHAT("Didi AI", Icons.Rounded.Forum, Icons.Outlined.Forum),
    CARE("Care", Icons.Rounded.MedicalServices, Icons.Outlined.MedicalServices)
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun AppNavGraph(
    calculatorViewModel: CalculatorViewModel,
    sakhiViewModel: SakhiViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = CalculatorDisguiseRoute
    ) {
        composable<CalculatorDisguiseRoute> {
            CalculatorDisguiseScreen(
                viewModel = calculatorViewModel,
                onSecretUnlock = {
                    navController.navigate(SakhiVaultRoute) {
                        popUpTo(CalculatorDisguiseRoute) { inclusive = true }
                    }
                }
            )
        }

        composable<SakhiVaultRoute> {
            SakhiVaultGate(
                sakhiViewModel = sakhiViewModel,
                onQuickExit = {
                    sakhiViewModel.stopSpeaking()
                    sakhiViewModel.voiceHelper.stopListening()
                    calculatorViewModel.onClearPressed()
                    navController.navigate(CalculatorDisguiseRoute) {
                        popUpTo(SakhiVaultRoute) { inclusive = true }
                    }
                }
            )
        }
    }
}

@Composable
private fun SakhiVaultGate(
    sakhiViewModel: SakhiViewModel,
    onQuickExit: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val authFlow = remember { Firebase.auth.authStateFlow() }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    var isGuestMode by rememberSaveable { mutableStateOf(false) }
    var guestLanguageCode by rememberSaveable { mutableStateOf<String?>(null) }

    val handleQuickExit: () -> Unit = {
        isGuestMode = false
        guestLanguageCode = null
        sakhiViewModel.exitGuestMode()
        onQuickExit()
    }

    SakhiPrivacyGuard(onQuickExit = handleQuickExit)

    LaunchedEffect(currentUser?.uid) {
        if (currentUser != null && isGuestMode) {
            isGuestMode = false
            guestLanguageCode = null
            sakhiViewModel.exitGuestMode()
        }
    }

    MathBuddyAppTheme(inPrivateVault = true) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxSize()
        ) {
            val user = currentUser
            when {
                user == null && !isGuestMode -> {
                    BackHandler(onBack = handleQuickExit)
                    SakhiAuthScreen(
                        onAuthSuccess = { },
                        onContinueAsGuest = {
                            sakhiViewModel.enterGuestMode()
                            guestLanguageCode = null
                            isGuestMode = true
                        },
                        onQuickExit = handleQuickExit
                    )
                }

                user == null && isGuestMode -> {
                    val settings by sakhiViewModel.settings.collectAsStateWithLifecycle()
                    val isSpeaking by sakhiViewModel.voiceHelper.isSpeaking.collectAsStateWithLifecycle()
                    val exitGuestToAuth: () -> Unit = {
                        sakhiViewModel.stopSpeaking()
                        sakhiViewModel.voiceHelper.stopListening()
                        sakhiViewModel.exitGuestMode()
                        guestLanguageCode = null
                        isGuestMode = false
                    }

                    if (guestLanguageCode == null) {
                        BackHandler(onBack = exitGuestToAuth)
                        LanguageOnboardingScreen(
                            userDisplayName = "Guest",
                            isGuestMode = true,
                            initialLanguageCode = settings.selectedLanguage.code,
                            isSpeaking = isSpeaking,
                            isSaving = false,
                            saveError = null,
                            onPreviewSpeak = { lang ->
                                sakhiViewModel.voiceHelper.speak(lang.greeting, lang.code)
                            },
                            onStopSpeak = sakhiViewModel::stopSpeaking,
                            onConfirmLanguage = { lang ->
                                sakhiViewModel.stopSpeaking()
                                sakhiViewModel.selectLanguage(lang)
                                guestLanguageCode = lang.code
                            },
                            onSignOut = exitGuestToAuth,
                            onQuickExit = handleQuickExit
                        )
                    } else {
                        SakhiVaultShell(
                            sakhiViewModel = sakhiViewModel,
                            userDisplayName = "Guest",
                            userEmail = null,
                            isGuestMode = true,
                            onPersistLanguage = { lang ->
                                sakhiViewModel.selectLanguage(lang)
                                guestLanguageCode = lang.code
                            },
                            onSignOut = exitGuestToAuth,
                            onQuickExit = handleQuickExit
                        )
                    }
                }

                user != null -> {
                    key(user.uid) {
                        val userProfileViewModel: UserProfileViewModel = viewModel(
                            key = user.uid,
                            factory = viewModelFactory {
                                initializer {
                                    val app = checkNotNull(this[APPLICATION_KEY])
                                    val db = FirebaseFirestore.getInstance(
                                        app.getString(R.string.firestore_database_id)
                                    )
                                    UserProfileViewModel(
                                        repository = UserProfileRepository(db),
                                        currentUserId = user.uid
                                    )
                                }
                            }
                        )

                        val profileState by userProfileViewModel.profileState.collectAsStateWithLifecycle()
                        val isSaving by userProfileViewModel.isSaving.collectAsStateWithLifecycle()
                        val saveError by userProfileViewModel.saveError.collectAsStateWithLifecycle()
                        val settings by sakhiViewModel.settings.collectAsStateWithLifecycle()
                        val isSpeaking by sakhiViewModel.voiceHelper.isSpeaking.collectAsStateWithLifecycle()

                        val handleSignOut: () -> Unit = {
                            sakhiViewModel.stopSpeaking()
                            sakhiViewModel.voiceHelper.stopListening()
                            signOutFromSakhi(credentialManager, scope)
                        }

                        when (val state = profileState) {
                            ProfileUiState.Loading -> {
                                BackHandler(onBack = handleQuickExit)
                                SakhiProfileLoadingScreen(onQuickExit = handleQuickExit)
                            }

                            is ProfileUiState.Error -> {
                                BackHandler(onBack = handleQuickExit)
                                SakhiProfileErrorScreen(
                                    message = state.message,
                                    onRetry = userProfileViewModel::retryLoadProfile,
                                    onSignOut = handleSignOut,
                                    onQuickExit = handleQuickExit
                                )
                            }

                            is ProfileUiState.Ready -> {
                                val profile = state.profile
                                if (profile == null || !profile.languageSetupCompleted) {
                                    BackHandler(onBack = handleQuickExit)
                                    LanguageOnboardingScreen(
                                        userDisplayName = user.displayName,
                                        userEmail = user.email,
                                        isGuestMode = false,
                                        initialLanguageCode = profile?.selectedLanguageCode
                                            ?: settings.selectedLanguage.code,
                                        isSpeaking = isSpeaking,
                                        isSaving = isSaving,
                                        saveError = saveError,
                                        onPreviewSpeak = { lang ->
                                            sakhiViewModel.voiceHelper.speak(lang.greeting, lang.code)
                                        },
                                        onStopSpeak = sakhiViewModel::stopSpeaking,
                                        onConfirmLanguage = { lang ->
                                            sakhiViewModel.stopSpeaking()
                                            userProfileViewModel.saveSelectedLanguage(
                                                language = lang,
                                                displayName = user.displayName
                                            ) {
                                                sakhiViewModel.selectLanguage(lang)
                                            }
                                        },
                                        onSignOut = handleSignOut,
                                        onQuickExit = handleQuickExit
                                    )
                                } else {
                                    LaunchedEffect(profile.selectedLanguageCode) {
                                        val syncedLanguage = IndianLanguages.findByCode(profile.selectedLanguageCode)
                                        if (settings.selectedLanguage.code != syncedLanguage.code) {
                                            sakhiViewModel.selectLanguage(syncedLanguage)
                                        }
                                    }

                                    SakhiVaultShell(
                                        sakhiViewModel = sakhiViewModel,
                                        userDisplayName = user.displayName,
                                        userEmail = user.email,
                                        isGuestMode = false,
                                        onPersistLanguage = { lang ->
                                            userProfileViewModel.saveSelectedLanguage(
                                                language = lang,
                                                displayName = user.displayName
                                            ) {
                                                sakhiViewModel.selectLanguage(lang)
                                            }
                                        },
                                        onSignOut = handleSignOut,
                                        onQuickExit = handleQuickExit
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SakhiProfileLoadingScreen(onQuickExit: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        SakhiTopHeader(
            title = "Sakhi",
            subtitle = "Opening your private space...",
            onQuickExit = onQuickExit
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator()
                Text(
                    text = "Loading your language and settings...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun SakhiProfileErrorScreen(
    message: String,
    onRetry: () -> Unit,
    onSignOut: () -> Unit,
    onQuickExit: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        SakhiTopHeader(
            title = "Sakhi",
            subtitle = "Account check needed",
            onQuickExit = onQuickExit
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Could not load your profile",
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onRetry,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Try Again")
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Sign Out / Switch Account")
                    }
                }
            }
        }
    }
}

@Composable
private fun SakhiVaultShell(
    sakhiViewModel: SakhiViewModel,
    userDisplayName: String?,
    userEmail: String?,
    isGuestMode: Boolean,
    onPersistLanguage: (IndianLanguage) -> Unit,
    onSignOut: () -> Unit,
    onQuickExit: () -> Unit
) {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var careInitialTab by rememberSaveable { mutableIntStateOf(0) }

    BackHandler {
        if (selectedTabIndex != 0) {
            selectedTabIndex = 0
        } else {
            onQuickExit()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedWidth = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0.dp),
            bottomBar = {
                if (!isExpandedWidth) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        SakhiTab.entries.forEachIndexed { index, tab ->
                            val selected = selectedTabIndex == index
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTabIndex = index },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpandedWidth) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        SakhiTab.entries.forEachIndexed { index, tab ->
                            val selected = selectedTabIndex == index
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectedTabIndex = index },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (SakhiTab.entries[selectedTabIndex]) {
                        SakhiTab.HOME -> SakhiDashboardScreen(
                            viewModel = sakhiViewModel,
                            userDisplayName = userDisplayName,
                            userEmail = userEmail,
                            isGuestMode = isGuestMode,
                            onSignOut = onSignOut,
                            onNavigateToCycle = { selectedTabIndex = SakhiTab.CYCLE.ordinal },
                            onNavigateToChat = { selectedTabIndex = SakhiTab.CHAT.ordinal },
                            onNavigateToAsha = {
                                careInitialTab = 0
                                selectedTabIndex = SakhiTab.CARE.ordinal
                            },
                            onNavigateToPlainBox = {
                                careInitialTab = 1
                                selectedTabIndex = SakhiTab.CARE.ordinal
                            },
                            onQuickExit = onQuickExit
                        )
                        SakhiTab.CYCLE -> CycleAndPcosTrackerScreen(
                            viewModel = sakhiViewModel,
                            onNavigateToAsha = {
                                careInitialTab = 0
                                selectedTabIndex = SakhiTab.CARE.ordinal
                            },
                            onQuickExit = onQuickExit
                        )
                        SakhiTab.CHAT -> SakhiAiChatScreen(
                            viewModel = sakhiViewModel,
                            onLanguagePersisted = onPersistLanguage,
                            onQuickExit = onQuickExit
                        )
                        SakhiTab.CARE -> DiscreetServicesScreen(
                            viewModel = sakhiViewModel,
                            initialTab = careInitialTab,
                            onQuickExit = onQuickExit
                        )
                    }
                }
            }
        }
    }
}
