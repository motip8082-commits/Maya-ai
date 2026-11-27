package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import com.example.auth.signOutUser
import com.example.data.local.LocalAppPreferences
import com.example.domain.model.AssistantLanguage
import com.example.domain.model.MayaCharacter
import com.example.ui.components.MayaGlassCard
import com.example.ui.theme.MayaCardElevated
import com.example.ui.theme.MayaCyberCyan
import com.example.ui.theme.MayaElectricBlue
import com.example.ui.theme.MayaErrorRed
import com.example.ui.theme.MayaNavyDeep
import com.example.ui.theme.MayaTextPrimary
import com.example.ui.theme.MayaTextSecondary
import com.example.ui.theme.MayaVioletGlow
import com.example.voice.HeyMayaWakeWordService

@Composable
fun SettingsScreen(
    preferences: LocalAppPreferences,
    activeCharacter: MayaCharacter,
    activeLanguage: AssistantLanguage,
    userName: String,
    userEmail: String?,
    ttsStatus: String,
    wakeWordRunning: Boolean,
    backupExportJson: String?,
    onBack: () -> Unit,
    onOpenCharacters: () -> Unit,
    onOpenMore: () -> Unit,
    onUpdateVoiceEnabled: (Boolean) -> Unit,
    onUpdateHandsFree: (Boolean) -> Unit,
    onUpdateSpeechRate: (Double) -> Unit,
    onUpdateLanguage: (AssistantLanguage) -> Unit,
    onUpdateDisplayName: (String) -> Unit,
    onUpdateLowSpecFallback: (Boolean) -> Unit,
    onUpdateWakeWord: (Boolean) -> Unit,
    onUpdateCloudBackup: (Boolean) -> Unit,
    onTestVoice: () -> Unit,
    onSyncBackupNow: () -> Unit,
    onExportBackup: () -> Unit,
    onDismissBackupExport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var editableName by remember(userName) { mutableStateOf(userName) }

    val wakePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val micOk = results[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (micOk) {
            onUpdateWakeWord(true)
            ContextCompat.startForegroundService(
                context,
                Intent(context, HeyMayaWakeWordService::class.java)
            )
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MayaTextPrimary)
                }
                Spacer(Modifier.width(6.dp))
                Text("Settings", style = MaterialTheme.typography.headlineSmall, color = MayaTextPrimary)
            }

            Spacer(Modifier.height(12.dp))

            // 1. Voice Settings
            MayaGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Voice Settings", style = MaterialTheme.typography.titleMedium, color = MayaElectricBlue)
                Text(ttsStatus, style = MaterialTheme.typography.labelSmall, color = MayaTextSecondary)
                Spacer(Modifier.height(8.dp))

                SettingToggleRow("Speak Replies Aloud", "Offline-first Android TTS", preferences.voiceEnabled, onUpdateVoiceEnabled)
                SettingToggleRow("Hands-Free Voice Loop", "Listen -> Respond -> Speak -> Listen again", preferences.handsFreeEnabled, onUpdateHandsFree)

                Spacer(Modifier.height(6.dp))
                Text("Speech Speed: ${"%.2fx".format(preferences.speechRate)}", style = MaterialTheme.typography.bodyMedium, color = MayaTextPrimary)
                Slider(
                    value = preferences.speechRate.toFloat(),
                    onValueChange = { onUpdateSpeechRate(it.toDouble()) },
                    valueRange = 0.6f..1.6f,
                    colors = SliderDefaults.colors(thumbColor = MayaElectricBlue, activeTrackColor = MayaElectricBlue)
                )
                OutlinedButton(onClick = onTestVoice, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
                    Text("Test ${activeCharacter.displayName}'s Voice")
                }
            }

            Spacer(Modifier.height(12.dp))

            // 2. Language & Speech
            MayaGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Language & Speech", style = MaterialTheme.typography.titleMedium, color = MayaCyberCyan)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AssistantLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = lang == activeLanguage,
                            onClick = { onUpdateLanguage(lang) },
                            label = { Text(lang.label) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // 3. Character & Wake Word Settings
            MayaGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Character & 3D Engine", style = MaterialTheme.typography.titleMedium, color = MayaVioletGlow)
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text("Active Assistant: ${activeCharacter.displayName}", color = MayaTextPrimary)
                        Text(activeCharacter.subtitle, style = MaterialTheme.typography.bodySmall, color = MayaTextSecondary)
                    }
                    OutlinedButton(onClick = onOpenCharacters) { Text("Switch") }
                }
                Spacer(Modifier.height(8.dp))
                SettingToggleRow(
                    title = "Low-Power 2D Fallback",
                    subtitle = "Reduces animations for battery & low-end devices",
                    checked = preferences.lowSpec2dFallback,
                    onCheckedChange = onUpdateLowSpecFallback
                )
                SettingToggleRow(
                    title = "Hey Maya Wake Word",
                    subtitle = if (wakeWordRunning) "Active foreground microphone service" else "Requires foreground notification & mic permission",
                    checked = preferences.wakeWordEnabled && wakeWordRunning,
                    onCheckedChange = { enable ->
                        if (enable) {
                            val perms = buildList {
                                add(Manifest.permission.RECORD_AUDIO)
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    add(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }.toTypedArray()
                            wakePermissionLauncher.launch(perms)
                        } else {
                            onUpdateWakeWord(false)
                            context.stopService(Intent(context, HeyMayaWakeWordService::class.java))
                        }
                    }
                )
            }

            Spacer(Modifier.height(12.dp))

            // 4. App Preferences
            MayaGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("App Preferences", style = MaterialTheme.typography.titleMedium, color = MayaElectricBlue)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = editableName,
                    onValueChange = { editableName = it },
                    label = { Text("Your Greeting Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { onUpdateDisplayName(editableName) },
                    colors = ButtonDefaults.buttonColors(containerColor = MayaElectricBlue, contentColor = MayaNavyDeep),
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                ) {
                    Text("Save Name")
                }
            }

            Spacer(Modifier.height(12.dp))

            // 5. Backup & Restore
            MayaGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Backup & Restore", style = MaterialTheme.typography.titleMedium, color = MayaCyberCyan)
                Spacer(Modifier.height(6.dp))
                SettingToggleRow("Cloud Sync Enabled", "Sync memories & history to Firestore", preferences.cloudBackupEnabled, onUpdateCloudBackup)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onSyncBackupNow, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) {
                        Text("Sync Now")
                    }
                    OutlinedButton(onClick = onExportBackup, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) {
                        Text("Export JSON")
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // 6. Privacy & Security + About Maya
            MayaGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Privacy & Security", style = MaterialTheme.typography.titleMedium, color = MayaTextPrimary)
                Spacer(Modifier.height(4.dp))
                Text("Signed in as: ${userEmail ?: userName}", style = MaterialTheme.typography.bodySmall, color = MayaTextSecondary)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onOpenMore, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) {
                        Text("About Maya")
                    }
                    Button(
                        onClick = {
                            context.stopService(Intent(context, HeyMayaWakeWordService::class.java))
                            signOutUser(credentialManager, scope)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MayaErrorRed, contentColor = Color.White),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("settings_sign_out_button")
                    ) {
                        Text("Sign Out")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (!backupExportJson.isNullOrBlank()) {
        AlertDialog(
            onDismissRequest = onDismissBackupExport,
            containerColor = MayaCardElevated,
            titleContentColor = MayaTextPrimary,
            textContentColor = MayaTextSecondary,
            title = { Text("Cloud Backup Snapshot") },
            text = {
                Text(backupExportJson.take(1500), style = MaterialTheme.typography.labelSmall)
            },
            confirmButton = {
                TextButton(onClick = onDismissBackupExport) { Text("Close") }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = MayaTextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MayaTextSecondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
