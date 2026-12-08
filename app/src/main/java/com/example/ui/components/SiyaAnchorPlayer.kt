package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.util.AnchorVoiceLanguage
import com.example.util.AnchorVoiceStyle
import com.example.util.VoiceState
import com.example.util.bi
import kotlin.math.roundToInt

private val SPEED_OPTIONS = listOf(0.75f, 0.9f, 1.0f, 1.15f, 1.3f, 1.5f)
private val ARTICLE_STYLE_OPTIONS = listOf(
    AnchorVoiceStyle.BREAKING,
    AnchorVoiceStyle.NORMAL,
    AnchorVoiceStyle.SPORTS,
    AnchorVoiceStyle.BUSINESS,
    AnchorVoiceStyle.EDUCATION,
)

@Composable
fun SiyaAnchorAvatar(
    isSpeaking: Boolean,
    size: Dp = 52.dp,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "siya_pulse")
    val ringAlpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ring_alpha",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size + 6.dp)
            .clip(CircleShape)
            .border(
                width = if (isSpeaking) 2.5.dp else 1.dp,
                color = if (isSpeaking) {
                    MaterialTheme.colorScheme.primary.copy(alpha = ringAlpha)
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                shape = CircleShape,
            )
            .padding(3.dp),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_siya_anchor_1796735545794),
            contentDescription = "Siya, AI Virtual News Anchor",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape),
        )
    }
}

@Composable
fun SiyaWaveformBars(
    isSpeaking: Boolean,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "siya_wave")
    val heights = listOf(0, 140, 280, 90).mapIndexed { index, delayMs ->
        transition.animateFloat(
            initialValue = 0.25f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 480 + index * 70, delayMillis = delayMs),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "bar_$index",
        )
    }

    Row(
        modifier = modifier.height(16.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        heights.forEach { anim ->
            val fraction = if (isSpeaking) anim.value else 0.28f
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height((16 * fraction).dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        if (isSpeaking) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                    )
            )
        }
    }
}

