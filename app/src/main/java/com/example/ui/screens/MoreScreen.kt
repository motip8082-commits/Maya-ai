package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.components.MayaCrownLogo
import com.example.ui.components.MayaGlassCard
import com.example.ui.theme.MayaAmberWarn
import com.example.ui.theme.MayaCardElevated
import com.example.ui.theme.MayaCyberCyan
import com.example.ui.theme.MayaElectricBlue
import com.example.ui.theme.MayaNavyDeep
import com.example.ui.theme.MayaTextPrimary
import com.example.ui.theme.MayaTextSecondary
import com.example.ui.theme.MayaVioletGlow

@Composable
fun MoreScreen(
    onBack: () -> Unit,
    onShareApp: () -> Unit,
    onSaveFeedbackMemory: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedFaq by remember { mutableIntStateOf(-1) }
    var showRateDialog by remember { mutableStateOf(false) }

    val faqs = listOf(
        "How does Maya support Hindi, English, and Hinglish?" to
            "Maya uses Gemini 3.8 Flash via Firebase AI Logic alongside Android's bilingual SpeechRecognizer and offline-first TextToSpeech (en-IN / hi-IN).",
        "How do I stop Maya immediately while she is speaking?" to
            "Tap the red Stop Maya pill, tap the center orb while speaking, or say 'Stop Maya' / 'Ruko Maya' to interrupt TTS and ongoing generation right away.",
        "How does Hey Maya wake word work?" to
            "Android requires an active foreground microphone notification for continuous voice listening. Toggle it in Settings whenever you want hands-free wake detection.",
        "Is Maya AI free without subscriptions?" to
            "Yes. Maya AI contains zero paywalls or subscription locks. Standard device features and offline Android TTS run locally, while cloud AI calls respect your Firebase project quotas."
    )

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
                Text("More & Capabilities", style = MaterialTheme.typography.headlineSmall, color = MayaTextPrimary)
            }

            Spacer(Modifier.height(12.dp))

            // AI Capabilities
            MayaGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MayaElectricBlue)
                    Spacer(Modifier.width(8.dp))
                    Text("AI Capabilities", style = MaterialTheme.typography.titleMedium, color = MayaTextPrimary)
                }
                Spacer(Modifier.height(8.dp))
                val caps = listOf(
                    "Streaming multilingual chat (English, हिन्दी, Hinglish)",
                    "4 distinct AI characters (Maya, Nixon, Babe, MH)",
                    "Offline-first Android TTS with character pitch & lip-sync",
                    "Hands-Free voice loop + instant Stop Maya interruption",
                    "Structured Task Planner & safe Android Device Controls",
                    "Multimodal AI Vision via CameraX & Android Photo Picker",
                    "Real GPS Location & Open-Meteo live weather",
                    "Owner-isolated Firestore Cloud Sync & Room local cache"
                )
                caps.forEach { c ->
                    Text("• $c", style = MaterialTheme.typography.bodySmall, color = MayaTextSecondary)
                    Spacer(Modifier.height(4.dp))
                }
            }

            Spacer(Modifier.height(12.dp))

            // Help & FAQ
            MayaGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Help & FAQ", style = MaterialTheme.typography.titleMedium, color = MayaCyberCyan)
                Spacer(Modifier.height(8.dp))
                faqs.forEachIndexed { idx, (q, a) ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedFaq = if (expandedFaq == idx) -1 else idx }
                            .padding(vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(q, style = MaterialTheme.typography.titleSmall, color = MayaTextPrimary, modifier = Modifier.weight(1f))
                            Icon(
                                imageVector = if (expandedFaq == idx) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = MayaElectricBlue
                            )
                        }
                        AnimatedVisibility(visible = expandedFaq == idx) {
                            Text(
                                text = a,
                                style = MaterialTheme.typography.bodySmall,
                                color = MayaTextSecondary,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // About Maya + Share + Rate
            MayaGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MayaCrownLogo(size = 28.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("About Maya AI", style = MaterialTheme.typography.titleMedium, color = MayaTextPrimary)
                        Text("Version 1.0 • Modular Future-Ready Architecture", style = MaterialTheme.typography.labelSmall, color = MayaVioletGlow)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Built with modular service abstractions for 3D character rendering, personal productivity, AI Vision, smart home integration, offline speech, and encrypted cloud sync.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MayaTextSecondary
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onShareApp, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) {
                        Icon(Icons.Filled.Share, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Share App")
                    }
                    Button(
                        onClick = { showRateDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MayaElectricBlue, contentColor = MayaNavyDeep),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.StarRate, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Rate App")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showRateDialog) {
        var feedback by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showRateDialog = false },
            containerColor = MayaCardElevated,
            titleContentColor = MayaTextPrimary,
            textContentColor = MayaTextSecondary,
            title = { Text("Rate & Feedback for Maya") },
            text = {
                Column {
                    Text("Share what you love or what Maya should improve next!", color = MayaAmberWarn)
                    Spacer(Modifier.height(8.dp))
                    androidx.compose.material3.OutlinedTextField(
                        value = feedback,
                        onValueChange = { feedback = it },
                        label = { Text("Your feedback") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (feedback.isNotBlank()) {
                            onSaveFeedbackMemory("App Feedback", feedback.trim())
                        }
                        showRateDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MayaElectricBlue, contentColor = MayaNavyDeep)
                ) {
                    Text("Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRateDialog = false }) { Text("Close") }
            }
        )
    }
}
