package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.MayaCharacter
import com.example.ui.components.MayaGlassCard
import com.example.ui.theme.MayaEmeraldSuccess
import com.example.ui.theme.MayaNavyDeep
import com.example.ui.theme.MayaTextPrimary
import com.example.ui.theme.MayaTextSecondary

@Composable
fun CharacterSelectionScreen(
    activeCharacter: MayaCharacter,
    onSelectCharacter: (MayaCharacter) -> Unit,
    onPreviewVoice: (MayaCharacter) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MayaTextPrimary)
                }
                Spacer(Modifier.width(6.dp))
                Column {
                    Text("Character Selection", style = MaterialTheme.typography.headlineSmall, color = MayaTextPrimary)
                    Text("Each AI companion has a unique voice & personality", style = MaterialTheme.typography.bodySmall, color = MayaTextSecondary)
                }
            }

            Spacer(Modifier.height(14.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(MayaCharacter.entries, key = { it.id }) { character ->
                    val isSelected = character == activeCharacter
                    MayaGlassCard(
                        borderColor = if (isSelected) character.primaryGlow else character.secondaryGlow.copy(alpha = 0.35f),
                        onClick = { onSelectCharacter(character) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("character_card_${character.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Image(
                                painter = painterResource(id = character.portraitRes),
                                contentDescription = character.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .border(2.dp, character.primaryGlow, RoundedCornerShape(20.dp))
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = character.displayName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MayaTextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "Active",
                                            tint = MayaEmeraldSuccess,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = character.subtitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = character.primaryGlow
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = character.tagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MayaTextSecondary
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { onPreviewVoice(character) },
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Preview Voice")
                            }

                            Button(
                                onClick = { onSelectCharacter(character) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) MayaEmeraldSuccess else character.primaryGlow,
                                    contentColor = if (isSelected) Color.White else MayaNavyDeep
                                ),
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                            ) {
                                Text(if (isSelected) "Active" else "Activate")
                            }
                        }
                    }
                }
            }
        }
    }
}
