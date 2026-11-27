package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.attemptAutoSignIn
import com.example.auth.authStateFlow
import com.example.auth.configureAppCheck
import com.example.data.local.MayaLocalDatabase
import com.example.data.local.MayaPreferencesStore
import com.example.data.remote.MayaAiRepository
import com.example.data.remote.MayaFirestoreRepository
import com.example.device.DeviceControlExecutor
import com.example.domain.model.AssistantLanguage
import com.example.domain.model.MayaCharacter
import com.example.domain.model.UiState
import com.example.ui.components.MayaBottomNavigationBar
import com.example.ui.components.MayaCosmicBackground
import com.example.ui.components.MayaCrownLogo
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CharacterSelectionScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LocationScreen
import com.example.ui.screens.MemoryScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.screens.VisionCameraScreen
import com.example.ui.theme.MayaCardElevated
import com.example.ui.theme.MayaElectricBlue
import com.example.ui.theme.MayaNavyDeep
import com.example.ui.theme.MayaNavySurface
import com.example.ui.theme.MayaTextPrimary
import com.example.ui.theme.MayaTextSecondary
import com.example.ui.theme.MayaTheme
import com.example.viewmodel.MayaViewModel
import com.example.voice.SpeechEngine
import com.example.voice.VoiceEngine
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object MayaRoutes {
    const val HOME = "home"
    const val CHAT = "chat"
    const val CHARACTERS = "characters"
    const val TOOLS = "tools"
    const val SETTINGS = "settings"
    const val MEMORY = "memory"
    const val LOCATION = "location"
    const val MORE = "more"
    const val VISION = "vision"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory Firebase App Check wiring with launch intent BEFORE UI/ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            MayaTheme {
                MayaAppRoot()
            }
        }
    }
}

@Composable
fun MayaAppRoot() {
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isInitializing by remember { mutableStateOf(true) }
    var initProgress by remember { mutableFloatStateOf(0.15f) }
    var initStatus by remember { mutableStateOf("Initializing Firebase App Check & AI Core...") }

    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    LaunchedEffect(Unit) {
        // Real initialization steps
        initProgress = 0.25f
        initStatus = "Verifying Firebase & AI Logic..."
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        delay(180L)

        initProgress = 0.55f
        initStatus = "Loading Local Memory & Preferences..."
        MayaLocalDatabase.getInstance(context)
        MayaPreferencesStore(context).preferencesFlow.first()
        delay(160L)

        initProgress = 0.80f
        initStatus = "Checking Google Sign-In Session..."
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(context, credentialManager)
        }

        initProgress = 1.0f
        initStatus = "Maya Assistant Ready"
        delay(220L)
        isInitializing = false
    }

    if (isInitializing) {
        SplashScreen(
            initProgress = initProgress,
            initStatusText = initStatus
        )
    } else if (currentUser == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        val user = currentUser!!
        key(user.uid) {
            AuthenticatedMayaShell(user = user)
        }
    }
}

