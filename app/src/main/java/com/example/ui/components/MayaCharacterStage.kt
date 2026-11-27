package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.domain.model.CharacterExpression
import com.example.domain.model.MayaCharacter
import com.example.ui.theme.MayaCardElevated
import com.example.ui.theme.MayaEmeraldSuccess
import com.example.ui.theme.MayaTextPrimary
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive 2.5D animated character stage with:
 * - Natural idle float & gentle head sway
 * - Touch-drag 3D perspective tilt
 * - Periodic blink simulation shimmer
 * - Real-time neon acoustic wave & lip-sync modulation tied to TTS amplitude
 * - Low-spec fallback mode when requested in Settings
 */
@Composable
fun MayaCharacterStage(
    character: MayaCharacter,
    expression: CharacterExpression,
    lipSyncIntensity: Float,
    micRmsLevel: Float,
    lowSpecFallback: Boolean,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "characterIdle")

    val idleBreath by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )

    val idleRotation by infinite.animateFloat(
        initialValue = -1.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "headSway"
    )

    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    var blinkFlash by remember { mutableStateOf(false) }
    LaunchedEffect(lowSpecFallback) {
        if (lowSpecFallback) return@LaunchedEffect
        while (true) {
            delay(3600L)
            blinkFlash = true
            delay(130L)
            blinkFlash = false
        }
    }

    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    val smoothTiltY by animateFloatAsState(
        targetValue = dragX.coerceIn(-12f, 12f) + if (lowSpecFallback) 0f else idleRotation,
        animationSpec = spring(),
        label = "tiltY"
    )
    val smoothTiltX by animateFloatAsState(
        targetValue = dragY.coerceIn(-8f, 8f),
        animationSpec = spring(),
        label = "tiltX"
    )
    val smoothSpeakPulse by animateFloatAsState(
        targetValue = when (expression) {
            CharacterExpression.SPEAKING -> 1f + lipSyncIntensity * 0.045f
            CharacterExpression.LISTENING -> 1f + micRmsLevel * 0.04f
            else -> 1f
        },
        label = "speakScale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .pointerInput(lowSpecFallback) {
                if (!lowSpecFallback) {
                    detectDragGestures(
                        onDragEnd = {
                            dragX = 0f
                            dragY = 0f
                        },
                        onDragCancel = {
                            dragX = 0f
                            dragY = 0f
                        }
                    ) { _, dragAmount ->
                        dragX = (dragX + dragAmount.x * 0.08f).coerceIn(-12f, 12f)
                        dragY = (dragY - dragAmount.y * 0.08f).coerceIn(-8f, 8f)
                    }
                }
            }
            .semantics {
                contentDescription = "${character.displayName} ${expression.name.lowercase()} character stage"
            }
    ) {
        // Neon backdrop aura & animated acoustic waves
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.50f)
            val baseRadius = minOf(size.width, size.height) * 0.42f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        character.primaryGlow.copy(alpha = if (expression == CharacterExpression.SPEAKING) 0.42f else 0.28f),
                        character.secondaryGlow.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = baseRadius * 1.38f
                )
            )

            if (!lowSpecFallback) {
                val intensity = when (expression) {
                    CharacterExpression.SPEAKING -> 0.45f + lipSyncIntensity * 0.55f
                    CharacterExpression.LISTENING -> 0.4f + micRmsLevel * 0.6f
                    CharacterExpression.THINKING -> 0.35f
                    else -> 0.16f
                }

                // Dual orbiting neon rings
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(
                            character.primaryGlow.copy(alpha = 0.7f),
                            character.secondaryGlow.copy(alpha = 0.15f),
                            character.primaryGlow.copy(alpha = 0.7f)
                        )
                    ),
                    radius = baseRadius * (1.02f + intensity * 0.08f),
                    center = center,
                    style = Stroke(width = 2.5.dp.toPx())
                )

                // Neon waves across lower halo
                for (waveIdx in 0..1) {
                    val path = Path()
                    val amp = (6.dp.toPx() + intensity * 16.dp.toPx()) * (if (waveIdx == 0) 1f else 0.65f)
                    val yBase = size.height * 0.78f + waveIdx * 8.dp.toPx()
                    val steps = 40
                    for (i in 0..steps) {
                        val frac = i / steps.toFloat()
                        val x = size.width * 0.08f + frac * size.width * 0.84f
                        val env = sin(frac * Math.PI).toFloat()
                        val y = yBase + sin(frac * 10f + wavePhase + waveIdx * 1.4f) * amp * env
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(
                        path = path,
                        color = (if (waveIdx == 0) character.primaryGlow else character.secondaryGlow)
                            .copy(alpha = 0.42f + intensity * 0.4f),
                        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Orbiting energy particles
                for (p in 0..4) {
                    val angle = wavePhase + p * 1.25f
                    val px = center.x + cos(angle) * baseRadius * 1.08f
                    val py = center.y + sin(angle) * baseRadius * 0.72f
                    drawCircle(
                        color = character.primaryGlow.copy(alpha = 0.65f),
                        radius = 3.dp.toPx(),
                        center = Offset(px, py)
                    )
                }
            }
        }

        // Character 2.5D rigged portrait frame
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(216.dp)
                .graphicsLayer {
                    if (!lowSpecFallback) {
                        translationY = idleBreath
                        rotationY = smoothTiltY
                        rotationX = smoothTiltX
                        scaleX = smoothSpeakPulse
                        scaleY = smoothSpeakPulse
                        cameraDistance = 12f * density
                    }
                }
                .clip(RoundedCornerShape(34.dp))
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            character.primaryGlow.copy(alpha = 0.85f),
                            character.secondaryGlow.copy(alpha = 0.85f)
                        )
                    ),
                    shape = RoundedCornerShape(34.dp)
                )
        ) {
            Image(
                painter = painterResource(id = character.portraitRes),
                contentDescription = "${character.displayName} virtual assistant portrait",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Subtle natural blink / speaking voice luminescence overlay
            if (!lowSpecFallback) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (blinkFlash) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    character.secondaryGlow.copy(alpha = 0.14f),
                                    Color.Transparent
                                ),
                                startY = size.height * 0.25f,
                                endY = size.height * 0.48f
                            )
                        )
                    }
                    if (expression == CharacterExpression.SPEAKING && lipSyncIntensity > 0.08f) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(
                                    character.primaryGlow.copy(alpha = lipSyncIntensity * 0.34f),
                                    Color.Transparent
                                )
                            ),
                            radius = size.width * 0.25f,
                            center = Offset(size.width * 0.5f, size.height * 0.56f)
                        )
                    }
                }
            }
        }

        // Live Expression & Engine Mode Status Chip
        Surface(
            color = MayaCardElevated.copy(alpha = 0.90f),
            shape = RoundedCornerShape(50),
            border = androidx.compose.foundation.BorderStroke(1.dp, character.primaryGlow.copy(alpha = 0.6f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Canvas(modifier = Modifier.size(8.dp)) {
                    drawCircle(
                        color = when (expression) {
                            CharacterExpression.SPEAKING -> character.primaryGlow
                            CharacterExpression.LISTENING -> MayaEmeraldSuccess
                            CharacterExpression.THINKING -> character.secondaryGlow
                            else -> MayaEmeraldSuccess
                        }
                    )
                }
                Spacer(Modifier.width(6.dp))
                val label = when (expression) {
                    CharacterExpression.IDLE -> "${character.displayName} • ${if (lowSpecFallback) "2D Lite" else "2.5D Ready"}"
                    CharacterExpression.LISTENING -> "Listening..."
                    CharacterExpression.THINKING -> "Thinking..."
                    CharacterExpression.SPEAKING -> "Speaking..."
                    CharacterExpression.HAPPY -> "${character.displayName} • Happy"
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MayaTextPrimary
                )
            }
        }
    }
}
