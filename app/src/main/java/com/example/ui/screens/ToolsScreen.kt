package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.AssistantTaskDoc
import com.example.domain.model.UiState
import com.example.ui.components.MayaGlassCard
import com.example.ui.theme.MayaCyberCyan
import com.example.ui.theme.MayaElectricBlue
import com.example.ui.theme.MayaEmeraldSuccess
import com.example.ui.theme.MayaNavyDeep
import com.example.ui.theme.MayaNeonBorder
import com.example.ui.theme.MayaTextPrimary
import com.example.ui.theme.MayaTextSecondary
import com.example.ui.theme.MayaVioletGlow

@Composable
fun ToolsScreen(
    tasksState: UiState<List<AssistantTaskDoc>>,
    onBack: () -> Unit,
    onRunTaskPlanner: (String) -> Unit,
    onDeviceShortcut: (String, String) -> Unit,
    onOpenMemory: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCameraVision: () -> Unit,
    onOpenLocation: () -> Unit,
    onOpenMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    var taskInput by remember { mutableStateOf("") }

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
                Column {
                    Text("Scout & Smart Tools", style = MaterialTheme.typography.headlineSmall, color = MayaTextPrimary)
                    Text("Device controls, task planner & modular tools", style = MaterialTheme.typography.bodySmall, color = MayaTextSecondary)
                }
            }

            Spacer(Modifier.height(14.dp))

            // Primary Tools Grid (Memory, Settings, Music, Camera, Location, More)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                ToolTile(Icons.Filled.Bookmark, "Memory & Notes", MayaElectricBlue, onOpenMemory, Modifier.weight(1f).testTag("tool_memory"))
                ToolTile(Icons.Filled.Settings, "Settings", MayaVioletGlow, onOpenSettings, Modifier.weight(1f).testTag("tool_settings"))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                ToolTile(Icons.Filled.MusicNote, "Music", MayaCyberCyan, { onDeviceShortcut("music", "") }, Modifier.weight(1f).testTag("tool_music"))
                ToolTile(Icons.Filled.CameraAlt, "Camera Vision", MayaEmeraldSuccess, onOpenCameraVision, Modifier.weight(1f).testTag("tool_camera"))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                ToolTile(Icons.Filled.LocationOn, "Location", MayaElectricBlue, onOpenLocation, Modifier.weight(1f).testTag("tool_location"))
                ToolTile(Icons.Filled.MoreHoriz, "More Tools", MayaVioletGlow, onOpenMore, Modifier.weight(1f).testTag("tool_more"))
            }

            Spacer(Modifier.height(16.dp))

            // Phone Controls Card
            MayaGlassCard(borderColor = MayaNeonBorder, modifier = Modifier.fillMaxWidth()) {
                Text("Phone Controls", style = MaterialTheme.typography.titleMedium, color = MayaTextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Uses safe Android Intents & asks confirmation for Call/SMS.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MayaTextSecondary
                )
                Spacer(Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { onDeviceShortcut("settings", "main") },
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Settings")
                    }
                    OutlinedButton(
                        onClick = { onDeviceShortcut("settings", "wifi") },
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.Wifi, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Wi-Fi")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { onDeviceShortcut("call", "") },
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Call")
                    }
                    OutlinedButton(
                        onClick = { onDeviceShortcut("sms", "") },
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Message")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { onDeviceShortcut("youtube", "") },
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.PlayCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("YouTube")
                    }
                    OutlinedButton(
                        onClick = { onDeviceShortcut("search", "today news") },
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Google")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Smart Tools: AI Task Planner
            MayaGlassCard(borderColor = MayaVioletGlow.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Psychology, contentDescription = null, tint = MayaVioletGlow)
                    Spacer(Modifier.width(8.dp))
                    Text("Smart Task Planner", style = MaterialTheme.typography.titleMedium, color = MayaTextPrimary)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Describe a task or command (e.g., 'Open YouTube for lo-fi music' or 'Plan my 2-hour math revision').",
                    style = MaterialTheme.typography.bodySmall,
                    color = MayaTextSecondary
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = taskInput,
                    onValueChange = { taskInput = it },
                    placeholder = { Text("Enter task or command...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("task_planner_input")
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (taskInput.isNotBlank()) {
                            onRunTaskPlanner(taskInput)
                            taskInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MayaElectricBlue, contentColor = MayaNavyDeep),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Plan & Execute", fontWeight = FontWeight.Bold)
                }
            }

            val tasks = (tasksState as? UiState.Success)?.data.orEmpty()
            if (tasks.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Text("Recent Task Executions", style = MaterialTheme.typography.titleSmall, color = MayaTextSecondary)
                Spacer(Modifier.height(8.dp))
                tasks.take(5).forEach { task ->
                    MayaGlassCard(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(task.title, style = MaterialTheme.typography.titleSmall, color = MayaTextPrimary, modifier = Modifier.weight(1f))
                            Text(task.status.uppercase(), style = MaterialTheme.typography.labelSmall, color = MayaCyberCyan)
                        }
                        if (task.steps.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            task.steps.forEachIndexed { i, step ->
                                Text("${i + 1}. $step", style = MaterialTheme.typography.bodySmall, color = MayaTextSecondary)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ToolTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MayaGlassCard(
        borderColor = accent.copy(alpha = 0.45f),
        onClick = onClick,
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(26.dp))
        Spacer(Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.titleSmall, color = MayaTextPrimary)
    }
}
