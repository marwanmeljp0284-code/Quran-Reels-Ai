package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.*
import com.example.service.AiCinematicDesign
import com.example.service.GeminiApiHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class WorkspaceUiState(
    val surahs: List<Surah> = QuranData.allSurahs,
    val selectedSurah: Surah = QuranData.allSurahs.first(),
    val selectedReciter: Reciter = QuranData.reciters.first(),
    val selectedBackground: BackgroundCategory = BackgroundCategory.SUNSET,
    val selectedFontStyle: FontStyle = FontStyle.CLASSIC_CALLIGRAPHY,
    val selectedSubtitleStyle: SubtitleStyle = SubtitleStyle.WORD_EXPLOSION,
    val speedMultiplier: Float = 1.0f,
    val trimDurationSeconds: Int = 15,
    
    // Playback Timing State
    val isPlaying: Boolean = false,
    val playbackTimeMs: Long = 0L,
    val activeAyahIndex: Int = 0,
    val activeAyahProgress: Float = 0.0f, // 0.0f to 1.0f for currently active verse
    
    // AI Synthesize Engine State
    val isAiGenerating: Boolean = false,
    val aiCustomPrompt: String = "",
    val activeAiDesign: AiCinematicDesign? = null,
    val customGlowColor: Color = Color(0xFFD4AF37),
    
    // Search filter
    val surahSearchQuery: String = "",
    
    // Export simulation states
    val isExporting: Boolean = false,
    val exportProgress: Float = 0f,
    val showExportCompleteDialog: Boolean = false,
    val lastExportedReel: ExportedReel? = null,
    val selectedFormat: String = "Instagram Reels", // "Instagram Reels", "YouTube Shorts", "TikTok"
    
    // Records
    val exportedReelsHistory: List<ExportedReel> = emptyList()
)

class QuranReelsViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(WorkspaceUiState())
    val uiState = _uiState.asStateFlow()

    private var playbackJob: Job? = null

    init {
        // Initialize with default history of past reels to make UI feel rich on launch
        _uiState.update {
            it.copy(
                exportedReelsHistory = listOf(
                    ExportedReel(
                        id = "REEL_101",
                        surahName = "Al-Fatihah",
                        reciterName = "Mishary Rashid Alafasy",
                        backgroundType = "Sunset",
                        subtitleStyle = "Word Glow",
                        durationSeconds = 15,
                        exportFormat = "Instagram Reels",
                        timestamp = System.currentTimeMillis() - 86450000L
                    ),
                    ExportedReel(
                        id = "REEL_102",
                        surahName = "Ar-Rahman",
                        reciterName = "Abdul Basit Abdus Samad",
                        backgroundType = "Waterfalls",
                        subtitleStyle = "Elegant Fade",
                        durationSeconds = 30,
                        exportFormat = "TikTok",
                        timestamp = System.currentTimeMillis() - 172800000L
                    )
                )
            )
        }
        startPlaybackTimerLoop()
    }

    // Toggle player state
    fun togglePlay() {
        _uiState.update { it.copy(isPlaying = !it.isPlaying) }
    }

    // Explicit controls
    fun pause() {
        _uiState.update { it.copy(isPlaying = false) }
    }

    fun play() {
        _uiState.update { it.copy(isPlaying = true) }
    }

    // Adjust parameters
    fun selectSurah(surah: Surah) {
        _uiState.update {
            it.copy(
                selectedSurah = surah,
                playbackTimeMs = 0L,
                activeAyahIndex = 0,
                activeAyahProgress = 0f
            )
        }
        // Generate new designer prompt recommendations automatically when surah is picked
        generateAiVideoDesign(autoApply = false)
    }

    fun selectReciter(reciter: Reciter) {
        _uiState.update { it.copy(selectedReciter = reciter) }
    }

    fun selectBackground(category: BackgroundCategory) {
        _uiState.update { it.copy(selectedBackground = category) }
    }

    fun selectFontStyle(style: FontStyle) {
        _uiState.update { it.copy(selectedFontStyle = style) }
    }

    fun selectSubtitleStyle(style: SubtitleStyle) {
        _uiState.update { it.copy(selectedSubtitleStyle = style) }
    }

    fun setSpeed(speed: Float) {
        _uiState.update { it.copy(speedMultiplier = speed) }
    }

    fun setTrimDuration(seconds: Int) {
        _uiState.update { it.copy(trimDurationSeconds = seconds) }
    }

    fun updateSearchQuery(query: String) {
        val filteredSurahs = if (query.isBlank()) {
            QuranData.allSurahs
        } else {
            QuranData.allSurahs.filter {
                it.nameEnglish.contains(query, ignoreCase = true) ||
                it.nameArabic.contains(query) ||
                it.number.toString() == query
            }
        }
        _uiState.update {
            it.copy(
                surahSearchQuery = query,
                surahs = filteredSurahs
            )
        }
    }

    // Timeline seeking manually
    fun seekToFraction(fraction: Float) {
        val activeAyahs = uiState.value.selectedSurah.selectedAyahs.ifEmpty {
            QuranData.generatePlaceholderAyahsFor(uiState.value.selectedSurah)
        }
        val totalMs = activeAyahs.sumOf { it.audioDurationMs }
        val targetMs = (fraction * totalMs).toLong()
        
        _uiState.update {
            it.copy(playbackTimeMs = targetMs)
        }
        calculateActiveIndicesAndProgress()
    }

    /**
     * Active Playback Sync Loop
     * Increments timer in compliance with selected speed factor, and binds
     * active subtitle word highlights.
     */
    private fun startPlaybackTimerLoop() {
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            val updateFrequencyMs = 40L
            while (isActive) {
                if (uiState.value.isPlaying) {
                    val currentMs = uiState.value.playbackTimeMs
                    val delta = (updateFrequencyMs * uiState.value.speedMultiplier).toLong()
                    val nextMs = currentMs + delta

                    val activeAyahs = uiState.value.selectedSurah.selectedAyahs.ifEmpty {
                        QuranData.generatePlaceholderAyahsFor(uiState.value.selectedSurah)
                    }
                    val totalDurationMs = activeAyahs.sumOf { it.audioDurationMs }

                    val finalMs = if (nextMs >= totalDurationMs) {
                        0L // Loop around seamless
                    } else {
                        nextMs
                    }

                    _uiState.update {
                        it.copy(playbackTimeMs = finalMs)
                    }

                    calculateActiveIndicesAndProgress()
                }
                delay(updateFrequencyMs)
            }
        }
    }

    private fun calculateActiveIndicesAndProgress() {
        val activeAyahs = uiState.value.selectedSurah.selectedAyahs.ifEmpty {
            QuranData.generatePlaceholderAyahsFor(uiState.value.selectedSurah)
        }

        val currentTimeMs = uiState.value.playbackTimeMs

        var totalMsOffset = 0L
        var foundIndex = 0
        var verseProgressFraction = 0.0f

        for (i in activeAyahs.indices) {
            val duration = activeAyahs[i].audioDurationMs
            if (currentTimeMs >= totalMsOffset && currentTimeMs < totalMsOffset + duration) {
                foundIndex = i
                val elapsedInVerse = currentTimeMs - totalMsOffset
                verseProgressFraction = (elapsedInVerse.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
                break
            }
            totalMsOffset += duration
        }

        _uiState.update {
            it.copy(
                activeAyahIndex = foundIndex,
                activeAyahProgress = verseProgressFraction
            )
        }
    }

    /**
     * AI Video Generator Engine
     * Combines Gemini REST API styling logic to dynamically style the editor!
     */
    fun generateAiVideoDesign(autoApply: Boolean = true, userCustomPrompt: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(isAiGenerating = true) }
            
            val surah = uiState.value.selectedSurah
            val ayahs = surah.selectedAyahs.ifEmpty { QuranData.generatePlaceholderAyahsFor(surah) }
            val firstAyah = ayahs.firstOrNull()
            
            val arabicText = firstAyah?.textArabic ?: ""
            val englishTranslation = firstAyah?.textEnglish ?: ""

            val design = GeminiApiHelper.generateCinematicDesign(
                surahName = surah.nameEnglish,
                ayahText = arabicText,
                englishTranslation = englishTranslation
            )

            // Parse color code safely
            var customColor = Color(0xFFD4AF37)
            try {
                if (design.subtitleColorCode.startsWith("#")) {
                    customColor = Color(android.graphics.Color.parseColor(design.subtitleColorCode))
                }
            } catch (e: Exception) {
                Log.e("QuranReelsViewModel", "Color parsing failed for ${design.subtitleColorCode}, fallback to gold.")
            }

            _uiState.update { state ->
                val updatedBg = if (autoApply) {
                    // Try to map AI particles to background categories
                    when (design.particlesStyle.lowercase()) {
                        "shining water drops" -> BackgroundCategory.WATERFALLS
                        "soft falling water" -> BackgroundCategory.WATERFALLS
                        "golden star dust" -> BackgroundCategory.SUNSET
                        "gentle rain drops" -> BackgroundCategory.RAIN
                        "forest leaves glow" -> BackgroundCategory.FOREST
                        "cosmic rays" -> BackgroundCategory.SKY_CLOUDS
                        else -> state.selectedBackground
                    }
                } else {
                    state.selectedBackground
                }

                state.copy(
                    activeAiDesign = design,
                    customGlowColor = customColor,
                    selectedBackground = updatedBg,
                    isAiGenerating = false
                )
            }
        }
    }

    /**
     * Simulated Video Export Engine
     * Compiles nature layouts, audios, subtitles, and writes high quality output at 1080x1920 vertical.
     */
    fun startVideoExport(format: String) {
        _uiState.update { it.copy(selectedFormat = format, isExporting = true, exportProgress = 0f) }
        pause() // pause active play during rendering

        viewModelScope.launch {
            for (step in 1..20) {
                delay(120) // Simulated rendering crunch
                _uiState.update {
                    it.copy(exportProgress = (step / 20f).coerceIn(0f, 1f))
                }
            }

            val currentSecs = uiState.value.trimDurationSeconds
            val surah = uiState.value.selectedSurah
            val reciter = uiState.value.selectedReciter
            val background = uiState.value.selectedBackground
            val subtitle = uiState.value.selectedSubtitleStyle

            val newReel = ExportedReel(
                id = "REEL_${(1000..9999).random()}",
                surahName = surah.nameEnglish,
                reciterName = reciter.name,
                backgroundType = background.displayName,
                subtitleStyle = subtitle.displayName,
                durationSeconds = currentSecs,
                exportFormat = format,
                timestamp = System.currentTimeMillis()
            )

            _uiState.update {
                it.copy(
                    isExporting = false,
                    showExportCompleteDialog = true,
                    lastExportedReel = newReel,
                    exportedReelsHistory = listOf(newReel) + it.exportedReelsHistory
                )
            }
        }
    }

    fun dismissExportCompleteDialog() {
        _uiState.update { it.copy(showExportCompleteDialog = false) }
    }
    
    fun setCustomPrompt(prompt: String) {
        _uiState.update { it.copy(aiCustomPrompt = prompt) }
    }
}
