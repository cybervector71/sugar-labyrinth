package com.Famdiba1.Huqsoz.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Famdiba1.Huqsoz.R
import com.Famdiba1.Huqsoz.core.di.AppViewModelFactory
import com.Famdiba1.Huqsoz.core.theme.CopperDark
import com.Famdiba1.Huqsoz.core.theme.Pistachio
import com.Famdiba1.Huqsoz.core.theme.Raspberry
import com.Famdiba1.Huqsoz.core.theme.SurfaceChip
import com.Famdiba1.Huqsoz.core.theme.TextSecondary
import com.Famdiba1.Huqsoz.core.theme.Vanilla
import com.Famdiba1.Huqsoz.core.ui.GlassPanel
import com.Famdiba1.Huqsoz.core.ui.LightBackdrop
import com.Famdiba1.Huqsoz.core.ui.ScreenHeader
import com.Famdiba1.Huqsoz.core.ui.SecondaryButton
import com.Famdiba1.Huqsoz.presentation.dialog.ResetProgressDialog

@Composable
fun SettingsPanel(
    onMenu: () -> Unit,
    modifier: Modifier = Modifier,
    settingsViewModel: SettingsViewModel = viewModel(factory = AppViewModelFactory.factory)
) {
    val state by settingsViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        settingsViewModel.refresh()
    }
    LightBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.settings_title),
                onMenu = onMenu
            )
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OptionRow(
                    title = stringResource(R.string.setting_patterns),
                    description = stringResource(R.string.setting_patterns_desc),
                    checked = state.settings.colourblindPatterns,
                    onToggle = settingsViewModel::togglePatterns
                )
                OptionRow(
                    title = stringResource(R.string.setting_preview),
                    description = stringResource(R.string.setting_preview_desc),
                    checked = state.settings.dryRunPreview,
                    onToggle = settingsViewModel::togglePreview
                )
                OptionRow(
                    title = stringResource(R.string.setting_expert),
                    description = stringResource(R.string.setting_expert_desc),
                    checked = state.settings.expertBudget,
                    onToggle = settingsViewModel::toggleExpert
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            SecondaryButton(
                text = stringResource(R.string.reset_progress),
                onClick = settingsViewModel::askReset,
                accent = CopperDark,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
    if (state.confirmReset) {
        ResetProgressDialog(
            onConfirm = settingsViewModel::confirmReset,
            onDismiss = settingsViewModel::dismissReset
        )
    }
}

@Composable
private fun OptionRow(
    title: String,
    description: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val onLabel = stringResource(R.string.setting_on)
    val offLabel = stringResource(R.string.setting_off)
    GlassPanel(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = CopperDark
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Switch(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Vanilla,
                    checkedTrackColor = Pistachio,
                    uncheckedThumbColor = Vanilla,
                    uncheckedTrackColor = SurfaceChip,
                    uncheckedBorderColor = Raspberry
                ),
                modifier = Modifier
                    .size(width = 52.dp, height = 48.dp)
                    .semantics {
                        stateDescription = if (checked) onLabel else offLabel
                    }
            )
        }
    }
}
