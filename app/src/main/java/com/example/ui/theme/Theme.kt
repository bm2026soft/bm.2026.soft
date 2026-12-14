package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.domain.AppFontChoice
import com.example.domain.AppLanguage
import com.example.domain.AppPaletteTheme
import com.example.domain.L10n
import com.example.domain.LocalTajerStrings

enum class ThemeMode(val labelAr: String) {
    SYSTEM("تلقائي حسب النظام"),
    LIGHT("الوضع الفاتح"),
    DARK("الوضع الداكن")
}

private fun buildLightColorScheme(palette: AppPaletteTheme): ColorScheme {
    return when (palette) {
        AppPaletteTheme.EMERALD -> lightColorScheme(
            primary = EmeraldPrimary,
            onPrimary = CrispWhite,
            primaryContainer = EmeraldContainer,
            onPrimaryContainer = OnEmeraldContainer,
            secondary = GoldAccent,
            onSecondary = CrispWhite,
            secondaryContainer = GoldContainer,
            onSecondaryContainer = OnGoldContainer,
            tertiary = IconTealLight,
            onTertiary = CrispWhite,
            background = SoftSlateBg,
            onBackground = SlateTextPrimary,
            surface = CrispWhite,
            onSurface = SlateTextPrimary,
            surfaceVariant = SlateSurfaceVariant,
            onSurfaceVariant = SlateTextSecondary,
            outline = SubtleBorderLight,
            outlineVariant = SubtleBorderLight,
            error = DebtRedLight,
            onError = CrispWhite,
            errorContainer = DebtRedBgLight,
            onErrorContainer = DebtRedLight
        )
        AppPaletteTheme.ROYAL_BLUE -> lightColorScheme(
            primary = Color(0xFF1D4ED8),
            onPrimary = CrispWhite,
            primaryContainer = Color(0xFFDBEAFE),
            onPrimaryContainer = Color(0xFF1E3A8A),
            secondary = Color(0xFF0891B2),
            onSecondary = CrispWhite,
            secondaryContainer = Color(0xFFCFFAFE),
            onSecondaryContainer = Color(0xFF164E63),
            tertiary = Color(0xFF7C3AED),
            onTertiary = CrispWhite,
            background = Color(0xFFF5F8FC),
            onBackground = SlateTextPrimary,
            surface = CrispWhite,
            onSurface = SlateTextPrimary,
            surfaceVariant = Color(0xFFEFF4FA),
            onSurfaceVariant = SlateTextSecondary,
            outline = Color(0xFFDCE6F2),
            outlineVariant = Color(0xFFDCE6F2),
            error = DebtRedLight,
            onError = CrispWhite,
            errorContainer = DebtRedBgLight,
            onErrorContainer = DebtRedLight
        )
        AppPaletteTheme.TEAL_OCEAN -> lightColorScheme(
            primary = Color(0xFF0F766E),
            onPrimary = CrispWhite,
            primaryContainer = Color(0xFFCCFBF1),
            onPrimaryContainer = Color(0xFF134E4A),
            secondary = Color(0xFFEA580C),
            onSecondary = CrispWhite,
            secondaryContainer = Color(0xFFFFEDD5),
            onSecondaryContainer = Color(0xFF7C2D12),
            tertiary = Color(0xFF0284C7),
            onTertiary = CrispWhite,
            background = Color(0xFFF4F8F8),
            onBackground = SlateTextPrimary,
            surface = CrispWhite,
            onSurface = SlateTextPrimary,
            surfaceVariant = Color(0xFFECF4F3),
            onSurfaceVariant = SlateTextSecondary,
            outline = Color(0xFFD9EAE8),
            outlineVariant = Color(0xFFD9EAE8),
            error = DebtRedLight,
            onError = CrispWhite,
            errorContainer = DebtRedBgLight,
            onErrorContainer = DebtRedLight
        )
        AppPaletteTheme.WARM_AMBER -> lightColorScheme(
            primary = Color(0xFF3F6212),
            onPrimary = CrispWhite,
            primaryContainer = Color(0xFFECFCCB),
            onPrimaryContainer = Color(0xFF1A2E05),
            secondary = Color(0xFFB45309),
            onSecondary = CrispWhite,
            secondaryContainer = Color(0xFFFEF3C7),
            onSecondaryContainer = Color(0xFF451A03),
            tertiary = Color(0xFF0F766E),
            onTertiary = CrispWhite,
            background = Color(0xFFFAF9F5),
            onBackground = SlateTextPrimary,
            surface = CrispWhite,
            onSurface = SlateTextPrimary,
            surfaceVariant = Color(0xFFF4F2EA),
            onSurfaceVariant = SlateTextSecondary,
            outline = Color(0xFFE7E4D8),
            outlineVariant = Color(0xFFE7E4D8),
            error = DebtRedLight,
            onError = CrispWhite,
            errorContainer = DebtRedBgLight,
            onErrorContainer = DebtRedLight
        )
        AppPaletteTheme.INDIGO_NIGHT -> lightColorScheme(
            primary = Color(0xFF4338CA),
            onPrimary = CrispWhite,
            primaryContainer = Color(0xFFE0E7FF),
            onPrimaryContainer = Color(0xFF1E1B4B),
            secondary = Color(0xFF0EA5E9),
            onSecondary = CrispWhite,
            secondaryContainer = Color(0xFFE0F2FE),
            onSecondaryContainer = Color(0xFF0C4A6E),
            tertiary = Color(0xFF8B5CF6),
            onTertiary = CrispWhite,
            background = Color(0xFFF6F7FC),
            onBackground = SlateTextPrimary,
            surface = CrispWhite,
            onSurface = SlateTextPrimary,
            surfaceVariant = Color(0xFFECEFFA),
            onSurfaceVariant = SlateTextSecondary,
            outline = Color(0xFFDCE1F5),
            outlineVariant = Color(0xFFDCE1F5),
            error = DebtRedLight,
            onError = CrispWhite,
            errorContainer = DebtRedBgLight,
            onErrorContainer = DebtRedLight
        )
        AppPaletteTheme.ROSE_BERRY -> lightColorScheme(
            primary = Color(0xFFBE185D),
            onPrimary = CrispWhite,
            primaryContainer = Color(0xFFFCE7F3),
            onPrimaryContainer = Color(0xFF500724),
            secondary = Color(0xFFD97706),
            onSecondary = CrispWhite,
            secondaryContainer = Color(0xFFFEF3C7),
            onSecondaryContainer = Color(0xFF451A03),
            tertiary = Color(0xFF9333EA),
            onTertiary = CrispWhite,
            background = Color(0xFFFDF7FA),
            onBackground = SlateTextPrimary,
            surface = CrispWhite,
            onSurface = SlateTextPrimary,
            surfaceVariant = Color(0xFFF7ECF2),
            onSurfaceVariant = SlateTextSecondary,
            outline = Color(0xFFEDD9E4),
            outlineVariant = Color(0xFFEDD9E4),
            error = DebtRedLight,
            onError = CrispWhite,
            errorContainer = DebtRedBgLight,
            onErrorContainer = DebtRedLight
        )
        AppPaletteTheme.MIDNIGHT_SLATE -> lightColorScheme(
            primary = Color(0xFF334155),
            onPrimary = CrispWhite,
            primaryContainer = Color(0xFFE2E8F0),
            onPrimaryContainer = Color(0xFF0F172A),
            secondary = Color(0xFF0D9488),
            onSecondary = CrispWhite,
            secondaryContainer = Color(0xFFCCFBF1),
            onSecondaryContainer = Color(0xFF134E4A),
            tertiary = Color(0xFF2563EB),
            onTertiary = CrispWhite,
            background = Color(0xFFF5F7F9),
            onBackground = SlateTextPrimary,
            surface = CrispWhite,
            onSurface = SlateTextPrimary,
            surfaceVariant = Color(0xFFE9EEF3),
            onSurfaceVariant = SlateTextSecondary,
            outline = Color(0xFFD5DEE8),
            outlineVariant = Color(0xFFD5DEE8),
            error = DebtRedLight,
            onError = CrispWhite,
            errorContainer = DebtRedBgLight,
            onErrorContainer = DebtRedLight
        )
        AppPaletteTheme.CRIMSON_RUBY -> lightColorScheme(
            primary = Color(0xFFB91C1C),
            onPrimary = CrispWhite,
            primaryContainer = Color(0xFFFEE2E2),
            onPrimaryContainer = Color(0xFF450A0A),
            secondary = Color(0xFFF59E0B),
            onSecondary = Color(0xFF451A03),
            secondaryContainer = Color(0xFFFEF3C7),
            onSecondaryContainer = Color(0xFF451A03),
            tertiary = Color(0xFF0F766E),
            onTertiary = CrispWhite,
            background = Color(0xFFFCF7F7),
            onBackground = SlateTextPrimary,
            surface = CrispWhite,
            onSurface = SlateTextPrimary,
            surfaceVariant = Color(0xFFF6ECEC),
            onSurfaceVariant = SlateTextSecondary,
            outline = Color(0xFFEBD8D8),
            outlineVariant = Color(0xFFEBD8D8),
            error = DebtRedLight,
            onError = CrispWhite,
            errorContainer = DebtRedBgLight,
            onErrorContainer = DebtRedLight
        )
        AppPaletteTheme.VIOLET_LUXE -> lightColorScheme(
            primary = Color(0xFF6D28D9),
            onPrimary = CrispWhite,
            primaryContainer = Color(0xFFEDE9FE),
            onPrimaryContainer = Color(0xFF2E1065),
            secondary = Color(0xFF10B981),
            onSecondary = CrispWhite,
            secondaryContainer = Color(0xFFD1FAE5),
            onSecondaryContainer = Color(0xFF064E3B),
            tertiary = Color(0xFFEC4899),
            onTertiary = CrispWhite,
            background = Color(0xFFF8F6FC),
            onBackground = SlateTextPrimary,
            surface = CrispWhite,
            onSurface = SlateTextPrimary,
            surfaceVariant = Color(0xFFF0ECFA),
            onSurfaceVariant = SlateTextSecondary,
            outline = Color(0xFFE2DAF4),
            outlineVariant = Color(0xFFE2DAF4),
            error = DebtRedLight,
            onError = CrispWhite,
            errorContainer = DebtRedBgLight,
            onErrorContainer = DebtRedLight
        )
        AppPaletteTheme.CYAN_SKY -> lightColorScheme(
            primary = Color(0xFF0369A1),
            onPrimary = CrispWhite,
            primaryContainer = Color(0xFFE0F2FE),
            onPrimaryContainer = Color(0xFF0C4A6E),
            secondary = Color(0xFF14B8A6),
            onSecondary = CrispWhite,
            secondaryContainer = Color(0xFFCCFBF1),
            onSecondaryContainer = Color(0xFF134E4A),
            tertiary = Color(0xFF6366F1),
            onTertiary = CrispWhite,
            background = Color(0xFFF4F9FC),
            onBackground = SlateTextPrimary,
            surface = CrispWhite,
            onSurface = SlateTextPrimary,
            surfaceVariant = Color(0xFFEAF3F9),
            onSurfaceVariant = SlateTextSecondary,
            outline = Color(0xFFD6E6F2),
            outlineVariant = Color(0xFFD6E6F2),
            error = DebtRedLight,
            onError = CrispWhite,
            errorContainer = DebtRedBgLight,
            onErrorContainer = DebtRedLight
        )
    }
}

