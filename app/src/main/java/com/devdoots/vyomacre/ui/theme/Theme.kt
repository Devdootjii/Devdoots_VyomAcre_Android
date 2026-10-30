package com.devdoots.vyomacre.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.devdoots.vyomacre.R

val Bg = Color(0xFF050A08)
val Panel = Color(0xFF0A1410)
val Panel2 = Color(0xFF071009)
val Panel3 = Color(0xFF0F1A14)
val Line = Color(0xFF1C2A22)
val Line2 = Color(0xFF24352B)
val Green = Color(0xFF00E585)
val GreenDark = Color(0xFF04160C)
val TextMain = Color(0xFFF4F8F5)
val Text2 = Color(0xFFD7E2DA)
val Muted = Color(0xFF93A096)
val Amber = Color(0xFFF59E0B)
val Danger = Color(0xFFF87171)
val Info = Color(0xFF60A5FA)

val SpaceGrotesk = FontFamily(
    Font(R.font.spacegrotesk_regular, FontWeight.Normal),
    Font(R.font.spacegrotesk_medium, FontWeight.Medium),
    Font(R.font.spacegrotesk_semibold, FontWeight.SemiBold),
    Font(R.font.spacegrotesk_bold, FontWeight.Bold)
)

val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

private val scheme = darkColorScheme(
    primary = Green,
    onPrimary = GreenDark,
    primaryContainer = Color(0xFF0C3A2C),
    onPrimaryContainer = Green,
    secondary = Green,
    onSecondary = GreenDark,
    background = Bg,
    onBackground = TextMain,
    surface = Panel,
    onSurface = TextMain,
    surfaceVariant = Panel3,
    onSurfaceVariant = Muted,
    outline = Line2,
    error = Danger
)

private val appTypography = Typography().let { base ->
    base.copy(
        displaySmall = base.displaySmall.copy(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
        headlineMedium = base.headlineMedium.copy(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
        headlineSmall = base.headlineSmall.copy(fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.3).sp),
        titleLarge = base.titleLarge.copy(fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold),
        titleMedium = base.titleMedium.copy(fontFamily = Inter, fontWeight = FontWeight.SemiBold),
        titleSmall = base.titleSmall.copy(fontFamily = Inter, fontWeight = FontWeight.Medium),
        bodyLarge = base.bodyLarge.copy(fontFamily = Inter),
        bodyMedium = base.bodyMedium.copy(fontFamily = Inter),
        bodySmall = base.bodySmall.copy(fontFamily = Inter),
        labelLarge = base.labelLarge.copy(fontFamily = Inter, fontWeight = FontWeight.SemiBold),
        labelMedium = base.labelMedium.copy(fontFamily = Inter),
        labelSmall = base.labelSmall.copy(fontFamily = Inter, fontSize = 11.sp)
    )
}

@Composable
fun VyomAcreTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = appTypography, content = content)
}
