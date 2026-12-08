package com.example.ucp2pam.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SkemaGelap = darkColorScheme(
    primary = HijauMuda,
    onPrimary = Color.Black,
    secondary = CoklatAksen,
    onSecondary = Color.White,
    error = Color(0xFFEF9A9A)
)

private val SkemaTerang = lightColorScheme(
    primary = HijauUtama,
    onPrimary = Color.White,
    primaryContainer = HijauLatar,
    onPrimaryContainer = HijauUtama,
    secondary = CoklatAksen,
    onSecondary = Color.White,
    background = LatarTerang,
    onBackground = TeksGelap,
    surface = PermukaanTerang,
    onSurface = TeksGelap,
    surfaceVariant = Color(0xFFF0F4F0),
    onSurfaceVariant = TeksAbu,
    error = MerahError,
    onError = Color.White,
    errorContainer = MerahLatar,
    onErrorContainer = MerahError
)

@Composable
fun UCP2PAMTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val skemaWarna = if (darkTheme) SkemaGelap else SkemaTerang

    MaterialTheme(
        colorScheme = skemaWarna,
        typography = Typography,
        content = content
    )
}
