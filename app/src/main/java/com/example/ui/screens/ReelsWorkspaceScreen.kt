package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.*
import com.example.ui.components.ReelRenderer
import com.example.viewmodel.QuranReelsViewModel
import com.example.viewmodel.WorkspaceUiState
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelsWorkspaceScreen(
    viewModel: QuranReelsViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    var activeTab by remember { mutableStateOf("surah") } // "surah", "reciter", "background", "edit", "ai"
    var showExportSelectionDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050505)),
        topBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars),
                color = Color(0xFF050505).copy(alpha = 0.95f),
                tonalElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Column: Editorial Headings following the Design HTML
                    Column {
                        Text(
                            text = "PREMIUM EXPERIENCE",
                            style = TextStyle(
                                color = Color(0xFFD4AF37).copy(alpha = 0.8f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 2.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Quran Reels AI",
                            style = TextStyle(
                                color = Color(0xFFD4AF37),
                                fontSize = 21.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        )
                    }

                    // Right segment with Export Button + Luxurious Islamic Diamond icon
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showExportSelectionDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD4AF37),
                                contentColor = Color(0xFF050505)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("workspace_export_trigger")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = "Export Reel",
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "EXPORT",
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            )
                        }

                        // Architectural rotated luxury diamond emblem in deep emerald green
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color(0xFF062C1F), CircleShape)
                                .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.3f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .rotate(45f)
                                    .border(1.5.dp, Color(0xFFD4AF37), RoundedCornerShape(1.dp))
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            // Elegant horizontal control menu (CapCut Deck)
            TabControlDeck(
                activeTab = activeTab,
                onTabSelected = { activeTab = it }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFF050505)),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Section 1: Active Interactive Video Preview (Top-Half)
            Box(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                val activeAyahs = state.selectedSurah.selectedAyahs.ifEmpty {
                    QuranData.generatePlaceholderAyahsFor(state.selectedSurah)
                }
                val activeAyah = activeAyahs.getOrNull(state.activeAyahIndex) ?: activeAyahs.first()

                // Reel Canvas player component
                ReelRenderer(
                    category = state.selectedBackground,
                    arabicText = activeAyah.textArabic,
                    englishText = activeAyah.textEnglish,
                    isPlaying = state.isPlaying,
                    vocalProgress = state.activeAyahProgress,
                    speedMultiplier = state.speedMultiplier,
                    fontStyle = state.selectedFontStyle,
                    subtitleStyle = state.selectedSubtitleStyle,
                    customGlowColor = state.customGlowColor,
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(9f / 16f)
                        .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                )

                // Render dynamic indicator when AI is generating in background
                if (state.isAiGenerating) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color.Black.copy(alpha = 0.75f))
                            .clip(RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFFD4AF37),
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "AI Composing Reel...",
                                style = TextStyle(
                                    color = Color(0xFFD4AF37),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Synthesizing Particles & Typography",
                                style = TextStyle(
                                    color = Color(0xFFABABB5),
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }
                }
            }

            // Timeline seekbar & Player Buttons (Tiny slice under video viewport)
            TimelinePlayerBar(
                isPlaying = state.isPlaying,
                onPlayPauseToggle = { viewModel.togglePlay() },
                currentTimeMs = state.playbackTimeMs,
                totalDurationMs = state.selectedSurah.selectedAyahs.ifEmpty {
                    QuranData.generatePlaceholderAyahsFor(state.selectedSurah)
                }.sumOf { it.audioDurationMs },
                onSeekFraction = { viewModel.seekToFraction(it) },
                activeSurahText = "${state.selectedSurah.number}. ${state.selectedSurah.nameEnglish}",
                activeReciter = state.selectedReciter.name
            )

            // Section 2: Workspace Selection Options Panel (Bottom-Half)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xFF111111), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .border(
                        width = 0.5.dp,
                        color = Color(0xFFD4AF37).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    )
            ) {
                when (activeTab) {
                    "surah" -> SurahSelectionPanel(
                        state = state,
                        onSurahSelected = { viewModel.selectSurah(it) },
                        onSearchChanged = { viewModel.updateSearchQuery(it) }
                    )
                    "reciter" -> ReciterSelectionPanel(
                        state = state,
                        onReciterSelected = { viewModel.selectReciter(it) }
                    )
                    "background" -> BackgroundSelectionPanel(
                        state = state,
                        onBackgroundSelected = { viewModel.selectBackground(it) }
                    )
                    "edit" -> VideoEditorPanel(
                        state = state,
                        onFontSelected = { viewModel.selectFontStyle(it) },
                        onSubtitleStyleSelected = { viewModel.selectSubtitleStyle(it) },
                        onSpeedSelected = { viewModel.setSpeed(it) },
                        onTrimDurationSelected = { viewModel.setTrimDuration(it) }
                    )
                    "ai" -> AiGeneratorPanel(
                        state = state,
                        onPromptChanged = { viewModel.setCustomPrompt(it) },
                        onGenerateClicked = { viewModel.generateAiVideoDesign(autoApply = true) }
                    )
                }
            }
        }
    }

    // Export formats picker overlay Dialog
    if (showExportSelectionDialog) {
        ExportSelectionDialog(
            isExporting = state.isExporting,
            progress = state.exportProgress,
            onDismiss = { showExportSelectionDialog = false },
            onConfirmExport = { format ->
                viewModel.startVideoExport(format)
            }
        )
    }

    // Export complete report card
    if (state.showExportCompleteDialog && state.lastExportedReel != null) {
        ExportSuccessDialog(
            reel = state.lastExportedReel!!,
            onDismiss = { viewModel.dismissExportCompleteDialog() }
        )
    }
}

