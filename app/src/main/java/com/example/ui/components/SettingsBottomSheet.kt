package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BlossomStyle
import com.example.model.CountdownState
import com.example.model.TetYearInfo
import com.example.ui.state.AppSettingsState
import com.example.ui.theme.LacquerDeep
import com.example.ui.theme.LacquerNight
import com.example.ui.theme.LocalTetAccentPalette
import com.example.ui.theme.SoftCream
import com.example.ui.theme.WarmIvory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    state: CountdownState,
    settings: AppSettingsState,
    supportedYears: List<TetYearInfo>,
    onSelectYear: (Int) -> Unit,
    onResetToUpcomingTet: () -> Unit,
    onToggleEffects: () -> Unit,
    onSelectBlossomStyle: (BlossomStyle) -> Unit,
    onToggleEvePreview: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalTetAccentPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF33060B),
        contentColor = WarmIvory,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
                color = palette.highlightGold
            )

            // Zodiac Year Selection (moved cleanly out of the Home screen)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.settings_zodiac_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = WarmIvory
                    )
                    if (state.isPreviewingYear) {
                        val resetCd = stringResource(R.string.cd_reset_next_tet)
                        Surface(
                            onClick = onResetToUpcomingTet,
                            shape = RoundedCornerShape(50),
                            color = palette.primaryGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, palette.primaryGold.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .testTag("reset_next_tet_button")
                                .semantics { contentDescription = resetCd }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = palette.highlightGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.back_to_next_tet),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.highlightGold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // 2x2 grid so every chip has comfortable touch targets and zero cutoff
                supportedYears.chunked(2).forEach { rowYears ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowYears.forEach { info ->
                            val isSelected = info.year == state.targetInfo.year
                            val shortZodiac = stringResource(info.zodiacShortRes)
                            val chipLabel = stringResource(R.string.year_chip_format, info.year, shortZodiac)
                            val cd = stringResource(R.string.cd_select_tet_year, info.year, shortZodiac)
                            Surface(
                                onClick = { onSelectYear(info.year) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) palette.primaryGold else Color(0x4D5B0F18),
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) palette.highlightGold else palette.primaryGold.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tet_year_chip_${info.year}")
                                    .semantics { contentDescription = cd }
                            ) {
                                Text(
                                    text = chipLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) LacquerNight else WarmIvory,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = palette.primaryGold.copy(alpha = 0.18f))

            // Festive Effects Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = palette.primaryGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.settings_effects_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmIvory
                        )
                        Text(
                            text = stringResource(R.string.settings_effects_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftCream.copy(alpha = 0.78f)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Switch(
                    checked = settings.effectsEnabled,
                    onCheckedChange = { onToggleEffects() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = LacquerNight,
                        checkedTrackColor = palette.primaryGold,
                        uncheckedThumbColor = SoftCream,
                        uncheckedTrackColor = LacquerDeep
                    ),
                    modifier = Modifier.testTag("settings_effects_switch")
                )
            }

            // Blossom Style selector (Peach North / Apricot South / Both)
            if (settings.effectsEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.settings_blossom_style),
                        style = MaterialTheme.typography.titleSmall,
                        color = SoftCream
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val options = listOf(
                            BlossomStyle.PEACH to R.string.blossom_peach,
                            BlossomStyle.APRICOT to R.string.blossom_apricot,
                            BlossomStyle.BOTH to R.string.blossom_both
                        )
                        options.forEach { (style, labelRes) ->
                            val selected = settings.blossomStyle == style
                            val label = stringResource(labelRes)
                            val cd = stringResource(R.string.cd_blossom_style, label)
                            Surface(
                                onClick = { onSelectBlossomStyle(style) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) palette.primaryGold else Color(0x4D5B0F18),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) palette.highlightGold else palette.primaryGold.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("blossom_style_${style.name.lowercase()}")
                                    .semantics { contentDescription = cd }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) LacquerNight else WarmIvory,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = palette.primaryGold.copy(alpha = 0.18f))

            // New Year's Eve Preview toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Celebration,
                        contentDescription = null,
                        tint = palette.primaryGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.settings_eve_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmIvory
                        )
                        Text(
                            text = stringResource(R.string.settings_eve_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftCream.copy(alpha = 0.78f)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Switch(
                    checked = state.isEvePreviewEnabled,
                    onCheckedChange = { onToggleEvePreview() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = LacquerNight,
                        checkedTrackColor = palette.primaryGold,
                        uncheckedThumbColor = SoftCream,
                        uncheckedTrackColor = LacquerDeep
                    ),
                    modifier = Modifier.testTag("settings_eve_switch")
                )
            }

            // Quiet timezone / auto-switch details kept neatly inside Settings
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.settings_timezone_info),
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftCream.copy(alpha = 0.72f)
                )
                state.nextAfterTargetInfo?.let { nextInfo ->
                    val nextDate = stringResource(nextInfo.displayDateRes)
                    Text(
                        text = stringResource(R.string.settings_auto_switch_info, nextInfo.year, nextDate),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.highlightGold.copy(alpha = 0.75f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primaryGold,
                    contentColor = LacquerNight
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("settings_close_button")
            ) {
                Text(
                    text = stringResource(R.string.settings_close),
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}
