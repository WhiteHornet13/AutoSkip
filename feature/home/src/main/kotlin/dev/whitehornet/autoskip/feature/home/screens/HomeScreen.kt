package dev.whitehornet.autoskip.feature.home.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import dev.whitehornet.autoskip.core.ui.components.BrandHeader
import dev.whitehornet.autoskip.core.ui.components.SystemBarIcons
import dev.whitehornet.autoskip.core.ui.theme.AutoSkip
import dev.whitehornet.autoskip.core.ui.theme.AutoSkipTheme
import dev.whitehornet.autoskip.feature.home.HomeUiState
import dev.whitehornet.autoskip.feature.home.R
import dev.whitehornet.autoskip.feature.home.components.AutoSkipSwitchCard
import dev.whitehornet.autoskip.feature.home.components.ConfigurationCard
import dev.whitehornet.autoskip.feature.home.components.PrivacyCard
import dev.whitehornet.autoskip.feature.home.components.ServiceStatusCard
import dev.whitehornet.autoskip.feature.home.components.SkippedAdsCounterCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onToggle: (Boolean) -> Unit,
    onActivateService: () -> Unit,
    onShowActiveState: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SystemBarIcons(darkIcons = true)
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.home_top_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                actions = {
                    IconButton(onClick = onOpenAccessibilitySettings) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.home_settings_cd),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AutoSkip.spacing.md, vertical = AutoSkip.spacing.sm),
            verticalArrangement = Arrangement.spacedBy(AutoSkip.spacing.md),
        ) {
            BrandHeader()
            ServiceStatusCard(
                status = state.status,
                onActivateService = onActivateService,
                onShowDetails = onShowActiveState,
            )
            AutoSkipSwitchCard(checked = state.isSwitchChecked, onCheckedChange = onToggle)
            ConfigurationCard(
                isYouTubeInstalled = state.isYouTubeInstalled,
                isServiceEnabled = state.isServiceEnabledInSystem,
            )
            SkippedAdsCounterCard(
                sessionSkipped = state.sessionSkipped,
                totalSkipped = state.totalSkipped,
            )
            PrivacyCard()
        }
    }
}

private val previewReady = HomeUiState(
    isServiceEnabledInSystem = true,
    isYouTubeInstalled = true,
    sessionSkipped = 3,
    totalSkipped = 42,
)

@Preview(name = "Inicio · listo", showBackground = true, heightDp = 900)
@Composable
private fun HomeReadyPreview() {
    AutoSkipTheme { HomeScreen(previewReady, {}, {}, {}, {}) }
}

@Preview(name = "Inicio · sin permisos", showBackground = true, heightDp = 900)
@Composable
private fun HomeMissingPreview() {
    AutoSkipTheme {
        HomeScreen(HomeUiState(isYouTubeInstalled = true), {}, {}, {}, {})
    }
}

@Preview(name = "Inicio · en pausa", showBackground = true, heightDp = 900)
@Composable
private fun HomePausedPreview() {
    AutoSkipTheme {
        HomeScreen(previewReady.copy(isUserEnabled = false), {}, {}, {}, {})
    }
}
