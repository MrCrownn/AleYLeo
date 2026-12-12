package com.aleyleo.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val EsquemaClaro = lightColorScheme(
    primary = Terracota,
    onPrimary = Lino,
    primaryContainer = TerracotaSuave,
    onPrimaryContainer = TerracotaOscuro,
    secondary = Ocre,
    onSecondary = Lino,
    secondaryContainer = OcreSuave,
    onSecondaryContainer = Espresso,
    tertiary = Oliva,
    onTertiary = Lino,
    tertiaryContainer = OlivaSuave,
    onTertiaryContainer = Espresso,
    background = Crema,
    onBackground = Espresso,
    surface = Lino,
    onSurface = Espresso,
    surfaceVariant = CremaHonda,
    onSurfaceVariant = EspressoSuave,
    outline = Arena,
    outlineVariant = Color(0xFFE9DCCA),
    error = Color(0xFFA63A2B),
    onError = Lino,
    errorContainer = Color(0xFFF7DAD4),
    onErrorContainer = Color(0xFF5C1B12)
)

private val EsquemaOscuro = darkColorScheme(
    primary = TerracotaClaro,
    onPrimary = Color(0xFF431D0D),
    primaryContainer = Color(0xFF6B301A),
    onPrimaryContainer = TerracotaSuave,
    secondary = OcreClaro,
    onSecondary = Color(0xFF3E2C08),
    secondaryContainer = Color(0xFF5A4313),
    onSecondaryContainer = OcreSuave,
    tertiary = OlivaClaro,
    onTertiary = Color(0xFF27300F),
    tertiaryContainer = Color(0xFF3E4726),
    onTertiaryContainer = OlivaSuave,
    background = CremaOscura,
    onBackground = TextoClaro,
    surface = SuperficieOscura,
    onSurface = TextoClaro,
    surfaceVariant = Color(0xFF3A3129),
    onSurfaceVariant = Color(0xFFDCC9B6),
    outline = Color(0xFF7A6656),
    outlineVariant = Color(0xFF4A3F35),
    error = Color(0xFFEBA79A),
    onError = Color(0xFF53180F),
    errorContainer = Color(0xFF7A2A1D),
    onErrorContainer = Color(0xFFF7DAD4)
)

private val Formas = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun AleYLeoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Paleta propia: el color dinámico se desactiva para conservar la identidad de marca.
    val colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Formas,
        content = content
    )
}
