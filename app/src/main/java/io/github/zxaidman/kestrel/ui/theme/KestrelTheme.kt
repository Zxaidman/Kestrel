package io.github.zxaidman.kestrel.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.zxaidman.kestrel.core.settings.AppTheme

/**
 * Unified Slate & Cyan token system across Light, Dark Grey, and AMOLED True Black.
 *
 * Every signal pair (proven, partial, held, error) provides both a solid fill + high-contrast ink
 * (`>= 4.5:1`) for tiles/badges and a ground-tuned text color for labels on the page surface,
 * resolving `BUG-55` across all three themes.
 */
@Immutable
public data class KestrelSignalColors(
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val proven: Color,
    val onProven: Color,
    val provenSoft: Color,
    val provenText: Color,
    val partial: Color,
    val onPartial: Color,
    val partialSoft: Color,
    val partialText: Color,
    val held: Color,
    val onHeld: Color,
    val error: Color,
    val onError: Color,
    val errorText: Color,
    val surface1: Color,
    val surface2: Color,
    val surface3: Color,
    val border: Color,
)

private val DARK_SIGNALS = KestrelSignalColors(
    accent = Color(0xFF38BDF8),
    onAccent = Color(0xFF061A26),
    accentSoft = Color(0x2438BDF8),
    proven = Color(0xFF34D399),
    onProven = Color(0xFF05261A),
    provenSoft = Color(0x2434D399),
    provenText = Color(0xFF34D399),
    partial = Color(0xFFFBBF24),
    onPartial = Color(0xFF291B00),
    partialSoft = Color(0x24FBBF24),
    partialText = Color(0xFFFBBF24),
    held = Color(0xFF818CF8),
    onHeld = Color(0xFF0F1238),
    error = Color(0xFFF87171),
    onError = Color(0xFF2B0707),
    errorText = Color(0xFFFCA5A5),
    surface1 = Color(0xFF151821),
    surface2 = Color(0xFF1D212D),
    surface3 = Color(0xFF262B3A),
    border = Color(0xFF2A3042),
)

private val AMOLED_SIGNALS = DARK_SIGNALS.copy(
    onAccent = Color(0xFF051622),
    onProven = Color(0xFF042117),
    onPartial = Color(0xFF261900),
    onHeld = Color(0xFF0D1033),
    surface1 = Color(0xFF0B0D11),
    surface2 = Color(0xFF12151C),
    surface3 = Color(0xFF1B202B),
    border = Color(0xFF222736),
)

private val LIGHT_SIGNALS = KestrelSignalColors(
    accent = Color(0xFF0284C7),
    onAccent = Color.White,
    accentSoft = Color(0x1A0284C7),
    proven = Color(0xFF15803D),
    onProven = Color.White,
    provenSoft = Color(0x1A15803D),
    provenText = Color(0xFF166534),
    partial = Color(0xFFB45309),
    onPartial = Color.White,
    partialSoft = Color(0x1AB45309),
    partialText = Color(0xFF92400E),
    held = Color(0xFF4338CA),
    onHeld = Color.White,
    error = Color(0xFFB91C1C),
    onError = Color.White,
    errorText = Color(0xFF991B1B),
    surface1 = Color.White,
    surface2 = Color(0xFFEEF1F6),
    surface3 = Color(0xFFE2E6EF),
    border = Color(0xFFD5DBE6),
)

public val LocalKestrelSignals: androidx.compose.runtime.ProvidableCompositionLocal<KestrelSignalColors> =
    staticCompositionLocalOf { DARK_SIGNALS }

private val LIGHT: ColorScheme = lightColorScheme(
    primary = LIGHT_SIGNALS.accent,
    onPrimary = LIGHT_SIGNALS.onAccent,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF07314A),
    secondary = Color(0xFF4B5565),
    onSecondary = Color.White,
    background = Color(0xFFF5F7FA),
    onBackground = Color(0xFF111827),
    surface = LIGHT_SIGNALS.surface1,
    onSurface = Color(0xFF111827),
    surfaceVariant = LIGHT_SIGNALS.surface2,
    onSurfaceVariant = Color(0xFF4B5565),
    outline = LIGHT_SIGNALS.border,
    error = LIGHT_SIGNALS.error,
    onError = LIGHT_SIGNALS.onError,
)

private val DARK_GREY: ColorScheme = darkColorScheme(
    primary = DARK_SIGNALS.accent,
    onPrimary = DARK_SIGNALS.onAccent,
    primaryContainer = Color(0xFF0C4A6E),
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = Color(0xFF98A2B3),
    onSecondary = Color(0xFF151821),
    background = Color(0xFF0D0F14),
    onBackground = Color(0xFFF0F3F8),
    surface = DARK_SIGNALS.surface1,
    onSurface = Color(0xFFF0F3F8),
    surfaceVariant = DARK_SIGNALS.surface2,
    onSurfaceVariant = Color(0xFF98A2B3),
    outline = DARK_SIGNALS.border,
    error = DARK_SIGNALS.error,
    onError = DARK_SIGNALS.onError,
)

private val DARK_BLACK: ColorScheme = DARK_GREY.copy(
    background = Color.Black,
    surface = AMOLED_SIGNALS.surface1,
    surfaceVariant = AMOLED_SIGNALS.surface2,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = AMOLED_SIGNALS.surface1,
    surfaceContainer = AMOLED_SIGNALS.surface2,
    surfaceContainerHigh = AMOLED_SIGNALS.surface3,
    surfaceContainerHighest = Color(0xFF222736),
    outline = AMOLED_SIGNALS.border,
)

/** Whether the chosen theme paints on a dark ground, which the system bars need to know. */
public fun isDark(theme: AppTheme, systemIsDark: Boolean): Boolean = when (theme) {
    AppTheme.SYSTEM -> systemIsDark
    AppTheme.LIGHT -> false
    AppTheme.DARK -> true
}

public val BUTTON_CORNER: Dp = 12.dp
public val CARD_CORNER: Dp = 16.dp

@Composable
public fun KButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(BUTTON_CORNER),
        colors = colors,
        content = content,
    )
}

@Composable
public fun KOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(BUTTON_CORNER),
        content = content,
    )
}

@Composable
public fun KestrelTheme(theme: AppTheme, trueBlack: Boolean, content: @Composable () -> Unit) {
    val systemIsDark = isSystemInDarkTheme()
    val dark = isDark(theme, systemIsDark)
    val scheme = when {
        !dark -> LIGHT
        trueBlack -> DARK_BLACK
        else -> DARK_GREY
    }
    val signals = when {
        !dark -> LIGHT_SIGNALS
        trueBlack -> AMOLED_SIGNALS
        else -> DARK_SIGNALS
    }
    CompositionLocalProvider(LocalKestrelSignals provides signals) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