private fun buildDarkColorScheme(palette: AppPaletteTheme): ColorScheme {
    return when (palette) {
        AppPaletteTheme.EMERALD -> darkColorScheme(
            primary = EmeraldLight,
            onPrimary = Color(0xFF022C22),
            primaryContainer = EmeraldDark,
            onPrimaryContainer = EmeraldContainer,
            secondary = GoldLight,
            onSecondary = Color(0xFF451A03),
            secondaryContainer = Color(0xFF78350F),
            onSecondaryContainer = GoldContainer,
            tertiary = IconTealDark,
            onTertiary = Color(0xFF134E4A),
            background = DarkSlateBg,
            onBackground = DarkTextPrimary,
            surface = DarkCardSurface,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkTextSecondary,
            outline = SubtleBorderDark,
            outlineVariant = SubtleBorderDark,
            error = DebtRedDark,
            onError = Color(0xFF450A0A),
            errorContainer = DebtRedBgDark,
            onErrorContainer = DebtRedDark
        )
        AppPaletteTheme.ROYAL_BLUE -> darkColorScheme(
            primary = Color(0xFF60A5FA),
            onPrimary = Color(0xFF0F172A),
            primaryContainer = Color(0xFF1E3A8A),
            onPrimaryContainer = Color(0xFFDBEAFE),
            secondary = Color(0xFF22D3EE),
            onSecondary = Color(0xFF083344),
            secondaryContainer = Color(0xFF155E75),
            onSecondaryContainer = Color(0xFFCFFAFE),
            tertiary = IconPurpleDark,
            onTertiary = Color(0xFF2E1065),
            background = DarkSlateBg,
            onBackground = DarkTextPrimary,
            surface = DarkCardSurface,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkTextSecondary,
            outline = SubtleBorderDark,
            outlineVariant = SubtleBorderDark,
            error = DebtRedDark,
            onError = Color(0xFF450A0A),
            errorContainer = DebtRedBgDark,
            onErrorContainer = DebtRedDark
        )
        AppPaletteTheme.TEAL_OCEAN -> darkColorScheme(
            primary = Color(0xFF2DD4BF),
            onPrimary = Color(0xFF042F2E),
            primaryContainer = Color(0xFF115E59),
            onPrimaryContainer = Color(0xFFCCFBF1),
            secondary = Color(0xFFFB923C),
            onSecondary = Color(0xFF431407),
            secondaryContainer = Color(0xFF9A3412),
            onSecondaryContainer = Color(0xFFFFEDD5),
            tertiary = IconBlueDark,
            onTertiary = Color(0xFF0C4A6E),
            background = DarkSlateBg,
            onBackground = DarkTextPrimary,
            surface = DarkCardSurface,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkTextSecondary,
            outline = SubtleBorderDark,
            outlineVariant = SubtleBorderDark,
            error = DebtRedDark,
            onError = Color(0xFF450A0A),
            errorContainer = DebtRedBgDark,
            onErrorContainer = DebtRedDark
        )
        AppPaletteTheme.WARM_AMBER -> darkColorScheme(
            primary = Color(0xFFA3E635),
            onPrimary = Color(0xFF1A2E05),
            primaryContainer = Color(0xFF365314),
            onPrimaryContainer = Color(0xFFECFCCB),
            secondary = GoldLight,
            onSecondary = Color(0xFF451A03),
            secondaryContainer = Color(0xFF78350F),
            onSecondaryContainer = GoldContainer,
            tertiary = IconTealDark,
            onTertiary = Color(0xFF042F2E),
            background = Color(0xFF121410),
            onBackground = DarkTextPrimary,
            surface = Color(0xFF1D201A),
            onSurface = DarkTextPrimary,
            surfaceVariant = Color(0xFF2A2E25),
            onSurfaceVariant = DarkTextSecondary,
            outline = Color(0xFF3A3F34),
            outlineVariant = Color(0xFF3A3F34),
            error = DebtRedDark,
            onError = Color(0xFF450A0A),
            errorContainer = DebtRedBgDark,
            onErrorContainer = DebtRedDark
        )
        AppPaletteTheme.INDIGO_NIGHT -> darkColorScheme(
            primary = Color(0xFF818CF8),
            onPrimary = Color(0xFF1E1B4B),
            primaryContainer = Color(0xFF3730A3),
            onPrimaryContainer = Color(0xFFE0E7FF),
            secondary = Color(0xFF38BDF8),
            onSecondary = Color(0xFF0C4A6E),
            secondaryContainer = Color(0xFF075985),
            onSecondaryContainer = Color(0xFFE0F2FE),
            tertiary = IconPurpleDark,
            onTertiary = Color(0xFF2E1065),
            background = DarkSlateBg,
            onBackground = DarkTextPrimary,
            surface = DarkCardSurface,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkTextSecondary,
            outline = SubtleBorderDark,
            outlineVariant = SubtleBorderDark,
            error = DebtRedDark,
            onError = Color(0xFF450A0A),
            errorContainer = DebtRedBgDark,
            onErrorContainer = DebtRedDark
        )
        AppPaletteTheme.ROSE_BERRY -> darkColorScheme(
            primary = Color(0xFFF472B6),
            onPrimary = Color(0xFF500724),
            primaryContainer = Color(0xFF9D174D),
            onPrimaryContainer = Color(0xFFFCE7F3),
            secondary = GoldLight,
            onSecondary = Color(0xFF451A03),
            secondaryContainer = Color(0xFF78350F),
            onSecondaryContainer = GoldContainer,
            tertiary = IconPurpleDark,
            onTertiary = Color(0xFF2E1065),
            background = Color(0xFF160E15),
            onBackground = DarkTextPrimary,
            surface = Color(0xFF231621),
            onSurface = DarkTextPrimary,
            surfaceVariant = Color(0xFF31202F),
            onSurfaceVariant = DarkTextSecondary,
            outline = Color(0xFF463043),
            outlineVariant = Color(0xFF463043),
            error = DebtRedDark,
            onError = Color(0xFF450A0A),
            errorContainer = DebtRedBgDark,
            onErrorContainer = DebtRedDark
        )
        AppPaletteTheme.MIDNIGHT_SLATE -> darkColorScheme(
            primary = Color(0xFF94A3B8),
            onPrimary = Color(0xFF0F172A),
            primaryContainer = Color(0xFF334155),
            onPrimaryContainer = Color(0xFFF1F5F9),
            secondary = Color(0xFF2DD4BF),
            onSecondary = Color(0xFF042F2E),
            secondaryContainer = Color(0xFF115E59),
            onSecondaryContainer = Color(0xFFCCFBF1),
            tertiary = IconBlueDark,
            onTertiary = Color(0xFF0C4A6E),
            background = Color(0xFF0A0E14),
            onBackground = DarkTextPrimary,
            surface = Color(0xFF141B24),
            onSurface = DarkTextPrimary,
            surfaceVariant = Color(0xFF1E2835),
            onSurfaceVariant = DarkTextSecondary,
            outline = Color(0xFF2F3C4E),
            outlineVariant = Color(0xFF2F3C4E),
            error = DebtRedDark,
            onError = Color(0xFF450A0A),
            errorContainer = DebtRedBgDark,
            onErrorContainer = DebtRedDark
        )
        AppPaletteTheme.CRIMSON_RUBY -> darkColorScheme(
            primary = Color(0xFFF87171),
            onPrimary = Color(0xFF450A0A),
            primaryContainer = Color(0xFF991B1B),
            onPrimaryContainer = Color(0xFFFEE2E2),
            secondary = GoldLight,
            onSecondary = Color(0xFF451A03),
            secondaryContainer = Color(0xFF78350F),
            onSecondaryContainer = GoldContainer,
            tertiary = IconTealDark,
            onTertiary = Color(0xFF042F2E),
            background = Color(0xFF160D0F),
            onBackground = DarkTextPrimary,
            surface = Color(0xFF221518),
            onSurface = DarkTextPrimary,
            surfaceVariant = Color(0xFF311E23),
            onSurfaceVariant = DarkTextSecondary,
            outline = Color(0xFF452B31),
            outlineVariant = Color(0xFF452B31),
            error = DebtRedDark,
            onError = Color(0xFF450A0A),
            errorContainer = DebtRedBgDark,
            onErrorContainer = DebtRedDark
        )
        AppPaletteTheme.VIOLET_LUXE -> darkColorScheme(
            primary = Color(0xFFA78BFA),
            onPrimary = Color(0xFF2E1065),
            primaryContainer = Color(0xFF5B21B6),
            onPrimaryContainer = Color(0xFFEDE9FE),
            secondary = EmeraldLight,
            onSecondary = Color(0xFF022C22),
            secondaryContainer = EmeraldDark,
            onSecondaryContainer = EmeraldContainer,
            tertiary = Color(0xFFF472B6),
            onTertiary = Color(0xFF500724),
            background = Color(0xFF110E1B),
            onBackground = DarkTextPrimary,
            surface = Color(0xFF1B162B),
            onSurface = DarkTextPrimary,
            surfaceVariant = Color(0xFF28213D),
            onSurfaceVariant = DarkTextSecondary,
            outline = Color(0xFF3B3258),
            outlineVariant = Color(0xFF3B3258),
            error = DebtRedDark,
            onError = Color(0xFF450A0A),
            errorContainer = DebtRedBgDark,
            onErrorContainer = DebtRedDark
        )
        AppPaletteTheme.CYAN_SKY -> darkColorScheme(
            primary = Color(0xFF38BDF8),
            onPrimary = Color(0xFF082F49),
            primaryContainer = Color(0xFF075985),
            onPrimaryContainer = Color(0xFFE0F2FE),
            secondary = Color(0xFF2DD4BF),
            onSecondary = Color(0xFF042F2E),
            secondaryContainer = Color(0xFF115E59),
            onSecondaryContainer = Color(0xFFCCFBF1),
            tertiary = Color(0xFF818CF8),
            onTertiary = Color(0xFF1E1B4B),
            background = DarkSlateBg,
            onBackground = DarkTextPrimary,
            surface = DarkCardSurface,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkTextSecondary,
            outline = SubtleBorderDark,
            outlineVariant = SubtleBorderDark,
            error = DebtRedDark,
            onError = Color(0xFF450A0A),
            errorContainer = DebtRedBgDark,
            onErrorContainer = DebtRedDark
        )
    }
}

val TajerShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun TajerProTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    palette: AppPaletteTheme = AppPaletteTheme.EMERALD,
    fontChoice: AppFontChoice = AppFontChoice.CAIRO,
    fontScale: Float = 1.0f,
    boldTextMode: Boolean = false,
    language: AppLanguage = AppLanguage.AR,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = if (isDark) buildDarkColorScheme(palette) else buildLightColorScheme(palette)
    val semanticColors = if (isDark) DarkSemanticColors else LightSemanticColors
    val typography = buildTajerTypography(
        fontChoice = fontChoice,
        fontScale = fontScale,
        boldMode = boldTextMode
    )
    val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val localizedStrings = L10n.strings(language)

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalTajerColors provides semanticColors,
        LocalTajerStrings provides localizedStrings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = TajerShapes,
            content = content
        )
    }
}
