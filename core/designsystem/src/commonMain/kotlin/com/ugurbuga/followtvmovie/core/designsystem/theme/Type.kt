package com.ugurbuga.followtvmovie.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import followtvmovie.core.designsystem.generated.resources.Res
import followtvmovie.core.designsystem.generated.resources.league_spartan_light
import followtvmovie.core.designsystem.generated.resources.league_spartan_regular
import followtvmovie.core.designsystem.generated.resources.league_spartan_semi_bold
import org.jetbrains.compose.resources.Font

@Composable
fun getLeagueSpartanFontFamily(): FontFamily {
    return FontFamily(
        Font(Res.font.league_spartan_light, weight = FontWeight.Light),
        Font(Res.font.league_spartan_regular, weight = FontWeight.Normal),
        Font(Res.font.league_spartan_semi_bold, weight = FontWeight.SemiBold),
        Font(Res.font.league_spartan_semi_bold, weight = FontWeight.Bold),
    )
}

@Composable
fun getTypography(): Typography {
    val fontFamily = getLeagueSpartanFontFamily()
    val defaultTypography = Typography()
    return Typography(
        displayLarge = defaultTypography.displayLarge.copy(fontFamily = fontFamily),
        displayMedium = defaultTypography.displayMedium.copy(fontFamily = fontFamily),
        displaySmall = defaultTypography.displaySmall.copy(fontFamily = fontFamily),
        headlineLarge = defaultTypography.headlineLarge.copy(fontFamily = fontFamily),
        headlineMedium = defaultTypography.headlineMedium.copy(fontFamily = fontFamily),
        headlineSmall = defaultTypography.headlineSmall.copy(fontFamily = fontFamily),
        titleLarge = defaultTypography.titleLarge.copy(fontFamily = fontFamily),
        titleMedium = defaultTypography.titleMedium.copy(fontFamily = fontFamily),
        titleSmall = defaultTypography.titleSmall.copy(fontFamily = fontFamily),
        bodyLarge = defaultTypography.bodyLarge.copy(fontFamily = fontFamily),
        bodyMedium = defaultTypography.bodyMedium.copy(fontFamily = fontFamily),
        bodySmall = defaultTypography.bodySmall.copy(fontFamily = fontFamily),
        labelLarge = defaultTypography.labelLarge.copy(fontFamily = fontFamily),
        labelMedium = defaultTypography.labelMedium.copy(fontFamily = fontFamily),
        labelSmall = defaultTypography.labelSmall.copy(fontFamily = fontFamily),
    )
}
