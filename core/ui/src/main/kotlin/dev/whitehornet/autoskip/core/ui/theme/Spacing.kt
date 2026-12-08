package dev.whitehornet.autoskip.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Espaciados en múltiplos de 8 dp. */
@Immutable
data class AutoSkipSpacing(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp,
    val xl: Dp = 32.dp,
    val buttonHeight: Dp = 52.dp,
    val minTouchTarget: Dp = 48.dp,
)
