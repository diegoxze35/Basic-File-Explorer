package com.damm.files.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

private val IpnLightColorScheme = lightColorScheme(
    primary = IpnPrimaryLight,
    onPrimary = IpnOnPrimaryLight,
    secondary = IpnSecondaryLight,
    // ...
)

private val IpnDarkColorScheme = darkColorScheme(
    primary = IpnPrimaryDark,
    onPrimary = IpnOnPrimaryDark,
    secondary = IpnSecondaryDark,
    // ...
)

private val BlueLightColorScheme = lightColorScheme(
    primary = BluePrimaryLight,
    onPrimary = BlueOnPrimaryLight,
    secondary = BlueSecondaryLight,
    // ...
)

private val BlueDarkColorScheme = darkColorScheme(
    primary = BluePrimaryDark,
    onPrimary = BlueOnPrimaryDark,
    secondary = BlueSecondaryDark,
    // ...
)

enum class AppTheme {
    IPN, BLUE
}

val LocalAppTheme = staticCompositionLocalOf { AppTheme.IPN }

@Composable
fun FilesTheme(
    appTheme: AppTheme = LocalAppTheme.current,
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> when (appTheme) {
            AppTheme.IPN -> if (darkTheme) IpnDarkColorScheme else IpnLightColorScheme
            AppTheme.BLUE -> if (darkTheme) BlueDarkColorScheme else BlueLightColorScheme
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}