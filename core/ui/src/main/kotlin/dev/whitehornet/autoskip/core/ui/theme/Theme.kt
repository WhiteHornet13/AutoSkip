package dev.whitehornet.autoskip.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Colores que no existen en Material 3 pero forman parte de la identidad de AutoSkip. */
@Immutable
data class AutoSkipExtraColors(
    val brandRed: Color = BrandRed,
    val success: Color = SuccessGreen,
    val warning: Color = WarningAmber,
    val darkBackground: Color = DarkBackground,
    val darkSurface: Color = DarkSurface,
    val darkBorder: Color = DarkBorder,
    val onDark: Color = OnDark,
    val onDarkVariant: Color = OnDarkVariant,
)

private val LocalExtraColors = staticCompositionLocalOf { AutoSkipExtraColors() }
private val LocalSpacing = staticCompositionLocalOf { AutoSkipSpacing() }

/** Acceso a los tokens propios del tema. */
object AutoSkip {
    val extraColors: AutoSkipExtraColors
        @Composable @ReadOnlyComposable get() = LocalExtraColors.current
    val spacing: AutoSkipSpacing
        @Composable @ReadOnlyComposable get() = LocalSpacing.current
}

private val LightColors = lightColorScheme(
    primary = ActionBlue,
    onPrimary = Color.White,
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    outline = BorderSoft,
    outlineVariant = BorderSoft,
    error = BrandRed,
)

private val AutoSkipShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** Tema claro único; la pantalla de servicio activo usa [AutoSkipExtraColors] oscuros. */
@Composable
fun AutoSkipTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalExtraColors provides AutoSkipExtraColors(),
        LocalSpacing provides AutoSkipSpacing(),
    ) {
        MaterialTheme(
            colorScheme = LightColors,
            typography = Typography(),
            shapes = AutoSkipShapes,
            content = content,
        )
    }
}
