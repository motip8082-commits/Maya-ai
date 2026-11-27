package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AssistantTaskDoc
import com.example.domain.model.CharacterExpression
import com.example.domain.model.DeviceEnergyStatus
import com.example.domain.model.MayaCharacter
import com.example.domain.model.WeatherSnapshot
import com.example.ui.components.MayaCharacterStage
import com.example.ui.components.MayaCrownLogo
import com.example.ui.components.MayaGlassCard
import com.example.ui.components.StopMayaPillButton
import com.example.ui.theme.MayaCardElevated
import com.example.ui.theme.MayaCyberCyan
import com.example.ui.theme.MayaElectricBlue
import com.example.ui.theme.MayaEmeraldSuccess
import com.example.ui.theme.MayaErrorRed
import com.example.ui.theme.MayaNavyDeep
import com.example.ui.theme.MayaNavySurface
import com.example.ui.theme.MayaNeonBorder
import com.example.ui.theme.MayaTextPrimary
import com.example.ui.theme.MayaTextSecondary
import com.example.ui.theme.MayaVioletBorder
import com.example.ui.theme.MayaVioletGlow
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    character: MayaCharacter,
    expression: CharacterExpression,
    lipSyncIntensity: Float,
    micRmsLevel: Float,
    lowSpecFallback: Boolean,
    userName: String,
    currentMood: String,
    energyStatus: DeviceEnergyStatus,
    weather: WeatherSnapshot,
    isListening: Boolean,
    isSpeaking: Boolean,
    isThinking: Boolean,
    streamingReply: String?,
    partialTranscript: String,
    recentTasks: List<AssistantTaskDoc>,
    onOpenDrawer: () -> Unit,
    onRequestWeatherRefresh: () -> Unit,
    onUpdateMood: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onStartVoiceMic: () -> Unit,
    onStopMaya: () -> Unit,
    onSaveJournal: (String, String) -> Unit,
    onOpenChat: () -> Unit,
    onOpenCharacterSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showMoodDialog by remember { mutableStateOf(false) }
    var showGameDialog by remember { mutableStateOf(false) }
    var showPadhatDialog by remember { mutableStateOf(false) }
    var showJournalDialog by remember { mutableStateOf(false) }

    val greetingText = remember {
        val hour = LocalTime.now().hour
        when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }
    val todayFormatted = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, d MMM"))
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // 1. TOP BAR: Hamburger menu, Maya crown logo, Maya title, Notification button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("home_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = stringResource(R.string.cd_menu),
                        tint = MayaTextPrimary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onOpenCharacterSelect)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    MayaCrownLogo(
                        size = 26.dp,
                        primaryColor = character.primaryGlow,
                        secondaryColor = character.secondaryGlow
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = character.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MayaTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = { showNotificationsSheet = true },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("home_notifications_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = stringResource(R.string.cd_notifications),
                        tint = MayaElectricBlue
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // 2. GREETING: Time-of-day + Actual User Profile Name + "How can I help you...?"
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "$greetingText, $userName",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MayaTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "How can I help you...?",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MayaCyberCyan
                )
            }

            Spacer(Modifier.height(12.dp))

            // 3. ENERGY CARD: Real device battery % & AI readiness
            MayaGlassCard(
                borderColor = character.primaryGlow.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (energyStatus.isCharging) Icons.Filled.BatteryChargingFull else Icons.Filled.BatteryStd,
                            contentDescription = "Energy Status",
                            tint = MayaEmeraldSuccess,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "System Energy",
                                style = MaterialTheme.typography.labelLarge,
                                color = MayaTextPrimary
                            )
                            Text(
                                text = energyStatus.statusText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MayaTextSecondary
                            )
                        }
                    }
                    Text(
                        text = if (energyStatus.batteryPercent > 0) "${energyStatus.batteryPercent}%" else "Ready",
                        style = MaterialTheme.typography.titleMedium,
                        color = MayaElectricBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (energyStatus.batteryPercent > 0) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { energyStatus.batteryPercent / 100f },
                        color = character.primaryGlow,
                        trackColor = MayaNavySurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // 4. MAIN 3D/2.5D CHARACTER STAGE
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(255.dp)
            ) {
                MayaCharacterStage(
                    character = character,
                    expression = expression,
                    lipSyncIntensity = lipSyncIntensity,
                    micRmsLevel = micRmsLevel,
                    lowSpecFallback = lowSpecFallback,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Live Speech / Streaming / Stop Maya Pill
            if (isSpeaking || isListening || isThinking || !streamingReply.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                MayaGlassCard(
                    borderColor = MayaVioletBorder,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isListening) {
                        Text(
                            text = if (partialTranscript.isBlank()) "Listening... speak in English, Hindi or Hinglish" else "\"$partialTranscript\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MayaCyberCyan
                        )
                    } else if (!streamingReply.isNullOrBlank()) {
                        Text(
                            text = streamingReply,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MayaTextPrimary,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable(onClick = onOpenChat)
                        )
                    } else if (isThinking) {
                        Text(
                            text = "${character.displayName} is thinking...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MayaVioletGlow
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        StopMayaPillButton(onStop = onStopMaya)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // 5. QUICK ACTIONS ROW: Game, Padhat, Journal
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                QuickActionButton(
                    icon = Icons.Filled.SportsEsports,
                    label = "Game",
                    accent = MayaElectricBlue,
                    onClick = { showGameDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_action_game")
                )
                QuickActionButton(
                    icon = Icons.Filled.School,
                    label = "Padhat",
                    accent = MayaVioletGlow,
                    onClick = { showPadhatDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_action_padhat")
                )
                QuickActionButton(
                    icon = Icons.Filled.Book,
                    label = "Journal",
                    accent = MayaCyberCyan,
                    onClick = { showJournalDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_action_journal")
                )
            }

            Spacer(Modifier.height(12.dp))

            // 6. INFORMATION CARDS ROW: Weather, Date, Mood
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                InfoMiniCard(
                    icon = Icons.Filled.WbSunny,
                    title = "Weather",
                    value = if (weather.isAvailable && weather.temperatureC != null) {
                        "${weather.temperatureC.toInt()}°C • ${weather.conditionLabel}"
                    } else if (weather.isLoading) {
                        "Updating..."
                    } else {
                        "Tap for GPS"
                    },
                    accent = MayaElectricBlue,
                    onClick = onRequestWeatherRefresh,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("info_card_weather")
                )
                InfoMiniCard(
                    icon = Icons.Filled.CalendarToday,
                    title = "Date",
                    value = todayFormatted,
                    accent = MayaCyberCyan,
                    onClick = {},
                    modifier = Modifier
                        .weight(1f)
                        .testTag("info_card_date")
                )
                InfoMiniCard(
                    icon = Icons.Filled.Mood,
                    title = "Mood",
                    value = currentMood,
                    accent = MayaVioletGlow,
                    onClick = { showMoodDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("info_card_mood")
                )
            }

            Spacer(Modifier.height(14.dp))

            // 7. HOME CHAT INPUT BAR: Mic, Text Input, Send / Stop
            MayaGlassCard(
                cornerRadius = 26.dp,
                borderColor = character.primaryGlow.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = {
                            if (isListening) onStopMaya() else onStartVoiceMic()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (isListening) MayaErrorRed.copy(alpha = 0.2f)
                                else character.primaryGlow.copy(alpha = 0.16f)
                            )
                            .testTag("home_mic_button")
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                            contentDescription = stringResource(R.string.cd_microphone),
                            tint = if (isListening) MayaErrorRed else character.primaryGlow
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = "Ask ${character.displayName}...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MayaTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = MayaTextPrimary,
                            unfocusedTextColor = MayaTextPrimary,
                            cursorColor = MayaElectricBlue
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (inputText.isNotBlank()) {
                                    onSendMessage(inputText)
                                    inputText = ""
                                }
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_chat_input")
                    )

                    Spacer(Modifier.width(6.dp))

                    IconButton(
                        onClick = {
                            if (isSpeaking) {
                                onStopMaya()
                            } else if (inputText.isNotBlank()) {
                                onSendMessage(inputText)
                                inputText = ""
                            } else {
                                onOpenChat()
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    if (isSpeaking) listOf(MayaErrorRed, MayaVioletGlow)
                                    else listOf(character.primaryGlow, character.secondaryGlow)
                                )
                            )
                            .testTag("home_send_button")
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.Send,
                            contentDescription = stringResource(R.string.cd_send),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
        }
    }

    // Notifications & Task Activity Sheet
    if (showNotificationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationsSheet = false },
            containerColor = MayaNavySurface,
            contentColor = MayaTextPrimary
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Assistant Activity & Alerts",
                    style = MaterialTheme.typography.titleLarge,
                    color = MayaTextPrimary
                )
                Spacer(Modifier.height(12.dp))
                if (recentTasks.isEmpty()) {
                    Text(
                        text = "No recent planned tasks or notifications yet. Ask ${character.displayName} to plan a study session, open an app, or set up a workflow!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MayaTextSecondary
                    )
                } else {
                    recentTasks.take(5).forEach { task ->
                        MayaGlassCard(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                            Text(task.title, style = MaterialTheme.typography.titleSmall, color = MayaTextPrimary)
                            Text("Status: ${task.status} • ${task.actionType}", style = MaterialTheme.typography.labelSmall, color = MayaElectricBlue)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Mood Picker Dialog
    if (showMoodDialog) {
        val moods = listOf("Focused", "Happy", "Calm", "Curious", "Energetic", "Relaxed")
        AlertDialog(
            onDismissRequest = { showMoodDialog = false },
            containerColor = MayaCardElevated,
            titleContentColor = MayaTextPrimary,
            textContentColor = MayaTextSecondary,
            title = { Text("Update Your Current Mood") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Maya adapts her tone to match how you feel.")
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            moods.chunked(3).forEach { rowMoods ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    rowMoods.forEach { m ->
                                        FilterChip(
                                            selected = m == currentMood,
                                            onClick = {
                                                onUpdateMood(m)
                                                showMoodDialog = false
                                            },
                                            label = { Text(m) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMoodDialog = false }) { Text("Close") }
            }
        )
    }

    // Game Quick Action Dialog
    if (showGameDialog) {
        AlertDialog(
            onDismissRequest = { showGameDialog = false },
            containerColor = MayaCardElevated,
            titleContentColor = MayaTextPrimary,
            textContentColor = MayaTextSecondary,
            title = { Text("Maya Voice & Mind Game") },
            text = {
                Text("Challenge ${character.displayName} in a rapid-fire trivia, riddle, or Hinglish word game!")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showGameDialog = false
                        onSendMessage("Let's play an interactive 3-question rapid trivia riddle game! Ask me Question 1 right now.")
                        onOpenChat()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MayaElectricBlue, contentColor = MayaNavyDeep)
                ) {
                    Text("Start Game")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGameDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Padhat (Study Mode) Quick Action Dialog
    if (showPadhatDialog) {
        var studyTopic by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPadhatDialog = false },
            containerColor = MayaCardElevated,
            titleContentColor = MayaTextPrimary,
            textContentColor = MayaTextSecondary,
            title = { Text("Padhat — Smart Study Coach") },
            text = {
                Column {
                    Text("Enter any topic in English, Hindi, or Hinglish and ${character.displayName} will break it down clearly.")
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = studyTopic,
                        onValueChange = { studyTopic = it },
                        label = { Text("Topic (e.g., Photosynthesis, Kotlin Flows)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val topic = studyTopic.trim().ifBlank { "a quick 3-minute science & tech revision" }
                        showPadhatDialog = false
                        onSendMessage("Padhat Study Mode: Explain $topic simply with 3 key takeaways and 1 quick quiz question.")
                        onOpenChat()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MayaVioletGlow, contentColor = Color.White)
                ) {
                    Text("Teach Me")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPadhatDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Journal Quick Action Dialog
    if (showJournalDialog) {
        var journalTitle by remember { mutableStateOf("") }
        var journalBody by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showJournalDialog = false },
            containerColor = MayaCardElevated,
            titleContentColor = MayaTextPrimary,
            textContentColor = MayaTextSecondary,
            title = { Text("Quick Daily Journal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = journalTitle,
                        onValueChange = { journalTitle = it },
                        label = { Text("Title (e.g., Today's Highlights)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = journalBody,
                        onValueChange = { journalBody = it },
                        label = { Text("What's on your mind?") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (journalBody.isNotBlank()) {
                            onSaveJournal(
                                journalTitle.trim().ifBlank { "Journal • $todayFormatted" },
                                journalBody.trim()
                            )
                            showJournalDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MayaElectricBlue, contentColor = MayaNavyDeep)
                ) {
                    Text("Save Entry")
                }
            },
            dismissButton = {
                TextButton(onClick = { showJournalDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MayaGlassCard(
        cornerRadius = 18.dp,
        borderColor = accent.copy(alpha = 0.45f),
        onClick = onClick,
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MayaTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun InfoMiniCard(
    icon: ImageVector,
    title: String,
    value: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MayaGlassCard(
        cornerRadius = 18.dp,
        borderColor = MayaNeonBorder,
        onClick = onClick,
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MayaTextSecondary,
                maxLines = 1
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = MayaTextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
