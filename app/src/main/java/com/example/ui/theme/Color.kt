package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Primary Brand Colors — Calm Eye-Friendly Emerald & Warm Gold
val EmeraldPrimary = Color(0xFF047857)
val EmeraldDark = Color(0xFF065F46)
val EmeraldLight = Color(0xFF10B981)
val EmeraldContainer = Color(0xFFD1FAE5)
val OnEmeraldContainer = Color(0xFF022C22)

val GoldAccent = Color(0xFFD97706)
val GoldLight = Color(0xFFF59E0B)
val GoldContainer = Color(0xFFFEF3C7)
val OnGoldContainer = Color(0xFF451A03)

// Tajer Lite Core Brand Tokens (#0A3B8A, #D4AF37, #FFFFFF)
val TajerDeepBlue = Color(0xFF0A3B8A)
val TajerDeepBlueDark = Color(0xFF062356)
val TajerDeepBlueNight = Color(0xFF04173A)
val TajerDeepBlueSoft = Color(0xFFEAF0FA)
val TajerGold = Color(0xFFD4AF37)
val TajerGoldBright = Color(0xFFF0D26A)
val TajerGoldSoft = Color(0xFFFCF6E3)
val TajerGoldBorder = Color(0xFFE5CA6E)
val TajerPureWhite = Color(0xFFFFFFFF)
val TajerInkDark = Color(0xFF0F1B33)
val TajerMutedInk = Color(0xFF4C5B78)

// Light Surfaces — Soft Warm Mist (zero harsh glare)
val SoftSlateBg = Color(0xFFF4F7F6)
val CrispWhite = Color(0xFFFFFFFF)
val SubtleBorderLight = Color(0xFFE2E8E5)
val SlateTextPrimary = Color(0xFF0F172A)
val SlateTextSecondary = Color(0xFF475569)
val SlateSurfaceVariant = Color(0xFFEEF2F1)

// Dark Surfaces — Deep Calm Slate
val DarkSlateBg = Color(0xFF0B131E)
val DarkCardSurface = Color(0xFF162132)
val DarkSurfaceVariant = Color(0xFF212E42)
val SubtleBorderDark = Color(0xFF2E3D54)
val DarkTextPrimary = Color(0xFFF8FAFC)
val DarkTextSecondary = Color(0xFF94A3B8)

// Strict Money In (Green) / Money Out (Red) Semantic Colors
val DebtRedLight = Color(0xFFDC2626)
val DebtRedBgLight = Color(0xFFFEE2E2)
val DebtRedDark = Color(0xFFF87171)
val DebtRedBgDark = Color(0xFF450A0A)

val ProfitGreenLight = Color(0xFF15803D)
val ProfitGreenBgLight = Color(0xFFDCFCE7)
val ProfitGreenDark = Color(0xFF4ADE80)
val ProfitGreenBgDark = Color(0xFF052E16)

val WarningAmberLight = Color(0xFFD97706)
val WarningAmberBgLight = Color(0xFFFEF3C7)
val WarningAmberDark = Color(0xFFFBBF24)
val WarningAmberBgDark = Color(0xFF451A03)

// Expressive Realistic Icon Colors
val IconBlueLight = Color(0xFF0284C7)
val IconBlueBgLight = Color(0xFFE0F2FE)
val IconBlueDark = Color(0xFF38BDF8)
val IconBlueBgDark = Color(0xFF0C4A6E)

val IconPurpleLight = Color(0xFF7C3AED)
val IconPurpleBgLight = Color(0xFFEDE9FE)
val IconPurpleDark = Color(0xFFA78BFA)
val IconPurpleBgDark = Color(0xFF4C1D95)

val IconTealLight = Color(0xFF0D9488)
val IconTealBgLight = Color(0xFFCCFBF1)
val IconTealDark = Color(0xFF2DD4BF)
val IconTealBgDark = Color(0xFF134E4A)

@Immutable
data class TajerSemanticColors(
    val debtRed: Color,
    val debtRedContainer: Color,
    val profitGreen: Color,
    val profitGreenContainer: Color,
    val warningAmber: Color,
    val warningAmberContainer: Color,
    val infoBlue: Color,
    val infoBlueContainer: Color,
    val accentPurple: Color,
    val accentPurpleContainer: Color,
    val tealMedical: Color,
    val tealMedicalContainer: Color,
    val cardBorder: Color,
    val subtleSurface: Color
)

val LightSemanticColors = TajerSemanticColors(
    debtRed = DebtRedLight,
    debtRedContainer = DebtRedBgLight,
    profitGreen = ProfitGreenLight,
    profitGreenContainer = ProfitGreenBgLight,
    warningAmber = WarningAmberLight,
    warningAmberContainer = WarningAmberBgLight,
    infoBlue = IconBlueLight,
    infoBlueContainer = IconBlueBgLight,
    accentPurple = IconPurpleLight,
    accentPurpleContainer = IconPurpleBgLight,
    tealMedical = IconTealLight,
    tealMedicalContainer = IconTealBgLight,
    cardBorder = SubtleBorderLight,
    subtleSurface = SlateSurfaceVariant
)

val DarkSemanticColors = TajerSemanticColors(
    debtRed = DebtRedDark,
    debtRedContainer = DebtRedBgDark,
    profitGreen = ProfitGreenDark,
    profitGreenContainer = ProfitGreenBgDark,
    warningAmber = WarningAmberDark,
    warningAmberContainer = WarningAmberBgDark,
    infoBlue = IconBlueDark,
    infoBlueContainer = IconBlueBgDark,
    accentPurple = IconPurpleDark,
    accentPurpleContainer = IconPurpleBgDark,
    tealMedical = IconTealDark,
    tealMedicalContainer = IconTealBgDark,
    cardBorder = SubtleBorderDark,
    subtleSurface = DarkSurfaceVariant
)

val LocalTajerColors = staticCompositionLocalOf { LightSemanticColors }
