package dev.whitehornet.autoskip.feature.home.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.whitehornet.autoskip.core.ui.components.AutoSkipCard
import dev.whitehornet.autoskip.core.ui.components.StatusIcon
import dev.whitehornet.autoskip.core.ui.components.SystemBarIcons
import dev.whitehornet.autoskip.core.ui.theme.AutoSkip
import dev.whitehornet.autoskip.core.ui.theme.AutoSkipTheme
import dev.whitehornet.autoskip.feature.home.R

/**
 * Estado «servicio activo» en tema oscuro. Es un panel de la app (no un overlay sobre YouTube).
 * El llamador solo debe mostrarla cuando el servicio está realmente listo.
 */
@Composable
fun ActiveServiceScreen(
    onDeactivate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SystemBarIcons(darkIcons = false)
    val extra = AutoSkip.extraColors
    Scaffold(
        modifier = modifier,
        containerColor = extra.darkBackground,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(AutoSkip.spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(1f))
            StatusIcon(
                icon = Icons.Rounded.Check,
                containerColor = extra.success,
                contentColor = Color.White,
                contentDescription = null,
                size = 128.dp,
            )
            Spacer(Modifier.height(AutoSkip.spacing.lg))
            Text(
                text = stringResource(R.string.active_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = extra.onDark,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.active_body),
                style = MaterialTheme.typography.bodyLarge,
                color = extra.onDarkVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = AutoSkip.spacing.sm),
            )
            Spacer(Modifier.height(AutoSkip.spacing.lg))
            AutoSkipCard(
                containerColor = extra.darkSurface,
                borderColor = extra.darkBorder,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AutoSkip.spacing.md),
                ) {
                    StatusIcon(
                        icon = Icons.Rounded.Info,
                        containerColor = extra.darkBorder,
                        contentColor = extra.onDark,
                        contentDescription = null,
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.active_info_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = extra.onDark,
                        )
                        Text(
                            text = stringResource(R.string.active_info_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.onDarkVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            OutlinedButton(
                onClick = onDeactivate,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = AutoSkip.spacing.buttonHeight),
                shape = MaterialTheme.shapes.extraLarge,
                border = BorderStroke(1.5.dp, extra.onDark),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = extra.onDark),
            ) {
                Text(
                    text = stringResource(R.string.active_deactivate),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun ActivePreview() {
    AutoSkipTheme { ActiveServiceScreen(onDeactivate = {}) }
}
