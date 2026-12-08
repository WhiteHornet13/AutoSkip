package dev.whitehornet.autoskip.feature.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.whitehornet.autoskip.core.ui.components.AutoSkipCard
import dev.whitehornet.autoskip.core.ui.components.PrimaryButton
import dev.whitehornet.autoskip.core.ui.components.StatusIcon
import dev.whitehornet.autoskip.core.ui.theme.AutoSkip
import dev.whitehornet.autoskip.feature.home.R
import dev.whitehornet.autoskip.feature.home.ServiceStatus

/** Tarjeta de estado: el texto y el icono acompañan siempre al color. */
@Composable
fun ServiceStatusCard(
    status: ServiceStatus,
    onActivateService: () -> Unit,
    onShowDetails: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = AutoSkip.extraColors
    AutoSkipCard(modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AutoSkip.spacing.md),
        ) {
            when (status) {
                ServiceStatus.Ready -> StatusIcon(
                    icon = Icons.Rounded.Check,
                    containerColor = extra.success,
                    contentColor = Color.White,
                    contentDescription = stringResource(R.string.status_icon_ready_cd),
                )
                ServiceStatus.Paused -> StatusIcon(
                    icon = Icons.Rounded.Pause,
                    containerColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    contentColor = Color.White,
                    contentDescription = stringResource(R.string.status_icon_paused_cd),
                )
                ServiceStatus.PermissionMissing -> StatusIcon(
                    icon = Icons.Rounded.Warning,
                    containerColor = extra.warning,
                    contentColor = Color.White,
                    contentDescription = stringResource(R.string.status_icon_missing_cd),
                )
            }
            Column(Modifier.weight(1f)) {
                val (title, subtitle) = when (status) {
                    ServiceStatus.Ready ->
                        R.string.status_ready_title to R.string.status_ready_subtitle
                    ServiceStatus.Paused ->
                        R.string.status_paused_title to R.string.status_paused_subtitle
                    ServiceStatus.PermissionMissing ->
                        R.string.status_missing_title to R.string.status_missing_subtitle
                }
                Text(
                    text = stringResource(title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        when (status) {
            ServiceStatus.PermissionMissing -> {
                Spacer(Modifier.height(AutoSkip.spacing.md))
                PrimaryButton(text = stringResource(R.string.status_activate), onClick = onActivateService)
            }
            ServiceStatus.Ready -> TextButton(onClick = onShowDetails) {
                Text(stringResource(R.string.status_details))
            }
            ServiceStatus.Paused -> Unit
        }
    }
}

/** Interruptor grande. Refleja el estado real; toda la fila es el área táctil. */
@Composable
fun AutoSkipSwitchCard(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    AutoSkipCard(modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = AutoSkip.spacing.minTouchTarget)
                .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.switch_label),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(if (checked) R.string.switch_on else R.string.switch_off),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = null,
                modifier = Modifier
                    .padding(end = AutoSkip.spacing.sm)
                    .scale(1.25f),
                colors = SwitchDefaults.colors(
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    checkedThumbColor = Color.White,
                ),
            )
        }
    }
}

/** Fila «Aplicación objetivo». */
@Composable
fun TargetAppStatusCard(isInstalled: Boolean, modifier: Modifier = Modifier) {
    val extra = AutoSkip.extraColors
    StatusRow(
        label = stringResource(R.string.target_label),
        value = stringResource(if (isInstalled) R.string.target_value else R.string.target_not_installed),
        leading = {
            Icon(
                imageVector = Icons.Rounded.SmartDisplay,
                contentDescription = null,
                tint = extra.brandRed,
                modifier = Modifier.size(28.dp),
            )
        },
        ok = isInstalled,
        okDescription = stringResource(R.string.target_ok_cd),
        problemDescription = stringResource(R.string.target_missing_cd),
        modifier = modifier,
    )
}

/** Fila «Permisos»: estado real del servicio de accesibilidad. */
@Composable
fun PermissionStatusCard(isGranted: Boolean, modifier: Modifier = Modifier) {
    StatusRow(
        label = stringResource(R.string.permissions_label),
        value = stringResource(if (isGranted) R.string.permissions_granted else R.string.permissions_missing),
        leading = {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
            )
        },
        ok = isGranted,
        okDescription = stringResource(R.string.status_icon_ready_cd),
        problemDescription = stringResource(R.string.status_icon_missing_cd),
        modifier = modifier,
    )
}

/** Tarjeta que agrupa las filas de configuración. */
@Composable
fun ConfigurationCard(
    isYouTubeInstalled: Boolean,
    isServiceEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    AutoSkipCard(modifier) {
        TargetAppStatusCard(isInstalled = isYouTubeInstalled)
        HorizontalDivider(
            modifier = Modifier.padding(vertical = AutoSkip.spacing.sm),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
        PermissionStatusCard(isGranted = isServiceEnabled)
    }
}

@Composable
private fun StatusRow(
    label: String,
    value: String,
    leading: @Composable () -> Unit,
    ok: Boolean,
    okDescription: String,
    problemDescription: String,
    modifier: Modifier = Modifier,
) {
    val extra = AutoSkip.extraColors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AutoSkip.spacing.minTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AutoSkip.spacing.md),
    ) {
        leading()
        Column(Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Icon(
            imageVector = if (ok) Icons.Rounded.Check else Icons.Rounded.Warning,
            contentDescription = if (ok) okDescription else problemDescription,
            tint = if (ok) extra.success else extra.warning,
            modifier = Modifier.size(24.dp),
        )
    }
}

/** Contador local de anuncios saltados. */
@Composable
fun SkippedAdsCounterCard(
    sessionSkipped: Int,
    totalSkipped: Long,
    modifier: Modifier = Modifier,
) {
    AutoSkipCard(modifier) {
        Text(
            text = stringResource(R.string.counter_label),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = sessionSkipped.toString(),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(R.string.counter_caption),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(AutoSkip.spacing.sm))
        Text(
            text = stringResource(R.string.counter_total, totalSkipped),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Mensaje de privacidad. */
@Composable
fun PrivacyCard(modifier: Modifier = Modifier) {
    AutoSkipCard(modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AutoSkip.spacing.md),
        ) {
            StatusIcon(
                icon = Icons.Rounded.Lock,
                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                contentColor = MaterialTheme.colorScheme.primary,
                contentDescription = null,
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.privacy_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.privacy_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