@Composable
fun SiyaListenCard(
    articleId: String,
    recommendedStyle: AnchorVoiceStyle,
    uiLanguage: AppLanguage,
    voiceState: VoiceState,
    onPlayArticle: (AnchorVoiceLanguage, AnchorVoiceStyle) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit,
    onReplay: () -> Unit,
    onLanguageModeChange: (AnchorVoiceLanguage) -> Unit,
    onStyleChange: (AnchorVoiceStyle) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isThisSession = voiceState.sessionId == articleId && !voiceState.isBulletin
    val isSpeakingThis = isThisSession && voiceState.isSpeaking
    val isPausedThis = isThisSession && voiceState.isPaused

    var selectedLang by remember(voiceState.languageMode) { mutableStateOf(voiceState.languageMode) }
    var selectedStyle by remember(articleId) { mutableStateOf(recommendedStyle) }
    var showStudioControls by remember(isThisSession) { mutableStateOf(isThisSession) }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(
            width = if (isSpeakingThis) 1.5.dp else 1.dp,
            color = if (isSpeakingThis) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("siya_listen_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Header row: Avatar + Identity + Live Badge + Expand toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SiyaAnchorAvatar(isSpeaking = isSpeakingThis, size = 50.dp)

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = bi(uiLanguage, "SIYA", "सिया"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = bi(uiLanguage, "AI VIRTUAL ANCHOR", "AI वर्चुअल एंकर"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                        if (isSpeakingThis) {
                            SiyaWaveformBars(isSpeaking = true)
                        }
                    }
                    Text(
                        text = "${selectedStyle.label(uiLanguage)} • ${selectedStyle.toneHint(uiLanguage)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                IconButton(
                    onClick = { showStudioControls = !showStudioControls },
                    modifier = Modifier.testTag("siya_toggle_controls_btn"),
                ) {
                    Icon(
                        imageVector = if (showStudioControls) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = bi(uiLanguage, "Voice settings", "वॉइस सेटिंग्स"),
                    )
                }
            }

            // Primary Action Row: Listen to News OR Play/Pause/Replay/Stop transport
            if (!isSpeakingThis && !isPausedThis) {
                Button(
                    onClick = {
                        showStudioControls = true
                        onPlayArticle(selectedLang, selectedStyle)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedStyle == AnchorVoiceStyle.BREAKING) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.secondary
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("siya_listen_to_news_btn"),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = bi(uiLanguage, "Listen to News Summary with Siya", "सिया के साथ समाचार सारांश सुनें"),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            } else {
                // Active playback transport bar + progress
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (voiceState.currentSegmentText.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "“${voiceState.currentSegmentText}”",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { voiceState.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (isPausedThis) {
                                bi(uiLanguage, "Paused", "रुका हुआ")
                            } else {
                                "${bi(uiLanguage, "On Air", "प्रसारित")} • ${voiceState.detectedOrActiveLanguage.labelNative}"
                            } + " (${(voiceState.currentSegmentIndex + 1).coerceAtMost(voiceState.totalSegments)}/${voiceState.totalSegments})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            FilledTonalIconButton(
                                onClick = onReplay,
                                modifier = Modifier.testTag("siya_replay_btn"),
                            ) {
                                Icon(Icons.Filled.Replay, contentDescription = bi(uiLanguage, "Replay", "दोबारा सुनें"))
                            }
                            FilledIconButton(
                                onClick = { if (isSpeakingThis) onPause() else onResume() },
                                modifier = Modifier.testTag("siya_play_pause_btn"),
                            ) {
                                Icon(
                                    imageVector = if (isSpeakingThis) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (isSpeakingThis) bi(uiLanguage, "Pause", "रोकें") else bi(uiLanguage, "Resume", "जारी रखें"),
                                )
                            }
                            FilledTonalIconButton(
                                onClick = onStop,
                                modifier = Modifier.testTag("siya_stop_btn"),
                            ) {
                                Icon(Icons.Filled.Stop, contentDescription = bi(uiLanguage, "Stop", "बंद करें"))
                            }
                        }
                    }
                }
            }

            if (!voiceState.statusMessage.isNullOrBlank()) {
                Text(
                    text = voiceState.statusMessage,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            // Expandable Studio Controls: Language, Style, Speed, Volume
            AnimatedVisibility(visible = showStudioControls) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Language selection
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = bi(uiLanguage, "Voice Language", "आवाज़ की भाषा"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(AnchorVoiceLanguage.entries) { mode ->
                                FilterChip(
                                    selected = selectedLang == mode,
                                    onClick = {
                                        selectedLang = mode
                                        onLanguageModeChange(mode)
                                        if (isSpeakingThis || isPausedThis) {
                                            onPlayArticle(mode, selectedStyle)
                                        }
                                    },
                                    label = { Text(mode.label(uiLanguage)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                                    ),
                                    modifier = Modifier.testTag("siya_lang_${mode.name.lowercase()}"),
                                )
                            }
                        }
                    }

                    // Delivery style selection
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = bi(uiLanguage, "Presenter Style", "प्रस्तुति शैली"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ARTICLE_STYLE_OPTIONS) { styleOption ->
                                FilterChip(
                                    selected = selectedStyle == styleOption,
                                    onClick = {
                                        selectedStyle = styleOption
                                        onStyleChange(styleOption)
                                    },
                                    label = { Text(styleOption.label(uiLanguage)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    modifier = Modifier.testTag("siya_style_${styleOption.name.lowercase()}"),
                                )
                            }
                        }
                    }

                    // Speed control
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${bi(uiLanguage, "Speed", "गति")}: ${"%.2g".format(voiceState.speed)}x",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(SPEED_OPTIONS) { spd ->
                                FilterChip(
                                    selected = kotlin.math.abs(voiceState.speed - spd) < 0.03f,
                                    onClick = { onSpeedChange(spd) },
                                    label = { Text("${spd}x") },
                                    modifier = Modifier.testTag("siya_speed_${(spd * 100).roundToInt()}"),
                                )
                            }
                        }
                    }

                    // Voice Volume slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        IconButton(
                            onClick = { onVolumeChange(if (voiceState.volume > 0.05f) 0f else 0.95f) },
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(
                                imageVector = if (voiceState.volume <= 0.05f) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                                contentDescription = bi(uiLanguage, "Toggle mute", "म्यूट टॉगल"),
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Slider(
                            value = voiceState.volume,
                            onValueChange = onVolumeChange,
                            valueRange = 0f..1f,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("siya_volume_slider"),
                        )
                        Text(
                            text = "${(voiceState.volume * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    // Active neural voice + disclosure
                    Text(
                        text = bi(
                            uiLanguage,
                            "AI-generated virtual presenter (original persona). Reads verified AI summaries only. Voices: ${voiceState.selectedHindiVoiceLabel} | ${voiceState.selectedEnglishVoiceLabel}.",
                            "AI-जनित वर्चुअल न्यूज़ एंकर (मौलिक पात्र)। केवल सत्यापित सारांश पढ़ती है। वॉइस: ${voiceState.selectedHindiVoiceLabel} | ${voiceState.selectedEnglishVoiceLabel}।"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun SiyaBulletinStudioCard(
    uiLanguage: AppLanguage,
    voiceState: VoiceState,
    hasArticles: Boolean,
    onPlayBulletin: (AnchorVoiceLanguage) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onReplay: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isBulletinActive = voiceState.isBulletin && (voiceState.isSpeaking || voiceState.isPaused)
    var selectedLang by remember(voiceState.languageMode) { mutableStateOf(voiceState.languageMode) }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("siya_bulletin_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SiyaAnchorAvatar(isSpeaking = voiceState.isBulletin && voiceState.isSpeaking, size = 48.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = bi(uiLanguage, "SIYA • Daily News Bulletin", "सिया • दैनिक समाचार बुलेटिन"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                    Text(
                        text = bi(
                            uiLanguage,
                            "AI virtual anchor reads today's verified top headlines",
                            "AI वर्चुअल एंकर आज की प्रमुख सत्यापित सुर्खियाँ सुनाएँगी"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.82f),
                    )
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                items(AnchorVoiceLanguage.entries) { mode ->
                    FilterChip(
                        selected = selectedLang == mode,
                        onClick = {
                            selectedLang = mode
                            if (isBulletinActive) onPlayBulletin(mode)
                        },
                        label = { Text(mode.label(uiLanguage)) },
                    )
                }
            }

            if (!isBulletinActive) {
                Button(
                    onClick = { onPlayBulletin(selectedLang) },
                    enabled = hasArticles,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("siya_play_bulletin_btn"),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(bi(uiLanguage, "Play Daily Bulletin with Siya", "सिया के साथ दैनिक बुलेटिन चलाएँ"))
                }
            } else {
                LinearProgressIndicator(
                    progress = { voiceState.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = voiceState.activeTitle,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = onReplay) {
                            Icon(Icons.Filled.Replay, contentDescription = bi(uiLanguage, "Replay", "दोबारा सुनें"))
                        }
                        FilledIconButton(onClick = { if (voiceState.isSpeaking) onPause() else onResume() }) {
                            Icon(
                                imageVector = if (voiceState.isSpeaking) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (voiceState.isSpeaking) bi(uiLanguage, "Pause", "रोकें") else bi(uiLanguage, "Resume", "जारी रखें"),
                            )
                        }
                        IconButton(onClick = onStop) {
                            Icon(Icons.Filled.Stop, contentDescription = bi(uiLanguage, "Stop", "बंद करें"))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SiyaMiniPlayerBar(
    voiceState: VoiceState,
    uiLanguage: AppLanguage,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onReplay: () -> Unit,
    onStop: () -> Unit,
    onOpenActive: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onOpenActive,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 6.dp,
        shadowElevation = 4.dp,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("siya_mini_player_bar"),
    ) {
        Column {
            LinearProgressIndicator(
                progress = { voiceState.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp),
                color = MaterialTheme.colorScheme.primary,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SiyaAnchorAvatar(isSpeaking = voiceState.isSpeaking, size = 36.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (voiceState.isBulletin) {
                                bi(uiLanguage, "SIYA • Bulletin", "सिया • बुलेटिन")
                            } else {
                                "${bi(uiLanguage, "SIYA", "सिया")} • ${voiceState.voiceStyle.label(uiLanguage)}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        SiyaWaveformBars(isSpeaking = voiceState.isSpeaking)
                    }
                    Text(
                        text = voiceState.activeTitle.ifBlank { voiceState.currentSegmentText },
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onReplay,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(Icons.Filled.Replay, contentDescription = bi(uiLanguage, "Replay", "दोबारा सुनें"), modifier = Modifier.size(20.dp))
                }
                IconButton(
                    onClick = { if (voiceState.isSpeaking) onPause() else onResume() },
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("siya_mini_play_pause"),
                ) {
                    Icon(
                        imageVector = if (voiceState.isSpeaking) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (voiceState.isSpeaking) bi(uiLanguage, "Pause", "रोकें") else bi(uiLanguage, "Resume", "जारी रखें"),
                    )
                }
                IconButton(
                    onClick = onStop,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("siya_mini_stop"),
                ) {
                    Icon(Icons.Filled.Stop, contentDescription = bi(uiLanguage, "Stop", "बंद करें"), modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
