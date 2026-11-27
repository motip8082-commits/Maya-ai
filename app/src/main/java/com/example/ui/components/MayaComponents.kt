package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MayaCardElevated
import com.example.ui.theme.MayaCardGlass
import com.example.ui.theme.MayaCyberCyan
import com.example.ui.theme.MayaElectricBlue
import com.example.ui.theme.MayaErrorRed
import com.example.ui.theme.MayaNavyDeep
import com.example.ui.theme.MayaNavySurface
import com.example.ui.theme.MayaNeonBorder
import com.example.ui.theme.MayaTextPrimary
import com.example.ui.theme.MayaTextSecondary
import com.example.ui.theme.MayaVioletGlow

@Composable
fun MayaCosmicBackground(
    modifier: Modifier = Modifier,
    accentPrimary: Color = MayaElectricBlue,
    accentSecondary: Color = MayaVioletGlow,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .background(MayaNavyDeep)
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MayaNavyDeep,
                            Color(0xFF09102A),
                            MayaNavyDeep
                        )
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentPrimary.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.22f, size.height * 0.16f),
                        radius = size.width * 0.72f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentSecondary.copy(alpha = 0.24f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.48f),
                        radius = size.width * 0.82f
                    )
                )
            }
    ) {
        content()
    }
}

@Composable
fun MayaGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderColor: Color = MayaNeonBorder,
    backgroundColor: Color = MayaCardGlass,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .clip(shape)
        .background(
            brush = Brush.linearGradient(
                colors = listOf(
                    backgroundColor,
                    MayaCardElevated.copy(alpha = 0.78f)
                )
            )
        )
        .border(width = 1.dp, color = borderColor, shape = shape)
        .let { m ->
            if (onClick != null) m.clickable(onClick = onClick) else m
        }

    Column(
        modifier = baseModifier.padding(14.dp),
        content = content
    )
}

@Composable
fun MayaCrownLogo(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    primaryColor: Color = MayaElectricBlue,
    secondaryColor: Color = MayaVioletGlow
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Maya Crown Logo" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.12f, h * 0.76f)
            lineTo(w * 0.18f, h * 0.34f)
            lineTo(w * 0.36f, h * 0.54f)
            lineTo(w * 0.50f, h * 0.20f)
            lineTo(w * 0.64f, h * 0.54f)
            lineTo(w * 0.82f, h * 0.34f)
            lineTo(w * 0.88f, h * 0.76f)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.linearGradient(listOf(primaryColor, secondaryColor)),
            style = Stroke(width = w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawCircle(color = primaryColor, radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.16f))
        drawCircle(color = secondaryColor, radius = w * 0.045f, center = Offset(w * 0.17f, h * 0.29f))
        drawCircle(color = secondaryColor, radius = w * 0.045f, center = Offset(w * 0.83f, h * 0.29f))
    }
}

@Composable
fun StopMayaPillButton(
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onStop,
        colors = ButtonDefaults.buttonColors(
            containerColor = MayaErrorRed.copy(alpha = 0.92f),
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(50),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("stop_maya_button")
    ) {
        Icon(Icons.Filled.Stop, contentDescription = "Stop Maya", modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Stop Maya", style = MaterialTheme.typography.labelLarge)
    }
}

enum class MayaBottomTab(
    val route: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    SCOUT("tools", "Scout", Icons.Filled.Explore, Icons.Outlined.Explore),
    LOCATION("location", "Location", Icons.Filled.LocationOn, Icons.Outlined.LocationOn),
    CHAT("chat", "Chat", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline)
}

@Composable
fun MayaBottomNavigationBar(
    currentRoute: String,
    isListening: Boolean,
    isSpeaking: Boolean,
    onNavigate: (String) -> Unit,
    onCenterMicClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "micOrb")
    val pulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "micScale"
    )
    val orbColor by animateColorAsState(
        targetValue = when {
            isSpeaking -> MayaErrorRed
            isListening -> MayaCyberCyan
            else -> MayaElectricBlue
        },
        label = "orbColor"
    )

    Surface(
        color = MayaNavySurface.copy(alpha = 0.95f),
        border = BorderStroke(1.dp, MayaNeonBorder),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            BottomNavTabItem(
                tab = MayaBottomTab.HOME,
                selected = currentRoute == MayaBottomTab.HOME.route,
                onClick = { onNavigate(MayaBottomTab.HOME.route) }
            )
            BottomNavTabItem(
                tab = MayaBottomTab.SCOUT,
                selected = currentRoute == MayaBottomTab.SCOUT.route,
                onClick = { onNavigate(MayaBottomTab.SCOUT.route) }
            )

            // Prominent Center Microphone / Stop Orb
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset(y = (-6).dp)
                    .size(58.dp)
                    .shadow(16.dp, CircleShape, ambientColor = orbColor, spotColor = orbColor)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = if (isSpeaking) {
                                listOf(MayaErrorRed, MayaVioletGlow)
                            } else {
                                listOf(orbColor, MayaVioletGlow)
                            }
                        )
                    )
                    .border(
                        width = if (isListening) (2.dp * pulse) else 1.5.dp,
                        color = Color.White.copy(alpha = 0.7f),
                        shape = CircleShape
                    )
                    .clickable(onClick = onCenterMicClick)
                    .testTag("bottom_center_mic_button")
                    .semantics {
                        contentDescription = if (isSpeaking) "Stop Maya speaking" else "Activate Maya voice microphone"
                    }
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.Filled.Mic,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            BottomNavTabItem(
                tab = MayaBottomTab.LOCATION,
                selected = currentRoute == MayaBottomTab.LOCATION.route,
                onClick = { onNavigate(MayaBottomTab.LOCATION.route) }
            )
            BottomNavTabItem(
                tab = MayaBottomTab.CHAT,
                selected = currentRoute == MayaBottomTab.CHAT.route,
                onClick = { onNavigate(MayaBottomTab.CHAT.route) }
            )
        }
    }
}

@Composable
private fun BottomNavTabItem(
    tab: MayaBottomTab,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag("nav_tab_${tab.route}")
    ) {
        Icon(
            imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
            contentDescription = tab.label,
            tint = if (selected) MayaElectricBlue else MayaTextSecondary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MayaTextPrimary else MayaTextSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
