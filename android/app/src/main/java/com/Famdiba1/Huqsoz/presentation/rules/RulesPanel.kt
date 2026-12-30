package com.Famdiba1.Huqsoz.presentation.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.Famdiba1.Huqsoz.R
import com.Famdiba1.Huqsoz.core.theme.Copper
import com.Famdiba1.Huqsoz.core.theme.CopperDark
import com.Famdiba1.Huqsoz.core.theme.TextMuted
import com.Famdiba1.Huqsoz.core.theme.TextSecondary
import com.Famdiba1.Huqsoz.core.ui.FlavourLegend
import com.Famdiba1.Huqsoz.core.ui.GlassPanel
import com.Famdiba1.Huqsoz.core.ui.LightBackdrop
import com.Famdiba1.Huqsoz.core.ui.ScreenHeader
import com.Famdiba1.Huqsoz.domain.model.Flavour

private data class RuleBlock(val iconRes: Int, val titleRes: Int, val bodyRes: Int)

private val ruleBlocks = listOf(
    RuleBlock(R.drawable.ic_rules, R.string.rules_plan_title, R.string.rules_plan_body),
    RuleBlock(R.drawable.ic_moves, R.string.rules_valve_title, R.string.rules_valve_body),
    RuleBlock(
        R.drawable.ic_close,
        R.string.rules_contamination_title,
        R.string.rules_contamination_body
    ),
    RuleBlock(R.drawable.ic_chapters, R.string.rules_conveyor_title, R.string.rules_conveyor_body),
    RuleBlock(R.drawable.ic_stats, R.string.rules_pressure_title, R.string.rules_pressure_body),
    RuleBlock(R.drawable.ic_purge, R.string.rules_purge_title, R.string.rules_purge_body),
    RuleBlock(R.drawable.ic_check, R.string.rules_recipe_title, R.string.rules_recipe_body),
    RuleBlock(R.drawable.ic_star, R.string.rules_stars_title, R.string.rules_stars_body)
)

@Composable
fun RulesPanel(
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    LightBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.rules_title),
                onMenu = onMenu
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
            ) {
                item {
                    GlassPanel(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.rules_legend),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FlavourLegend(
                            flavours = listOf(
                                Flavour.RASPBERRY,
                                Flavour.PISTACHIO,
                                Flavour.VANILLA
                            )
                        )
                    }
                }
                items(ruleBlocks) { block ->
                    GlassPanel(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(block.iconRes),
                                contentDescription = null,
                                tint = Copper,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(block.titleRes),
                                style = MaterialTheme.typography.titleMedium,
                                color = CopperDark
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(block.bodyRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                item {
                    Text(
                        text = stringResource(R.string.menu_disclaimer),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }
}