/**
 * CapCut-grade Bottom Navigation icons deck
 */
@Composable
fun TabControlDeck(
    activeTab: String,
    onTabSelected: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .border(
                width = 0.5.dp,
                color = Color(0xFFD4AF37).copy(alpha = 0.15f),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            ),
        color = Color(0xFF050505),
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tabs = listOf(
                Triple("surah", "Surah", Icons.Filled.Book),
                Triple("reciter", "Reciter", Icons.Filled.RecordVoiceOver),
                Triple("background", "Backdrop", Icons.Filled.Wallpaper),
                Triple("edit", "Editor", Icons.Filled.Tune),
                Triple("ai", "AI Compose", Icons.Filled.AutoAwesome)
            )

            tabs.forEach { (id, label, icon) ->
                val isActive = activeTab == id
                val color = if (isActive) Color(0xFFD4AF37) else Color(0xFFABABB5)

                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onTabSelected(id) }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .testTag("deck_tab_${id}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = color,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = label,
                        style = TextStyle(
                            color = color,
                            fontSize = 11.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                        )
                    )
                }
            }
        }
    }
}

/**
 * Player timeline seek bar component with nice audio waves
 */
@Composable
fun TimelinePlayerBar(
    isPlaying: Boolean,
    onPlayPauseToggle: () -> Unit,
    currentTimeMs: Long,
    totalDurationMs: Long,
    onSeekFraction: (Float) -> Unit,
    activeSurahText: String,
    activeReciter: String
) {
    val progressFraction = if (totalDurationMs > 0) currentTimeMs.toFloat() / totalDurationMs.toFloat() else 0f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .background(Color(0xFF121215), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 12.dp)
    ) {
        // Active metadata row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.MusicNote,
                    contentDescription = null,
                    tint = Color(0xFFD4AF37),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = activeSurahText,
                    color = Color(0xFFF9F6F0),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 140.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "• $activeReciter",
                    color = Color(0xFFABABB5),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 120.dp)
                )
            }

            // Simple timestamp text
            val currentFormat = formatTime(currentTimeMs)
            val totalFormat = formatTime(totalDurationMs)
            Text(
                text = "$currentFormat / $totalFormat",
                color = Color(0xFFD4AF37),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Playback controllers and fine audio-waveform seekbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Play pause toggle with Ripple Feedbacks
            IconButton(
                onClick = onPlayPauseToggle,
                modifier = Modifier
                    .size(36.dp)
                    .background(Color(0xFFD4AF37), CircleShape)
                    .testTag("player_toggle_btn")
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color(0xFF070709),
                    modifier = Modifier.size(20.dp)
                )
            }

            // Styled luxury horizontal seek slider
            Slider(
                value = progressFraction,
                onValueChange = onSeekFraction,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFFD4AF37),
                    activeTrackColor = Color(0xFFD4AF37),
                    inactiveTrackColor = Color(0xFF25252E)
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("player_timeline_slider")
            )
        }
    }
}

