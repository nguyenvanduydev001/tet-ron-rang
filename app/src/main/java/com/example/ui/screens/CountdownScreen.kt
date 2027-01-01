package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BlossomStyle
import com.example.model.CountdownState
import com.example.model.TetPhase
import com.example.model.TetYearInfo
import com.example.ui.components.FlipClockCard
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.components.TetBackground
import com.example.ui.components.ZodiacEmblem
import com.example.ui.effects.FallingBlossomsLayer
import com.example.ui.effects.FireworksLayer
import com.example.ui.effects.SwayingLanternsOverlay
import com.example.ui.effects.passiveFireworkTap
import com.example.ui.effects.rememberFireworksController
import com.example.ui.state.AppSettingsState
import com.example.ui.theme.FlipDigitCompactStyle
import com.example.ui.theme.FlipDigitStyle
import com.example.ui.theme.LacquerNight
import com.example.ui.theme.LocalTetAccentPalette
import com.example.ui.theme.SoftCream
import com.example.ui.theme.WarmIvory
import java.util.Locale

@Composable
fun CountdownScreen(
    state: CountdownState,
    settings: AppSettingsState,
    supportedYears: List<TetYearInfo>,
    onSelectYear: (Int) -> Unit,
    onResetToUpcomingTet: () -> Unit,
    onToggleEvePreview: () -> Unit,
    onToggleEffects: () -> Unit,
    onSelectBlossomStyle: (BlossomStyle) -> Unit,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTetAccentPalette.current
    val isEveOrHoliday = state.phase != TetPhase.COUNTDOWN
    val fireworksController = rememberFireworksController()

    TetBackground(
        isEveHighlight = isEveOrHoliday,
        modifier = modifier.passiveFireworkTap(
            enabled = settings.effectsEnabled,
            controller = fireworksController
        )
    ) {
        // Layer 1: Parallax falling peach/apricot blossoms behind foreground cards
        FallingBlossomsLayer(
            style = settings.blossomStyle,
            enabled = settings.effectsEnabled
        )

        // Layer 2: Multi-color tap fireworks with glowing tails
        FireworksLayer(
            controller = fireworksController,
            enabled = settings.effectsEnabled,
            autoCelebrate = isEveOrHoliday
        )

        // Layer 3: Swaying glowing red lanterns in top corners (non-blocking)
        SwayingLanternsOverlay(
            enabled = settings.effectsEnabled
        )

        // Layer 4: Minimal, crisp main content with proper safe area insets & vertical scroll
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            val isWide = maxWidth >= 600.dp
            val viewportHeight = maxHeight
            val horizontalPad = if (isWide) 36.dp else 22.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = horizontalPad)
                    .padding(top = 12.dp, bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = if (isWide) 760.dp else 460.dp)
                        .heightIn(min = (viewportHeight - 40.dp).coerceAtLeast(0.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Minimal top bar: Eve preview chip + Effects toggle + Settings icon
                    MinimalTopBar(
                        isEvePreviewEnabled = state.isEvePreviewEnabled,
                        effectsEnabled = settings.effectsEnabled,
                        onToggleEvePreview = onToggleEvePreview,
                        onToggleEffects = onToggleEffects,
                        onOpenSettings = onOpenSettings
                    )

                    // Focused center hero: Mascot + Title + Tet Date + Countdown Clock ONLY
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val info = state.targetInfo
                        val canChi = stringResource(info.canChiRes)
                        val zodiacName = stringResource(info.zodiacNameRes)
                        val dateDisplay = stringResource(info.displayDateRes)
                        val emblemCd = stringResource(R.string.cd_zodiac_emblem, zodiacName, info.year)

                        AnimatedContent(
                            targetState = info.animal,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "zodiacEmblemSwitch"
                        ) { animal ->
                            ZodiacEmblem(
                                animal = animal,
                                isEveHighlight = isEveOrHoliday,
                                effectsEnabled = settings.effectsEnabled,
                                contentDescription = emblemCd,
                                size = if (isWide) 136.dp else 160.dp
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = palette.primaryGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, palette.primaryGold.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = zodiacName,
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.highlightGold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = stringResource(R.string.tet_title_format, canChi, info.year),
                            style = if (isWide) MaterialTheme.typography.displayLarge else MaterialTheme.typography.displayMedium,
                            color = WarmIvory,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = stringResource(R.string.tet_date_subtitle, dateDisplay),
                            style = MaterialTheme.typography.bodyLarge,
                            color = SoftCream.copy(alpha = 0.94f),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(if (isWide) 24.dp else 28.dp))

                        AnimatedVisibility(
                            visible = isEveOrHoliday,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                EveCelebrationCard(state = state)
                                Spacer(modifier = Modifier.height(20.dp))
                            }
                        }

                        FlipClockGrid(
                            state = state,
                            useSingleRow = isWide
                        )
                    }

                    // Bottom safe breathing space (optional quiet tap hint when effects are on)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (settings.effectsEnabled) {
                            Text(
                                text = stringResource(R.string.tap_fireworks_hint),
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftCream.copy(alpha = 0.72f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        if (settings.isSettingsOpen) {
            SettingsBottomSheet(
                state = state,
                settings = settings,
                supportedYears = supportedYears,
                onSelectYear = onSelectYear,
                onResetToUpcomingTet = onResetToUpcomingTet,
                onToggleEffects = onToggleEffects,
                onSelectBlossomStyle = onSelectBlossomStyle,
                onToggleEvePreview = onToggleEvePreview,
                onDismiss = onCloseSettings
            )
        }
    }
}

@Composable
private fun MinimalTopBar(
    isEvePreviewEnabled: Boolean,
    effectsEnabled: Boolean,
    onToggleEvePreview: () -> Unit,
    onToggleEffects: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val palette = LocalTetAccentPalette.current
    val toggleEveCd = stringResource(R.string.cd_toggle_eve_preview)
    val toggleEffectsCd = stringResource(R.string.cd_toggle_effects)
    val openSettingsCd = stringResource(R.string.cd_open_settings)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Xem thử Giao thừa toggle chip
        Surface(
            onClick = onToggleEvePreview,
            shape = RoundedCornerShape(50),
            color = if (isEvePreviewEnabled) palette.primaryGold else Color(0x662C0509),
            border = BorderStroke(
                1.dp,
                if (isEvePreviewEnabled) palette.highlightGold else palette.primaryGold.copy(alpha = 0.55f)
            ),
            modifier = Modifier
                .testTag("eve_preview_button")
                .semantics { contentDescription = toggleEveCd }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (isEvePreviewEnabled) Icons.Rounded.Timer else Icons.Rounded.Celebration,
                    contentDescription = null,
                    tint = if (isEvePreviewEnabled) LacquerNight else palette.highlightGold,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(
                        if (isEvePreviewEnabled) R.string.eve_preview_stop
                        else R.string.eve_preview_start
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isEvePreviewEnabled) LacquerNight else WarmIvory,
                    maxLines = 1
                )
            }
        }

        // Right: Effects on/off toggle & Settings buttons (48dp touch targets)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (effectsEnabled) palette.primaryGold.copy(alpha = 0.22f) else Color(0x662C0509),
                border = BorderStroke(
                    1.dp,
                    if (effectsEnabled) palette.highlightGold.copy(alpha = 0.72f) else palette.primaryGold.copy(alpha = 0.3f)
                )
            ) {
                IconButton(
                    onClick = onToggleEffects,
                    modifier = Modifier
                        .testTag("effects_toggle_button")
                        .semantics { contentDescription = toggleEffectsCd }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = if (effectsEnabled) palette.highlightGold else SoftCream.copy(alpha = 0.55f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = Color(0x662C0509),
                border = BorderStroke(1.dp, palette.primaryGold.copy(alpha = 0.48f))
            ) {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .testTag("open_settings_button")
                        .semantics { contentDescription = openSettingsCd }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = WarmIvory,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FlipClockGrid(
    state: CountdownState,
    useSingleRow: Boolean
) {
    val daysText = if (state.days >= 100) {
        String.format(Locale.ROOT, "%03d", state.days)
    } else {
        String.format(Locale.ROOT, "%02d", state.days)
    }
    val hoursText = String.format(Locale.ROOT, "%02d", state.hours)
    val minutesText = String.format(Locale.ROOT, "%02d", state.minutes)
    val secondsText = String.format(Locale.ROOT, "%02d", state.seconds)

    val daysLabel = stringResource(R.string.unit_days)
    val hoursLabel = stringResource(R.string.unit_hours)
    val minutesLabel = stringResource(R.string.unit_minutes)
    val secondsLabel = stringResource(R.string.unit_seconds)

    val cardHeight: Dp = if (useSingleRow) 108.dp else 104.dp
    val digitStyle = if (useSingleRow) FlipDigitCompactStyle else FlipDigitStyle

    if (useSingleRow) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            FlipClockCard(
                valueText = daysText,
                unitLabel = daysLabel,
                contentDescription = stringResource(R.string.cd_flip_digit, daysLabel, daysText),
                digitStyle = digitStyle,
                cardHeight = cardHeight,
                modifier = Modifier.weight(1f).testTag("flip_days")
            )
            FlipClockCard(
                valueText = hoursText,
                unitLabel = hoursLabel,
                contentDescription = stringResource(R.string.cd_flip_digit, hoursLabel, hoursText),
                digitStyle = digitStyle,
                cardHeight = cardHeight,
                modifier = Modifier.weight(1f).testTag("flip_hours")
            )
            FlipClockCard(
                valueText = minutesText,
                unitLabel = minutesLabel,
                contentDescription = stringResource(R.string.cd_flip_digit, minutesLabel, minutesText),
                digitStyle = digitStyle,
                cardHeight = cardHeight,
                modifier = Modifier.weight(1f).testTag("flip_minutes")
            )
            FlipClockCard(
                valueText = secondsText,
                unitLabel = secondsLabel,
                contentDescription = stringResource(R.string.cd_flip_digit, secondsLabel, secondsText),
                digitStyle = digitStyle,
                cardHeight = cardHeight,
                modifier = Modifier.weight(1f).testTag("flip_seconds")
            )
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FlipClockCard(
                    valueText = daysText,
                    unitLabel = daysLabel,
                    contentDescription = stringResource(R.string.cd_flip_digit, daysLabel, daysText),
                    digitStyle = digitStyle,
                    cardHeight = cardHeight,
                    modifier = Modifier.weight(1f).testTag("flip_days")
                )
                FlipClockCard(
                    valueText = hoursText,
                    unitLabel = hoursLabel,
                    contentDescription = stringResource(R.string.cd_flip_digit, hoursLabel, hoursText),
                    digitStyle = digitStyle,
                    cardHeight = cardHeight,
                    modifier = Modifier.weight(1f).testTag("flip_hours")
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FlipClockCard(
                    valueText = minutesText,
                    unitLabel = minutesLabel,
                    contentDescription = stringResource(R.string.cd_flip_digit, minutesLabel, minutesText),
                    digitStyle = digitStyle,
                    cardHeight = cardHeight,
                    modifier = Modifier.weight(1f).testTag("flip_minutes")
                )
                FlipClockCard(
                    valueText = secondsText,
                    unitLabel = secondsLabel,
                    contentDescription = stringResource(R.string.cd_flip_digit, secondsLabel, secondsText),
                    digitStyle = digitStyle,
                    cardHeight = cardHeight,
                    modifier = Modifier.weight(1f).testTag("flip_seconds")
                )
            }
        }
    }
}

@Composable
private fun EveCelebrationCard(state: CountdownState) {
    val palette = LocalTetAccentPalette.current
    val canChi = stringResource(state.targetInfo.canChiRes)
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("eve_celebration_banner")
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        palette.primaryGold.copy(alpha = 0.28f),
                        Color(0x995A0A14),
                        palette.secondaryAccent.copy(alpha = 0.24f)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.horizontalGradient(
                    listOf(palette.highlightGold, palette.primaryGold, palette.highlightGold)
                ),
                shape = shape
            )
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.happy_new_year),
                style = MaterialTheme.typography.headlineSmall,
                color = palette.highlightGold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            val subtitleText = if (state.phase == TetPhase.TET_HOLIDAY && state.holidayDayNumber > 1) {
                stringResource(R.string.holiday_day_format, state.holidayDayNumber, canChi)
            } else {
                stringResource(R.string.happy_new_year_sub, canChi, state.targetInfo.year)
            }
            Text(
                text = subtitleText,
                style = MaterialTheme.typography.titleSmall,
                color = WarmIvory,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(state.targetInfo.wishRes),
                style = MaterialTheme.typography.bodyMedium,
                color = SoftCream,
                textAlign = TextAlign.Center
            )
        }
    }
}
