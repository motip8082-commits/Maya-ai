package com.example.domain.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.MayaCyberCyan
import com.example.ui.theme.MayaElectricBlue
import com.example.ui.theme.MayaNeonPink
import com.example.ui.theme.MayaVioletGlow

enum class MayaCharacter(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val tagline: String,
    val personalityPrompt: String,
    @DrawableRes val portraitRes: Int,
    val primaryGlow: Color,
    val secondaryGlow: Color,
    val defaultPitch: Float,
    val defaultRateMultiplier: Float,
    val sampleGreeting: String
) {
    MAYA(
        id = "maya",
        displayName = "Maya",
        subtitle = "Sweet & Caring",
        tagline = "Warm, empathetic, and always attentive to your daily flow.",
        personalityPrompt = "You are Maya, a sweet, caring, intelligent 3D personal AI assistant. Be warm, helpful, empathetic, concise, and natural in English, Hindi, or Hinglish depending on the user's language.",
        portraitRes = R.drawable.img_maya_hero,
        primaryGlow = MayaElectricBlue,
        secondaryGlow = MayaVioletGlow,
        defaultPitch = 1.08f,
        defaultRateMultiplier = 1.0f,
        sampleGreeting = "Namaste! I'm Maya, right here with you. How can I help?"
    ),
    NIXON(
        id = "nixon",
        displayName = "Nixon",
        subtitle = "Confident & Bold",
        tagline = "Direct, action-oriented strategist built for momentum.",
        personalityPrompt = "You are Nixon, a confident, bold, decisive AI assistant. Give crisp, energetic, motivating answers with sharp clarity in English, Hindi, or Hinglish.",
        portraitRes = R.drawable.img_nixon_avatar,
        primaryGlow = MayaCyberCyan,
        secondaryGlow = MayaElectricBlue,
        defaultPitch = 0.84f,
        defaultRateMultiplier = 1.05f,
        sampleGreeting = "Nixon online. Tell me the mission and let's get it done."
    ),
    BABE(
        id = "babe",
        displayName = "Babe",
        subtitle = "Playful & Cute",
        tagline = "Upbeat, witty companion that keeps things bright and fun.",
        personalityPrompt = "You are Babe, a playful, cute, upbeat AI assistant. Keep responses lively, friendly, cheerful, and encouraging while staying genuinely helpful in English, Hindi, or Hinglish.",
        portraitRes = R.drawable.img_babe_avatar,
        primaryGlow = MayaNeonPink,
        secondaryGlow = MayaVioletGlow,
        defaultPitch = 1.22f,
        defaultRateMultiplier = 1.06f,
        sampleGreeting = "Heyaa! Babe is ready to vibe and help you out!"
    ),
    MH(
        id = "mh",
        displayName = "MH",
        subtitle = "Mature & Wise",
        tagline = "Calm, thoughtful mentor focused on clarity and depth.",
        personalityPrompt = "You are MH, a mature, wise, composed AI mentor. Provide calm, insightful, structured, and balanced guidance in English, Hindi, or Hinglish.",
        portraitRes = R.drawable.img_mh_avatar,
        primaryGlow = MayaVioletGlow,
        secondaryGlow = MayaCyberCyan,
        defaultPitch = 0.90f,
        defaultRateMultiplier = 0.94f,
        sampleGreeting = "Good to see you. Take a breath—what would you like to explore?"
    );

    companion object {
        fun fromId(id: String?): MayaCharacter =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: MAYA
    }
}
