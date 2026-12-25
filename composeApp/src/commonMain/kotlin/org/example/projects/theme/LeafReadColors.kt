package org.example.projects.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

private val Cream = Color(0xFFFAF6EE)
private val Paper = Color(0xFFFFFFFF)
private val Ink = Color(0xFF1F1B16)
private val Forest = Color(0xFF1F5B3A)
private val Terracotta = Color(0xFF9A4A2B)

val LeafReadLightColors = lightColorScheme(
    primary = Forest,
    onPrimary = Paper,
    primaryContainer = Color(0xFFD5E8DA),
    onPrimaryContainer = Color(0xFF0B2E1B),
    secondary = Color(0xFF5B6B5F),
    onSecondary = Paper,
    secondaryContainer = Color(0xFFE3EBE2),
    onSecondaryContainer = Color(0xFF1B251E),
    tertiary = Terracotta,
    onTertiary = Paper,
    tertiaryContainer = Color(0xFFF6DFD3),
    onTertiaryContainer = Color(0xFF3C1608),
    background = Cream,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Color(0xFFEFE8DB),
    surfaceContainerHighest = Color(0xFFEFE8DB),
    onSurfaceVariant = Color(0xFF5A5247),
    outline = Color(0xFF8A8072),
    outlineVariant = Color(0xFFDDD4C4),
    error = Color(0xFFB3261E),
    onError = Paper
)

val LeafReadDarkColors = darkColorScheme(
    primary = Color(0xFF8FCFA6),
    onPrimary = Color(0xFF0B2E1B),
    primaryContainer = Color(0xFF1F5B3A),
    onPrimaryContainer = Color(0xFFD5E8DA),
    secondary = Color(0xFFBAC9BD),
    onSecondary = Color(0xFF26332A),
    secondaryContainer = Color(0xFF3B4A40),
    onSecondaryContainer = Color(0xFFE3EBE2),
    tertiary = Color(0xFFF0B08F),
    onTertiary = Color(0xFF4A1E0C),
    tertiaryContainer = Color(0xFF6B3018),
    onTertiaryContainer = Color(0xFFF6DFD3),
    background = Color(0xFF161411),
    onBackground = Color(0xFFEDE6DA),
    surface = Color(0xFF1F1C18),
    onSurface = Color(0xFFEDE6DA),
    surfaceVariant = Color(0xFF2E2A24),
    surfaceContainerHighest = Color(0xFF2E2A24),
    onSurfaceVariant = Color(0xFFCFC5B6),
    outline = Color(0xFF9A9082),
    outlineVariant = Color(0xFF4A443B),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)
