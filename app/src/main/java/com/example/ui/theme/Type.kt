package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AppFontChoice

val CairoFontFamily = FontFamily(
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo, FontWeight.Medium),
    Font(R.font.cairo, FontWeight.SemiBold),
    Font(R.font.cairo, FontWeight.Bold)
)

val TajawalFontFamily = FontFamily(
    Font(R.font.tajawal, FontWeight.Normal),
    Font(R.font.tajawal, FontWeight.Medium),
    Font(R.font.tajawal, FontWeight.SemiBold),
    Font(R.font.tajawal, FontWeight.Bold)
)

val IbmPlexArabicFontFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Bold)
)

val ReadexProFontFamily = FontFamily(
    Font(R.font.readex_pro, FontWeight.Normal),
    Font(R.font.readex_pro, FontWeight.Medium),
    Font(R.font.readex_pro, FontWeight.SemiBold),
    Font(R.font.readex_pro, FontWeight.Bold)
)

fun fontFamilyForChoice(choice: AppFontChoice): FontFamily = when (choice) {
    AppFontChoice.CAIRO -> CairoFontFamily
    AppFontChoice.TAJAWAL -> TajawalFontFamily
    AppFontChoice.IBM_PLEX -> IbmPlexArabicFontFamily
    AppFontChoice.READEX -> ReadexProFontFamily
    AppFontChoice.SYSTEM -> FontFamily.Default
}

fun buildTajerTypography(
    fontChoice: AppFontChoice = AppFontChoice.CAIRO,
    fontScale: Float = 1.0f,
    boldMode: Boolean = false
): Typography {
    val family = fontFamilyForChoice(fontChoice)
    val s = fontScale.coerceIn(0.88f, 1.32f)
    val bodyW = if (boldMode) FontWeight.Medium else FontWeight.Normal
    val medW = if (boldMode) FontWeight.Bold else FontWeight.SemiBold
    val titleW = FontWeight.Bold

    return Typography(
        displaySmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = (28f * s).sp,
            lineHeight = (40f * s).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = (23f * s).sp,
            lineHeight = (34f * s).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = (19.5f * s).sp,
            lineHeight = (29f * s).sp
        ),
        titleLarge = TextStyle(
            fontFamily = family,
            fontWeight = titleW,
            fontSize = (18f * s).sp,
            lineHeight = (27f * s).sp
        ),
        titleMedium = TextStyle(
            fontFamily = family,
            fontWeight = medW,
            fontSize = (16f * s).sp,
            lineHeight = (25f * s).sp
        ),
        titleSmall = TextStyle(
            fontFamily = family,
            fontWeight = medW,
            fontSize = (14.5f * s).sp,
            lineHeight = (23f * s).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = family,
            fontWeight = bodyW,
            fontSize = (15.5f * s).sp,
            lineHeight = (25f * s).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = family,
            fontWeight = bodyW,
            fontSize = (14f * s).sp,
            lineHeight = (23f * s).sp
        ),
        bodySmall = TextStyle(
            fontFamily = family,
            fontWeight = bodyW,
            fontSize = (12.5f * s).sp,
            lineHeight = (20f * s).sp
        ),
        labelLarge = TextStyle(
            fontFamily = family,
            fontWeight = medW,
            fontSize = (14f * s).sp,
            lineHeight = (21f * s).sp
        ),
        labelMedium = TextStyle(
            fontFamily = family,
            fontWeight = if (boldMode) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = (12.5f * s).sp,
            lineHeight = (19f * s).sp
        ),
        labelSmall = TextStyle(
            fontFamily = family,
            fontWeight = if (boldMode) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = (11.5f * s).sp,
            lineHeight = (17f * s).sp
        )
    )
}

val TajerTypography = buildTajerTypography()

fun TextStyle.tabularNumbers(): TextStyle = copy(fontFeatureSettings = "tnum")