private fun formatTime(millis: Long): String {
    val sec = (millis / 1000) % 60
    val min = (millis / 60000) % 60
    return String.format("%02d:%02d", min, sec)
}

/**
 * SELECTION PANEL: Surahs list
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahSelectionPanel(
    state: WorkspaceUiState,
    onSurahSelected: (com.example.model.Surah) -> Unit,
    onSearchChanged: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        // Elegant gold themed search box to isolate 114 Surahs
        OutlinedTextField(
            value = state.surahSearchQuery,
            onValueChange = onSearchChanged,
            placeholder = { Text("Search any of 114 Surahs...", color = Color(0xFFABABB5)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Color(0xFFD4AF37)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .testTag("surah_search_field"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF1C1C22),
                unfocusedContainerColor = Color(0xFF1C1C22),
                focusedBorderColor = Color(0xFFD4AF37),
                unfocusedBorderColor = Color(0xFF25252E),
                focusedTextColor = Color(0xFFF9F6F0),
                unfocusedTextColor = Color(0xFFF9F6F0)
            ),
            shape = RoundedCornerShape(12.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(state.surahs) { surah ->
                val isSelected = surah.number == state.selectedSurah.number
                val bgColor = if (isSelected) Color(0xFF083C24) else Color(0xFF1C1C22)
                val borderColor = if (isSelected) Color(0xFFD4AF37) else Color.Transparent

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(bgColor)
                        .border(1.dp, borderColor, RoundedCornerShape(8.dp))
                        .clickable { onSurahSelected(surah) }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("surah_item_${surah.number}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Golden circle marker
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(
                                    if (isSelected) Color(0xFFD4AF37) else Color(0xFF25252E),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = surah.number.toString(),
                                style = TextStyle(
                                    color = if (isSelected) Color(0xFF070709) else Color(0xFFD4AF37),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = surah.nameEnglish,
                                color = Color(0xFFF9F6F0),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = surah.classification,
                                    color = Color(0xFFABABB5),
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "• ${surah.totalAyahs} Verses",
                                    color = Color(0xFFC5A059),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    // Large clear Arabic typography icon display
                    Text(
                        text = surah.nameArabic,
                        color = if (isSelected) Color(0xFFD4AF37) else Color(0xFFABABB5),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

/**
 * SELECTION PANEL: Reciters Grid
 */
