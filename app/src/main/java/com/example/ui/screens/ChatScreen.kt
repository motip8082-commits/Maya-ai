package com.example.ui.screens

import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.data.remote.PlannedActionResult
import com.example.domain.model.ChatMessageDoc
import com.example.domain.model.MayaCharacter
import com.example.domain.model.UiState
import com.example.ui.components.MayaGlassCard
import com.example.ui.components.StopMayaPillButton
import com.example.ui.theme.MayaAmberWarn
import com.example.ui.theme.MayaCardElevated
import com.example.ui.theme.MayaCardGlass
import com.example.ui.theme.MayaCyberCyan
import com.example.ui.theme.MayaElectricBlue
import com.example.ui.theme.MayaErrorRed
import com.example.ui.theme.MayaNeonBorder
import com.example.ui.theme.MayaTextPrimary
import com.example.ui.theme.MayaTextSecondary
import com.example.ui.theme.MayaVioletBorder
import com.example.ui.theme.MayaVioletGlow

@Composable
fun ChatScreen(
    character: MayaCharacter,
    messagesState: UiState<List<ChatMessageDoc>>,
    streamingReply: String?,
    isThinking: Boolean,
    isListening: Boolean,
    isSpeaking: Boolean,
    partialTranscript: String,
    aiError: String?,
    activeTaskPlan: PlannedActionResult?,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onRetry: () -> Unit,
    onStartVoiceMic: () -> Unit,
    onStopMaya: () -> Unit,
    onSpeakMessage: (String) -> Unit,
    onToggleFavourite: (ChatMessageDoc) -> Unit,
    onAnalyzePhoto: (android.graphics.Bitmap, String) -> Unit,
    onClearHistory: () -> Unit,
    onDismissTaskPlan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bitmap = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
            } catch (_: Exception) {
                null
            }
            if (bitmap != null) {
                onAnalyzePhoto(bitmap, inputText.ifBlank { "Explain what is in this image." })
                inputText = ""
            }
        }
    }

    val messageList = (messagesState as? UiState.Success)?.data.orEmpty()
    LaunchedEffect(messageList.size, streamingReply) {
        if (messageList.isNotEmpty()) {
            listState.animateScrollToItem(messageList.lastIndex)
        }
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
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MayaTextPrimary)
                    }
                    Image(
                        painter = painterResource(id = character.portraitRes),
                        contentDescription = character.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, character.primaryGlow, CircleShape)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "${character.displayName} Chat",
                            style = MaterialTheme.typography.titleMedium,
                            color = MayaTextPrimary
                        )
                        Text(
                            text = character.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = character.primaryGlow
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isSpeaking || isThinking) {
                        StopMayaPillButton(onStop = onStopMaya)
                    } else {
                        IconButton(onClick = onClearHistory, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear chat history", tint = MayaTextSecondary)
                        }
                    }
                }
            }

            if (activeTaskPlan != null) {
                Spacer(Modifier.height(8.dp))
                MayaGlassCard(borderColor = MayaCyberCyan.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Task Plan: ${activeTaskPlan.taskTitle}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MayaElectricBlue,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onDismissTaskPlan) { Text("Hide") }
                    }
                    activeTaskPlan.steps.forEachIndexed { idx, step ->
                        Text(
                            text = "${idx + 1}. $step",
                            style = MaterialTheme.typography.bodySmall,
                            color = MayaTextSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Messages List
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (messagesState) {
                    is UiState.Loading -> {
                        CircularProgressIndicator(
                            color = MayaElectricBlue,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    is UiState.Error -> {
                        MayaGlassCard(modifier = Modifier.align(Alignment.Center).fillMaxWidth()) {
                            Text("Could not load chat history: ${messagesState.message}", color = MayaErrorRed)
                        }
                    }
                    is UiState.Success -> {
                        if (messageList.isEmpty() && streamingReply == null && !isThinking) {
                            MayaGlassCard(modifier = Modifier.align(Alignment.Center).fillMaxWidth()) {
                                Text(
                                    text = "Start a conversation with ${character.displayName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MayaTextPrimary
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Ask in English, हिन्दी, or Hinglish — or attach a photo for AI Vision analysis!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MayaTextSecondary
                                )
                            }
                        } else {
                            LazyColumn(
                                state = listState,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(messageList, key = { it.id.ifBlank { it.text.hashCode().toString() } }) { msg ->
                                    ChatBubbleItem(
                                        message = msg,
                                        character = character,
                                        onSpeak = { onSpeakMessage(msg.text) },
                                        onToggleFav = { onToggleFavourite(msg) }
                                    )
                                }

                                if (streamingReply != null) {
                                    item(key = "streaming_bubble") {
                                        MayaGlassCard(
                                            borderColor = character.primaryGlow.copy(alpha = 0.6f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = if (streamingReply.isBlank()) "${character.displayName} is typing..." else streamingReply,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MayaTextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!aiError.isNullOrBlank()) {
                Spacer(Modifier.height(6.dp))
                MayaGlassCard(borderColor = MayaErrorRed.copy(alpha = 0.65f), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = aiError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MayaErrorRed,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onRetry) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Retry")
                        }
                    }
                }
            }

            if (isListening) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (partialTranscript.isBlank()) "Listening..." else "\"$partialTranscript\"",
                    style = MaterialTheme.typography.labelMedium,
                    color = MayaCyberCyan
                )
            }

            Spacer(Modifier.height(8.dp))

            // Input Row
            MayaGlassCard(
                cornerRadius = 26.dp,
                borderColor = MayaNeonBorder,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("chat_photo_button")
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "Attach photo for AI Vision", tint = MayaVioletGlow)
                    }

                    IconButton(
                        onClick = { if (isListening) onStopMaya() else onStartVoiceMic() },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("chat_mic_button")
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                            contentDescription = "Voice input",
                            tint = if (isListening) MayaErrorRed else MayaElectricBlue
                        )
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text("Message ${character.displayName}...", style = MaterialTheme.typography.bodyMedium, color = MayaTextSecondary)
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = MayaTextPrimary,
                            unfocusedTextColor = MayaTextPrimary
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
                        modifier = Modifier.weight(1f).testTag("chat_text_input")
                    )

                    IconButton(
                        onClick = {
                            if (isSpeaking) {
                                onStopMaya()
                            } else if (inputText.isNotBlank()) {
                                onSendMessage(inputText)
                                inputText = ""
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
                            .testTag("chat_send_button")
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: ChatMessageDoc,
    character: MayaCharacter,
    onSpeak: () -> Unit,
    onToggleFav: () -> Unit
) {
    val isUser = message.sender == "user"
    Row(
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        MayaGlassCard(
            cornerRadius = 18.dp,
            borderColor = if (isUser) MayaVioletBorder else character.primaryGlow.copy(alpha = 0.5f),
            backgroundColor = if (isUser) MayaCardElevated else MayaCardGlass,
            modifier = Modifier.widthIn(max = 330.dp)
        ) {
            Text(
                text = if (isUser) "You" else MayaCharacter.fromId(message.characterId).displayName,
                style = MaterialTheme.typography.labelSmall,
                color = if (isUser) MayaVioletGlow else character.primaryGlow
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyLarge,
                color = MayaTextPrimary
            )
            if (!message.taskStepSummary.isNullOrBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Steps: ${message.taskStepSummary}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MayaCyberCyan
                )
            }
            if (!isUser) {
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = onSpeak, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Read aloud", tint = MayaElectricBlue, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onToggleFav, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = if (message.favourite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = "Favourite reply",
                            tint = if (message.favourite) MayaAmberWarn else MayaTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
