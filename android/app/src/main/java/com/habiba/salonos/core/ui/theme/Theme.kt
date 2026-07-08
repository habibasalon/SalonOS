package com.habiba.salonos.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// ── Light Color Scheme ───────────────────────────────────────────────────────
// Uses Habiba amber primary against near-white surfaces.
private val LightColorScheme = lightColorScheme(
    primary          = HabibaAmber40,
    onPrimary        = HabibaNeutral99,
    primaryContainer = HabibaAmber80,
    onPrimaryContainer = HabibaAmber10,

    secondary        = HabibaWarm40,
    onSecondary      = HabibaNeutral99,
    secondaryContainer = HabibaWarm80,
    onSecondaryContainer = HabibaWarm10,

    tertiary         = HabibaRose40,
    onTertiary       = HabibaNeutral99,
    tertiaryContainer = HabibaRose80,
    onTertiaryContainer = HabibaRose10,

    background       = HabibaNeutral99,
    onBackground     = HabibaNeutral10,
    surface          = HabibaNeutral99,
    onSurface        = HabibaNeutral10,

    error            = HabibaError40,
    onError          = HabibaNeutral99,
    errorContainer   = HabibaError80,
    onErrorContainer = HabibaError40,
)

// ── Dark Color Scheme ────────────────────────────────────────────────────────
// Inverts to light amber tones on deep charcoal surfaces.
private val DarkColorScheme = darkColorScheme(
    primary          = HabibaAmber80,
    onPrimary        = HabibaAmber10,
    primaryContainer = HabibaAmber40,
    onPrimaryContainer = HabibaAmber80,

    secondary        = HabibaWarm80,
    onSecondary      = HabibaWarm10,
    secondaryContainer = HabibaWarm40,
    onSecondaryContainer = HabibaWarm80,

    tertiary         = HabibaRose80,
    onTertiary       = HabibaRose10,
    tertiaryContainer = HabibaRose40,
    onTertiaryContainer = HabibaRose80,

    background       = HabibaNeutral10,
    onBackground     = HabibaNeutral99,
    surface          = HabibaNeutral10,
    onSurface        = HabibaNeutral99,

    error            = HabibaError80,
    onError          = HabibaError40,
    errorContainer   = HabibaError40,
    onErrorContainer = HabibaError80,
)

/**
 * Habiba Printer SDK theme.
 *
 * Dynamic color is intentionally disabled: we must always render Habiba brand
 * colors regardless of the user's system wallpaper (API 31+ feature). This
 * ensures visual consistency on POS devices which may have wallpapers set.
 *
 * @param darkTheme  Whether to use the dark palette. Defaults to system setting.
 * @param content    The composable content to render inside the theme.
 */
@Composable
fun HabibaPrinterSDKTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = HabibaTypography,
        content     = content,
    )
}
