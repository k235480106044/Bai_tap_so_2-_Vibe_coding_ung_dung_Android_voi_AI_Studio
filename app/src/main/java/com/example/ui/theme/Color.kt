package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Brand Palette — Academic Slate Navy & Warm Amber
val AcademicNavy = Color(0xFF1B3B5F)
val AcademicNavyLight = Color(0xFF2B5685)
val AcademicSkyTint = Color(0xFFD6E6F9)
val OnAcademicSkyTint = Color(0xFF0E2642)

val AmberAccent = Color(0xFFD97706)
val AmberContainerLight = Color(0xFFFEF3C7)
val OnAmberContainerLight = Color(0xFF78350F)

// Light Surfaces
val LightBackground = Color(0xFFF6F8FB)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEDF2F7)
val LightSurfaceContainerLow = Color(0xFFF1F5F9)
val LightSurfaceContainerHigh = Color(0xFFE5ECF4)
val LightOutline = Color(0xFFCBD5E1)
val LightOutlineVariant = Color(0xFFE2E8F0)
val LightTextPrimary = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF475569)

// Dark Surfaces
val DarkPrimary = Color(0xFF9AC5F4)
val DarkOnPrimary = Color(0xFF0B2540)
val DarkPrimaryContainer = Color(0xFF1C3F66)
val DarkOnPrimaryContainer = Color(0xFFD5E7FA)

val DarkSecondary = Color(0xFFFCD34D)
val DarkOnSecondary = Color(0xFF3E2600)
val DarkSecondaryContainer = Color(0xFF4A3107)
val DarkOnSecondaryContainer = Color(0xFFFEEAB3)

val DarkBackground = Color(0xFF0E151E)
val DarkSurface = Color(0xFF16202C)
val DarkSurfaceVariant = Color(0xFF1F2D3D)
val DarkSurfaceContainerLow = Color(0xFF131C27)
val DarkSurfaceContainerHigh = Color(0xFF233244)
val DarkOutline = Color(0xFF3A4D63)
val DarkOutlineVariant = Color(0xFF263547)
val DarkTextPrimary = Color(0xFFEFF4FA)
val DarkTextSecondary = Color(0xFF9FB0C4)

// Urgency Semantic Palette
@Immutable
data class StatusColors(
    val urgentAccent: Color,
    val urgentContainer: Color,
    val onUrgentContainer: Color,
    val soonAccent: Color,
    val soonContainer: Color,
    val onSoonContainer: Color,
    val safeAccent: Color,
    val safeContainer: Color,
    val onSafeContainer: Color,
    val doneAccent: Color,
    val doneContainer: Color,
    val onDoneContainer: Color,
)

val LightStatusColors = StatusColors(
    urgentAccent = Color(0xFFDC2626),
    urgentContainer = Color(0xFFFEE2E2),
    onUrgentContainer = Color(0xFF991B1B),
    soonAccent = Color(0xFFD97706),
    soonContainer = Color(0xFFFEF3C7),
    onSoonContainer = Color(0xFF92400E),
    safeAccent = Color(0xFF0F766E),
    safeContainer = Color(0xFFCCFBF1),
    onSafeContainer = Color(0xFF115E59),
    doneAccent = Color(0xFF15803D),
    doneContainer = Color(0xFFDCFCE7),
    onDoneContainer = Color(0xFF166534),
)

val DarkStatusColors = StatusColors(
    urgentAccent = Color(0xFFF87171),
    urgentContainer = Color(0xFF3F181A),
    onUrgentContainer = Color(0xFFFECACA),
    soonAccent = Color(0xFFFBBF24),
    soonContainer = Color(0xFF3C2B0E),
    onSoonContainer = Color(0xFFFDE68A),
    safeAccent = Color(0xFF2DD4BF),
    safeContainer = Color(0xFF123331),
    onSafeContainer = Color(0xFF99F6E4),
    doneAccent = Color(0xFF4ADE80),
    doneContainer = Color(0xFF133321),
    onDoneContainer = Color(0xFFBBF7D0),
)
