package au.edu.jcu.shiruichen.starlitatlas.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import au.edu.jcu.shiruichen.starlitatlas.R

// Fonts are bundled with the app (no online font requests), so no third party sees app usage.
// Both families are licensed under the SIL Open Font License; see docs/licenses.

/** Cormorant Garamond (variable): the antique star-chart voice used for headings. */
@OptIn(ExperimentalTextApi::class)
val DisplayFamily =
    FontFamily(
        Font(
            R.font.cormorant_garamond_variable,
            FontWeight.Light,
            variationSettings = FontVariation.Settings(FontVariation.weight(300)),
        ),
        Font(
            R.font.cormorant_garamond_variable,
            FontWeight.Normal,
            variationSettings = FontVariation.Settings(FontVariation.weight(400)),
        ),
        Font(
            R.font.cormorant_garamond_variable,
            FontWeight.SemiBold,
            variationSettings = FontVariation.Settings(FontVariation.weight(600)),
        ),
    )

/** Space Mono: coordinates, timestamps and other instrument-style readouts. */
val DataFamily =
    FontFamily(
        Font(R.font.space_mono_regular, FontWeight.Normal),
        Font(R.font.space_mono_bold, FontWeight.Bold),
    )

private val base = Typography()

// Cormorant has a small x-height, so display sizes are larger than the Material defaults.
val AtlasTypography =
    Typography(
        displayLarge =
            base.displayLarge.copy(
                fontFamily = DisplayFamily,
                fontWeight = FontWeight.Light,
                fontSize = 64.sp,
                lineHeight = 68.sp,
            ),
        displayMedium =
            base.displayMedium.copy(
                fontFamily = DisplayFamily,
                fontWeight = FontWeight.Light,
                fontSize = 52.sp,
                lineHeight = 56.sp,
            ),
        displaySmall =
            base.displaySmall.copy(
                fontFamily = DisplayFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 40.sp,
                lineHeight = 44.sp,
            ),
        headlineLarge =
            base.headlineLarge.copy(
                fontFamily = DisplayFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 38.sp,
                lineHeight = 42.sp,
            ),
        headlineMedium =
            base.headlineMedium.copy(
                fontFamily = DisplayFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 32.sp,
                lineHeight = 36.sp,
            ),
        headlineSmall =
            base.headlineSmall.copy(
                fontFamily = DisplayFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 27.sp,
                lineHeight = 31.sp,
            ),
        titleLarge =
            base.titleLarge.copy(
                fontFamily = DisplayFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
                lineHeight = 28.sp,
            ),
        labelMedium = base.labelMedium.copy(fontFamily = DataFamily),
        labelSmall = base.labelSmall.copy(fontFamily = DataFamily),
    )

/** Text style for instrument readouts such as "51.50 N, 0.12 W". */
val ReadoutStyle =
    TextStyle(
        fontFamily = DataFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.4.sp,
    )
