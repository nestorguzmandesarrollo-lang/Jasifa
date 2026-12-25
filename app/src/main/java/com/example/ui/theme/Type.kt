package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val CinzelFontFamily = FontFamily(
    Font(R.font.cinzel, FontWeight.Normal),
    Font(R.font.cinzel, FontWeight.SemiBold),
    Font(R.font.cinzel, FontWeight.Bold)
)

val LoraFontFamily = FontFamily(
    Font(R.font.lora, FontWeight.Normal),
    Font(R.font.lora, FontWeight.Medium)
)

val PlusJakartaFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold)
)

val Typography = Typography(
    displaySmall = TextStyle(
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.4.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.25.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.2.sp
    ),
    titleLarge = TextStyle(
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.15.sp
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = LoraFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.2.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.15.sp
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.2.sp
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    )
)

fun scaledTypography(baseFontSizeSp: Int): Typography {
    val clampedSp = baseFontSizeSp.coerceIn(12, 30)
    val scale = clampedSp / 18f

    fun scaleStyle(
        base: TextStyle,
        baseSizeSp: Float,
        lineHeightFactor: Float,
        minSp: Float,
        maxSp: Float
    ): TextStyle {
        val newSize = (baseSizeSp * scale).coerceIn(minSp, maxSp)
        return base.copy(
            fontSize = newSize.sp,
            lineHeight = (newSize * lineHeightFactor).sp
        )
    }

    return Typography.copy(
        displaySmall = scaleStyle(Typography.displaySmall, 30f, 1.25f, 20f, 40f),
        headlineLarge = scaleStyle(Typography.headlineLarge, 28f, 1.28f, 18f, 38f),
        headlineMedium = scaleStyle(Typography.headlineMedium, 24f, 1.30f, 16f, 36f),
        headlineSmall = scaleStyle(Typography.headlineSmall, 20f, 1.32f, 14f, 32f),
        titleLarge = scaleStyle(Typography.titleLarge, 18f, 1.35f, 13f, 30f),
        titleMedium = scaleStyle(Typography.titleMedium, 16f, 1.38f, 12f, 27f),
        titleSmall = scaleStyle(Typography.titleSmall, 14f, 1.40f, 11f, 24f),
        bodyLarge = Typography.bodyLarge.copy(
            fontSize = clampedSp.sp,
            lineHeight = (clampedSp * 1.55f).sp
        ),
        bodyMedium = scaleStyle(Typography.bodyMedium, 14f, 1.48f, 10.5f, 25f),
        bodySmall = scaleStyle(Typography.bodySmall, 12f, 1.45f, 9.5f, 21f),
        labelLarge = scaleStyle(Typography.labelLarge, 13f, 1.38f, 10.5f, 18f),
        labelMedium = scaleStyle(Typography.labelMedium, 12f, 1.36f, 9.5f, 16.5f),
        labelSmall = scaleStyle(Typography.labelSmall, 11f, 1.35f, 9f, 15f)
    )
}
