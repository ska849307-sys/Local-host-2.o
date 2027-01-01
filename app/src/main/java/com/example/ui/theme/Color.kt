package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// -----------------------------------------------------------------------------
// LocalCast Semantic Design Tokens (Derived from existing OLED Navy + Cyan brand)
// -----------------------------------------------------------------------------

// Backgrounds & Surfaces (OLED Dark Hierarchy)
val AppBackground = Color(0xFF0A0E17)
val PureBlack = Color(0xFF000000)
val SurfaceElevated = Color(0xFF0F1520)
val SurfaceCard = Color(0xFF131B29)
val SurfaceCardHover = Color(0xFF1C273B)
val SurfaceVariant = Color(0xFF192334)
val SurfaceOverlay = Color(0xF0121722)
val SurfaceScrim = Color(0xC7000000)

// Borders & Dividers (BorderStrong meets >= 3:1 contrast on primary dark surfaces)
val BorderSubtle = Color(0xFF1B2638)
val BorderDefault = Color(0xFF2B3C57)
val BorderStrong = Color(0xFF526B8F)

// Brand Tokens (One primary Cyan accent + accessible deep-blue secondary action tone)
val BrandPrimary = Color(0xFF00E5FF)
val OnBrandPrimary = Color(0xFF000000) // 13.65:1 contrast on BrandPrimary
val BrandPrimaryDim = Color(0xFF009AB3)
val BrandPrimaryContainer = Color(0xFF00363D)
val OnBrandPrimaryContainer = Color(0xFF80F2FF)
val BrandPrimaryGlow = Color(0x3300E5FF)

val BrandSecondary = Color(0xFF185BD1)
val OnBrandSecondary = Color(0xFFFFFFFF) // 6.08:1 contrast on BrandSecondary (AA pass)
val BrandSecondaryLight = Color(0xFF5393FF)
val BrandSecondaryContainer = Color(0xFF102A5C)
val OnBrandSecondaryContainer = Color(0xFFBBD2FF)

// Focus & Selection Tokens (10-foot TV D-Pad & keyboard focus visibility)
val FocusBorder = BrandPrimary
val FocusSurface = Color(0xFF1C283C)
val UnfocusedCardSurface = Color(0xFF101724)

// Text Tokens (ALL verified >= 4.5:1 WCAG AA across AppBackground..SurfaceVariant)
val TextPrimary = Color(0xFFF1F5F9)   // 14.40:1 - 19.17:1
val TextSecondary = Color(0xFFB4C4D8) // 8.88:1  - 12.01:1
val TextMuted = Color(0xFF8294AC)     // 5.09:1  - 6.82:1
val TextDisabled = Color(0xFF7C8FA8)  // 4.77:1  - 6.38:1

// Status Tokens (Distinct hues, AA contrast on dark, always paired with icon/text cues)
val StatusSuccess = Color(0xFF00E676)
val OnStatusSuccess = Color(0xFF000000) // 12.58:1
val StatusWarning = Color(0xFFFFAB00)
val OnStatusWarning = Color(0xFF000000) // 11.08:1
val StatusError = Color(0xFFFF6666)
val OnStatusError = Color(0xFF000000)   // 7.34:1
val StatusErrorContainer = Color(0xFF47161B)
val OnStatusErrorContainer = Color(0xFFFFB4B4)
val StatusOffline = TextMuted

// Media Category Token (Audio accent previously duplicated as raw hex)
val CategoryAudio = Color(0xFFB388FF) // 5.92:1 - 7.24:1 on dark surfaces

// HUD Editor Tokens (formerly hard-coded in PspHudEditorPanel)
val EditorSurfaceLight = Color(0xFFE5EAF2)
val EditorSurfaceDark = Color(0xFF1A2232)
val EditorContentDark = Color(0xFF111827)
val EditorDisplayBg = Color(0xFF070A10)

// -----------------------------------------------------------------------------
// Backward-compatible aliases pointing to canonical semantic tokens above
// (Ensures every existing screen automatically inherits verified AA contrast)
// -----------------------------------------------------------------------------
val DarkBackground = AppBackground
val DarkSurface = SurfaceElevated
val DarkSurfaceCard = SurfaceCard
val DarkSurfaceCardHover = SurfaceCardHover
val DarkSurfaceVariant = SurfaceVariant
val DarkBorder = BorderDefault
val DarkBorderSubtle = BorderSubtle

val TvFocusBorder = FocusBorder
val TvCardFocused = FocusSurface
val TvCardUnfocused = UnfocusedCardSurface

val CyanAccent = BrandPrimary
val CyanAccentDim = BrandPrimaryDim
val CyanGlow = BrandPrimaryGlow
val NeonPink = Color(0xFFFF2A85)
val ElectricYellow = Color(0xFFFFD600)
val NeonGreen = StatusSuccess
val NeonEmerald = StatusSuccess
val VibrantOrange = Color(0xFFFF6D00)
val ElectricBlue = BrandSecondary
val ElectricBlueLight = BrandSecondaryLight
val AmberPending = StatusWarning
val CoralWarning = StatusError

// PSP Authentic Hardware Button Colors (preserved intentionally for physical controller fidelity)
val PspTriangleGreen = StatusSuccess
val PspCircleRed = Color(0xFFFF3D00)
val PspCrossBlue = Color(0xFF2979FF)
val PspSquarePink = Color(0xFFF50057)
val PspDpadSlate = Color(0xFF1E293B)
val PspDpadPressed = Color(0xFF334155)