@Composable
private fun AuthenticatedMayaShell(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    val voiceEngine = remember(context) { VoiceEngine(context) }
    val speechEngine = remember(context) { SpeechEngine(context) }

    DisposableEffect(Unit) {
        onDispose {
            speechEngine.stopListening()
            voiceEngine.shutdown()
        }
    }

    val viewModel: MayaViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val localDb = MayaLocalDatabase.getInstance(app)
                val firestoreRepo = MayaFirestoreRepository(db, localDb)
                MayaViewModel(
                    currentUserId = user.uid,
                    initialDisplayName = user.displayName ?: "Friend",
                    initialEmail = user.email,
                    firestoreRepo = firestoreRepo,
                    aiRepo = MayaAiRepository(),
                    prefsStore = MayaPreferencesStore(app),
                    voiceEngine = voiceEngine,
                    speechEngine = speechEngine,
                    deviceExecutor = DeviceControlExecutor(app)
                )
            }
        }
    )

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val memoriesState by viewModel.memoriesState.collectAsStateWithLifecycle()
    val messagesState by viewModel.messagesState.collectAsStateWithLifecycle()
    val tasksState by viewModel.tasksState.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val isListening by viewModel.isListening.collectAsStateWithLifecycle()
    val isThinking by viewModel.isThinking.collectAsStateWithLifecycle()
    val lipSync by viewModel.lipSyncIntensity.collectAsStateWithLifecycle()
    val micRms by viewModel.micRmsLevel.collectAsStateWithLifecycle()
    val partialTranscript by viewModel.partialTranscript.collectAsStateWithLifecycle()
    val streamingReply by viewModel.streamingReply.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()
    val weather by viewModel.weatherState.collectAsStateWithLifecycle()
    val energy by viewModel.energyStatus.collectAsStateWithLifecycle()
    val expression by viewModel.characterExpression.collectAsStateWithLifecycle()
    val ttsStatus by viewModel.ttsStatus.collectAsStateWithLifecycle()
    val wakeWordRunning by viewModel.wakeWordRunning.collectAsStateWithLifecycle()
    val pendingSensitive by viewModel.pendingSensitiveAction.collectAsStateWithLifecycle()
    val activeTaskPlan by viewModel.activePlannedTask.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val visionResult by viewModel.visionResult.collectAsStateWithLifecycle()
    val visionLoading by viewModel.visionLoading.collectAsStateWithLifecycle()
    val visionError by viewModel.visionError.collectAsStateWithLifecycle()
    val backupExportJson by viewModel.backupExportJson.collectAsStateWithLifecycle()

    val profileDoc = (profileState as? UiState.Success)?.data
    val activeCharacter = MayaCharacter.fromId(profileDoc?.selectedCharacterId ?: preferences.selectedCharacterId)
    val activeLanguage = AssistantLanguage.fromCode(profileDoc?.preferredLanguage ?: preferences.preferredLanguage)
    val displayName = profileDoc?.displayName?.takeIf { it.isNotBlank() }
        ?: preferences.customDisplayName.takeIf { it.isNotBlank() }
        ?: user.displayName
        ?: "Friend"
    val currentMood = profileDoc?.currentMood?.takeIf { it.isNotBlank() } ?: preferences.currentMood

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.startVoiceListening()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Microphone permission is needed for voice input.")
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val ok = results[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (ok) {
            viewModel.refreshLocationAndWeather()
        }
    }

    val requestVoiceStart: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            if (isSpeaking || isThinking || isListening) {
                viewModel.stopMaya()
            } else {
                viewModel.startVoiceListening()
            }
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    LaunchedEffect(Unit) {
        val hasLoc = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasLoc) {
            viewModel.refreshLocationAndWeather()
        }
    }

    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route ?: MayaRoutes.HOME

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(MayaRoutes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MayaNavySurface,
                drawerContentColor = MayaTextPrimary
            ) {
                Column(modifier = Modifier.statusBarsPadding().padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MayaCrownLogo(size = 30.dp, primaryColor = activeCharacter.primaryGlow, secondaryColor = activeCharacter.secondaryGlow)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Maya AI", style = MaterialTheme.typography.titleLarge, color = MayaTextPrimary)
                            Text("Active: ${activeCharacter.displayName}", style = MaterialTheme.typography.labelSmall, color = activeCharacter.primaryGlow)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = MayaElectricBlue.copy(alpha = 0.25f))
                    Spacer(Modifier.height(8.dp))
                }

                val drawerItems = listOf(
                    Triple(MayaRoutes.HOME, "Home", Icons.Filled.Home),
                    Triple(MayaRoutes.CHAT, "Chat", Icons.Filled.ChatBubble),
                    Triple(MayaRoutes.CHARACTERS, "Characters", Icons.Filled.Face),
                    Triple(MayaRoutes.TOOLS, "Scout & Tools", Icons.Filled.Explore),
                    Triple(MayaRoutes.VISION, "AI Vision Camera", Icons.Filled.CameraAlt),
                    Triple(MayaRoutes.MEMORY, "Memory & Notes", Icons.Filled.Bookmark),
                    Triple(MayaRoutes.LOCATION, "Location & Weather", Icons.Filled.LocationOn),
                    Triple(MayaRoutes.SETTINGS, "Settings", Icons.Filled.Settings),
                    Triple(MayaRoutes.MORE, "More & Capabilities", Icons.Filled.Info)
                )

                drawerItems.forEach { (route, label, icon) ->
                    NavigationDrawerItem(
                        label = { Text(label) },
                        selected = currentRoute == route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navigateTo(route)
                        },
                        icon = { Icon(icon, contentDescription = null) },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = MayaElectricBlue.copy(alpha = 0.16f),
                            selectedIconColor = MayaElectricBlue,
                            selectedTextColor = MayaTextPrimary,
                            unselectedIconColor = MayaTextSecondary,
                            unselectedTextColor = MayaTextSecondary
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
        }
    ) {
        MayaCosmicBackground(
            accentPrimary = activeCharacter.primaryGlow,
            accentSecondary = activeCharacter.secondaryGlow,
            modifier = Modifier.fillMaxSize()
        ) {
            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    MayaBottomNavigationBar(
                        currentRoute = currentRoute,
                        isListening = isListening,
                        isSpeaking = isSpeaking,
                        onNavigate = { navigateTo(it) },
                        onCenterMicClick = requestVoiceStart
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = MayaRoutes.HOME
                    ) {
                        composable(MayaRoutes.HOME) {
                            HomeScreen(
                                character = activeCharacter,
                                expression = expression,
                                lipSyncIntensity = lipSync,
                                micRmsLevel = micRms,
                                lowSpecFallback = preferences.lowSpec2dFallback,
                                userName = displayName,
                                currentMood = currentMood,
                                energyStatus = energy,
                                weather = weather,
                                isListening = isListening,
                                isSpeaking = isSpeaking,
                                isThinking = isThinking,
                                streamingReply = streamingReply,
                                partialTranscript = partialTranscript,
                                recentTasks = (tasksState as? UiState.Success)?.data.orEmpty(),
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onRequestWeatherRefresh = {
                                    val hasLoc = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                    if (hasLoc) {
                                        viewModel.refreshLocationAndWeather()
                                    } else {
                                        locationPermissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                                Manifest.permission.ACCESS_FINE_LOCATION
                                            )
                                        )
                                    }
                                },
                                onUpdateMood = { viewModel.updateMood(it) },
                                onSendMessage = { viewModel.sendPrompt(it) },
                                onStartVoiceMic = requestVoiceStart,
                                onStopMaya = { viewModel.stopMaya() },
                                onSaveJournal = { title, body ->
                                    viewModel.saveMemory(title, body, "journal", favourite = false)
                                },
                                onOpenChat = { navigateTo(MayaRoutes.CHAT) },
                                onOpenCharacterSelect = { navigateTo(MayaRoutes.CHARACTERS) }
                            )
                        }

                        composable(MayaRoutes.CHAT) {
                            ChatScreen(
                                character = activeCharacter,
                                messagesState = messagesState,
                                streamingReply = streamingReply,
                                isThinking = isThinking,
                                isListening = isListening,
                                isSpeaking = isSpeaking,
                                partialTranscript = partialTranscript,
                                aiError = aiError,
                                activeTaskPlan = activeTaskPlan,
                                onBack = { navController.popBackStack() },
                                onSendMessage = { viewModel.sendPrompt(it) },
                                onRetry = { viewModel.retryLastPrompt() },
                                onStartVoiceMic = requestVoiceStart,
                                onStopMaya = { viewModel.stopMaya() },
                                onSpeakMessage = { viewModel.speakMessage(it) },
                                onToggleFavourite = { viewModel.toggleMessageFavourite(it) },
                                onAnalyzePhoto = { bmp, prompt ->
                                    viewModel.analyzeVisionImage(bmp, prompt)
                                    navigateTo(MayaRoutes.VISION)
                                },
                                onClearHistory = { viewModel.clearChatHistory() },
                                onDismissTaskPlan = { viewModel.dismissPlannedTask() }
                            )
                        }

                        composable(MayaRoutes.CHARACTERS) {
                            CharacterSelectionScreen(
                                activeCharacter = activeCharacter,
                                onSelectCharacter = { viewModel.selectCharacter(it) },
                                onPreviewVoice = { viewModel.previewCharacterVoice(it) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(MayaRoutes.TOOLS) {
                            ToolsScreen(
                                tasksState = tasksState,
                                onBack = { navController.popBackStack() },
                                onRunTaskPlanner = { viewModel.runTaskPlanner(it) },
                                onDeviceShortcut = { action, query -> viewModel.executeDeviceShortcut(action, query) },
                                onOpenMemory = { navigateTo(MayaRoutes.MEMORY) },
                                onOpenSettings = { navigateTo(MayaRoutes.SETTINGS) },
                                onOpenCameraVision = { navigateTo(MayaRoutes.VISION) },
                                onOpenLocation = { navigateTo(MayaRoutes.LOCATION) },
                                onOpenMore = { navigateTo(MayaRoutes.MORE) }
                            )
                        }

                        composable(MayaRoutes.VISION) {
                            VisionCameraScreen(
                                visionResult = visionResult,
                                visionLoading = visionLoading,
                                visionError = visionError,
                                onAnalyzeBitmap = { bmp, prompt -> viewModel.analyzeVisionImage(bmp, prompt) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(MayaRoutes.SETTINGS) {
                            SettingsScreen(
                                preferences = preferences,
                                activeCharacter = activeCharacter,
                                activeLanguage = activeLanguage,
                                userName = displayName,
                                userEmail = user.email,
                                ttsStatus = ttsStatus,
                                wakeWordRunning = wakeWordRunning,
                                backupExportJson = backupExportJson,
                                onBack = { navController.popBackStack() },
                                onOpenCharacters = { navigateTo(MayaRoutes.CHARACTERS) },
                                onOpenMore = { navigateTo(MayaRoutes.MORE) },
                                onUpdateVoiceEnabled = { viewModel.updateVoiceEnabled(it) },
                                onUpdateHandsFree = { viewModel.updateHandsFreeEnabled(it) },
                                onUpdateSpeechRate = { viewModel.updateSpeechRate(it) },
                                onUpdateLanguage = { viewModel.updateLanguage(it) },
                                onUpdateDisplayName = { viewModel.updateDisplayName(it) },
                                onUpdateLowSpecFallback = { viewModel.updateLowSpecFallback(it) },
                                onUpdateWakeWord = { viewModel.updateWakeWordEnabled(it) },
                                onUpdateCloudBackup = { viewModel.updateCloudBackupEnabled(it) },
                                onTestVoice = { viewModel.previewCharacterVoice(activeCharacter) },
                                onSyncBackupNow = { viewModel.syncCloudBackupNow() },
                                onExportBackup = { viewModel.exportBackupSummary() },
                                onDismissBackupExport = { viewModel.dismissBackupExport() }
                            )
                        }

                        composable(MayaRoutes.MEMORY) {
                            MemoryScreen(
                                memoriesState = memoriesState,
                                messagesState = messagesState,
                                onBack = { navController.popBackStack() },
                                onAddMemory = { t, c, cat, fav -> viewModel.saveMemory(t, c, cat, fav) },
                                onUpdateMemory = { m, t, c, cat, fav -> viewModel.updateMemory(m, t, c, cat, fav) },
                                onDeleteMemory = { viewModel.deleteMemory(it) },
                                onClearAllMemories = { viewModel.clearAllMemories() }
                            )
                        }

                        composable(MayaRoutes.LOCATION) {
                            LocationScreen(
                                weather = weather,
                                onRefreshLocationWeather = { viewModel.refreshLocationAndWeather() },
                                onOpenNearbySearch = { query -> viewModel.executeDeviceShortcut("nearby", query) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(MayaRoutes.MORE) {
                            MoreScreen(
                                onBack = { navController.popBackStack() },
                                onShareApp = { viewModel.shareMayaApp() },
                                onSaveFeedbackMemory = { title, content ->
                                    viewModel.saveMemory(title, content, "note", favourite = true)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    pendingSensitive?.let { action ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissSensitiveAction() },
            containerColor = MayaCardElevated,
            titleContentColor = MayaTextPrimary,
            textContentColor = MayaTextSecondary,
            icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MayaElectricBlue) },
            title = { Text(action.title) },
            text = { Text(action.description) },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmSensitiveAction() },
                    colors = ButtonDefaults.buttonColors(containerColor = MayaElectricBlue, contentColor = MayaNavyDeep)
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissSensitiveAction() }) { Text("Cancel") }
            }
        )
    }
}