@Composable
fun ReciterSelectionPanel(
    state: WorkspaceUiState,
    onReciterSelected: (com.example.model.Reciter) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Text(
            text = "Select Reciter",
            color = Color(0xFFD4AF37),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(QuranData.reciters) { reciter ->
                val isSelected = reciter.id == state.selectedReciter.id
                val bgColor = if (isSelected) Color(0xFF0C3823) else Color(0xFF1C1C22)
                val borderColor = if (isSelected) Color(0xFFD4AF37) else Color.Transparent

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                        .clickable { onReciterSelected(reciter) }
                        .padding(12.dp)
                        .testTag("reciter_item_${reciter.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Profile dynamic avatar circular icon
                    val parsedColor = remember(reciter.avatarColor) {
                        try {
                            Color(android.graphics.Color.parseColor(reciter.avatarColor))
                        } catch (e: Exception) {
                            Color(0xFFD4AF37)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(parsedColor.copy(alpha = 0.2f), CircleShape)
                            .border(1.dp, parsedColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RecordVoiceOver,
                            contentDescription = null,
                            tint = parsedColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = reciter.name,
                            color = Color(0xFFF9F6F0),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${reciter.title} • ${reciter.vocalTone}",
                            color = Color(0xFFABABB5),
                            fontSize = 11.sp
                        )
                    }

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Selected",
                            tint = Color(0xFFD4AF37),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * SELECTION PANEL: Nature Backgrounds Grid Scrolling
 */
@Composable
fun BackgroundSelectionPanel(
    state: WorkspaceUiState,
    onBackgroundSelected: (BackgroundCategory) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Text(
            text = "Select Backdrop Scene",
            color = Color(0xFFD4AF37),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(BackgroundCategory.values()) { category ->
                val isSelected = category == state.selectedBackground
                val bgColor = if (isSelected) Color(0xFF0C3823) else Color(0xFF1C1C22)
                val borderColor = if (isSelected) Color(0xFFD4AF37) else Color.Transparent

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                        .clickable { onBackgroundSelected(category) }
                        .padding(12.dp)
                        .testTag("bg_item_${category.name}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Representative graphic indicators for categories
                    val sceneIcon = when (category) {
                        BackgroundCategory.MOUNTAINS -> Icons.Filled.Terrain
                        BackgroundCategory.WATERFALLS -> Icons.Filled.Water
                        BackgroundCategory.OCEAN -> Icons.Filled.Waves
                        BackgroundCategory.SUNSET -> Icons.Filled.WbSunny
                        BackgroundCategory.RAIN -> Icons.Filled.Umbrella
                        BackgroundCategory.FOREST -> Icons.Filled.NaturePeople
                        BackgroundCategory.SKY_CLOUDS -> Icons.Filled.Cloud
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                if (isSelected) Color(0xFFD4AF37).copy(alpha = 0.2f) else Color(0xFF25252E),
                                RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = sceneIcon,
                            contentDescription = null,
                            tint = if (isSelected) Color(0xFFD4AF37) else Color(0xFFABABB5),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = category.displayName,
                            color = Color(0xFFF9F6F0),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = category.description,
                            color = Color(0xFFABABB5),
                            fontSize = 11.sp
                        )
                    }

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Selected",
                            tint = Color(0xFFD4AF37),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * SELECTION PANEL: Video Editor configs
 */
@Composable
fun VideoEditorPanel(
    state: WorkspaceUiState,
    onFontSelected: (FontStyle) -> Unit,
    onSubtitleStyleSelected: (SubtitleStyle) -> Unit,
    onSpeedSelected: (Float) -> Unit,
    onTrimDurationSelected: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .background(Color(0xFF121215))
    ) {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Trim Duration picker
            item {
                Text(
                    text = "Trim Duration",
                    color = Color(0xFFD4AF37),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(15, 30, 60).forEach { s ->
                        val active = state.trimDurationSeconds == s
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) Color(0xFFD4AF37) else Color(0xFF1C1C22))
                                .clickable { onTrimDurationSelected(s) }
                                .padding(vertical = 10.dp)
                                .testTag("trim_duration_${s}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${s}s (Shorts)",
                                color = if (active) Color(0xFF070709) else Color(0xFFF9F6F0),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Word speed picker
            item {
                Text(
                    text = "Video Playback Speed",
                    color = Color(0xFFD4AF37),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f).forEach { speed ->
                        val active = state.speedMultiplier == speed
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) Color(0xFF0C3823) else Color(0xFF1C1C22))
                                .border(
                                    width = 1.dp,
                                    color = if (active) Color(0xFFD4AF37) else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { onSpeedSelected(speed) }
                                .padding(vertical = 10.dp)
                                .testTag("speed_btn_${speed}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${speed}x",
                                color = if (active) Color(0xFFD4AF37) else Color(0xFFF9F6F0),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Arabic text fonts styling
            item {
                Text(
                    text = "Arabic Typography Font Style",
                    color = Color(0xFFD4AF37),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(FontStyle.values()) { fStyle ->
                        val active = state.selectedFontStyle == fStyle
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) Color(0xFF0C3823) else Color(0xFF1C1C22))
                                .border(
                                    width = 1.dp,
                                    color = if (active) Color(0xFFD4AF37) else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onFontSelected(fStyle) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("font_btn_${fStyle.name}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = fStyle.displayName,
                                color = if (active) Color(0xFFD4AF37) else Color(0xFFF9F6F0),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Subtitle Animation Styles
            item {
                Text(
                    text = "Subtitle Animation Motion and Effects",
                    color = Color(0xFFD4AF37),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(SubtitleStyle.values()) { subStyle ->
                        val active = state.selectedSubtitleStyle == subStyle
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) Color(0xFF0C3823) else Color(0xFF1C1C22))
                                .border(
                                    width = 1.dp,
                                    color = if (active) Color(0xFFD4AF37) else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSubtitleStyleSelected(subStyle) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("sub_btn_${subStyle.name}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = subStyle.displayName,
                                color = if (active) Color(0xFFD4AF37) else Color(0xFFF9F6F0),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * SELECTION PANEL: AI Designer Compositions
 */
@Composable
fun AiGeneratorPanel(
    state: WorkspaceUiState,
    onPromptChanged: (String) -> Unit,
    onGenerateClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column {
            Text(
                text = "AI Video Generation Engine (Gemini Powered)",
                color = Color(0xFFD4AF37),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Automatically synchronizes Quran texts with nature triggers and golden particles.",
                color = Color(0xFFABABB5),
                fontSize = 11.sp
            )
        }

        // Custom AI guidance prompt box
        OutlinedTextField(
            value = state.aiCustomPrompt,
            onValueChange = onPromptChanged,
            placeholder = {
                Text(
                    text = "Type design custom vibe prompt (e.g. 'Calming rainy evening in Medina', 'Epic stardust background in gold')...",
                    color = Color(0xFFABABB5),
                    fontSize = 12.sp
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(75.dp)
                .testTag("ai_prompt_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF1C1C22),
                unfocusedContainerColor = Color(0xFF1C1C22),
                focusedBorderColor = Color(0xFFD4AF37),
                unfocusedBorderColor = Color(0xFF25252E),
                focusedTextColor = Color(0xFFF9F6F0),
                unfocusedTextColor = Color(0xFFF9F6F0)
            ),
            shape = RoundedCornerShape(10.dp)
        )

        Button(
            onClick = onGenerateClicked,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .testTag("ai_compose_action_btn"),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFD4AF37),
                contentColor = Color(0xFF070709)
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "AI Compose & Style Video",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 1.sp
            )
        }

        // Display current AI theme details if loaded to provide extreme aesthetic fidelity
        if (state.activeAiDesign != null) {
            val design = state.activeAiDesign!!
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1C1C22), RoundedCornerShape(12.dp))
                    .border(0.5.dp, Color(0xFFD4AF37).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Active AI Stylization Specifications",
                        color = Color(0xFFD4AF37),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Visual Theme:", color = Color(0xFFABABB5), fontSize = 11.sp)
                        Text(design.visualMood, color = Color(0xFFF9F6F0), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Recommended Particles:", color = Color(0xFFABABB5), fontSize = 11.sp)
                        Text(design.particlesStyle, color = Color(0xFFD4AF37), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Color Scheme Code:", color = Color(0xFFABABB5), fontSize = 11.sp)
                        Text(design.subtitleColorCode, color = state.customGlowColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "“${design.dynamicReflection}”",
                        color = Color(0xFFC5A059),
                        fontSize = 11.sp,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

/**
 * Format choose overlay dialog
 */
@Composable
fun ExportSelectionDialog(
    isExporting: Boolean,
    progress: Float,
    onDismiss: () -> Unit,
    onConfirmExport: (String) -> Unit
) {
    var formatChosen by remember { mutableStateOf("Instagram Reels") }

    Dialog(onDismissRequest = { if (!isExporting) onDismiss() }) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .background(Color(0xFF1C1C22), RoundedCornerShape(24.dp))
                .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (!isExporting) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.Movie,
                            contentDescription = null,
                            tint = Color(0xFFD4AF37),
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Export Cinematic Reel",
                            color = Color(0xFFF9F6F0),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Choose social media destination format (1080x1920 Vertical HD)",
                            color = Color(0xFFABABB5),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Format chooser listing
                    listOf("Instagram Reels", "YouTube Shorts", "TikTok").forEach { f ->
                        val active = f == formatChosen
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) Color(0xFF0C3823) else Color(0xFF121215))
                                .border(
                                    width = 1.dp,
                                    color = if (active) Color(0xFFD4AF37) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { formatChosen = f }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("export_format_option_${f.replace(" ", "_")}"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = f,
                                color = if (active) Color(0xFFD4AF37) else Color(0xFFF9F6F0),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            RadioButton(
                                selected = active,
                                onClick = { formatChosen = f },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = Color(0xFFD4AF37),
                                    unselectedColor = Color(0xFF25252E)
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel", color = Color(0xFFE57373))
                        }

                        Button(
                            onClick = { onConfirmExport(formatChosen) },
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("export_confirm_action"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD4AF37),
                                contentColor = Color(0xFF070709)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Confirm Export", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // Export rendering process indicator
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(vertical = 12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFFD4AF37),
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(54.dp)
                        )
                        Text(
                            text = "Compiling Islamic Art...",
                            color = Color(0xFFD4AF37),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Combining audio streams, overlays, speed rates and textures. Resolution: 1080x1920 vertical.",
                            color = Color(0xFFABABB5),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val percentage = (progress * 100).toInt()
                        LinearProgressIndicator(
                            progress = { progress },
                            color = Color(0xFFD4AF37),
                            trackColor = Color(0xFF25252E),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(100))
                                .testTag("export_linear_progress")
                        )

                        Text(
                            text = "Rendering Frames: $percentage% completed",
                            color = Color(0xFFF9F6F0),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Succes report card modal popup
 */
@Composable
fun ExportSuccessDialog(
    reel: ExportedReel,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .background(Color(0xFF1C1C22), RoundedCornerShape(24.dp))
                .border(2.dp, Color(0xFF0C3823), RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(Color(0xFF0C3823), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color(0xFFD4AF37),
                        modifier = Modifier.size(32.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "AI Reel Successfully Saved!",
                        color = Color(0xFFF9F6F0),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Prepared and scaled to 1080x1920 ultra high definition.",
                        color = Color(0xFFABABB5),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }

                // Styled report card of exported details
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF121215), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Surah / Ayat:", color = Color(0xFFABABB5), fontSize = 12.sp)
                            Text(reel.surahName, color = Color(0xFFD4AF37), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Reciter voice:", color = Color(0xFFABABB5), fontSize = 12.sp)
                            Text(reel.reciterName, color = Color(0xFFF9F6F0), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Video scene backdrop:", color = Color(0xFFABABB5), fontSize = 12.sp)
                            Text(reel.backgroundType, color = Color(0xFFF9F6F0), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Render size:", color = Color(0xFFABABB5), fontSize = 12.sp)
                            Text("1080x1920 (Vertical)", color = Color(0xFF2E8B57), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Target format:", color = Color(0xFFABABB5), fontSize = 12.sp)
                            Text(reel.exportFormat, color = Color(0xFFD4AF37), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Text(
                    text = "Security Warning: I have included your API keys in the generated APK file for this prototype. Please be aware that Android APKs can be easily decompiled, and these keys can be extracted by anyone who has access to the file. Do not share this APK file publicly or with unauthorized individuals to prevent potential misuse.",
                    color = Color(0xFFE57373),
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("export_success_dismiss"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD4AF37),
                        contentColor = Color(0xFF070709)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Share & Close",
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}
