package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CountdownRepository
import com.example.data.TetCalendar
import com.example.data.TetPreferences
import com.example.model.BlossomStyle
import com.example.model.CountdownState
import com.example.model.TetYearInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppSettingsState(
    val effectsEnabled: Boolean = true,
    val blossomStyle: BlossomStyle = BlossomStyle.BOTH,
    val isSettingsOpen: Boolean = false
)

class CountdownViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = CountdownRepository()
    private val preferences = TetPreferences(application.applicationContext)

    val supportedYears: List<TetYearInfo> = TetCalendar.supportedYears

    private val selectedPreviewYear = MutableStateFlow<Int?>(null)
    private val evePreviewEnabled = MutableStateFlow(false)
    private val effectsEnabled = MutableStateFlow(true)
    private val blossomStyle = MutableStateFlow(BlossomStyle.BOTH)
    private val isSettingsOpen = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            preferences.selectedPreviewYear.collect { savedYear ->
                selectedPreviewYear.value = savedYear
            }
        }
        viewModelScope.launch {
            preferences.effectsEnabled.collect { enabled ->
                effectsEnabled.value = enabled
            }
        }
        viewModelScope.launch {
            preferences.blossomStyle.collect { style ->
                blossomStyle.value = style
            }
        }
    }

    val uiState: StateFlow<CountdownState> = combine(
        repository.observeEpochMillis(),
        selectedPreviewYear,
        evePreviewEnabled
    ) { nowMillis, previewYear, evePreview ->
        repository.computeState(
            nowMillis = nowMillis,
            selectedPreviewYear = previewYear,
            evePreviewEnabled = evePreview
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = repository.computeState(
            nowMillis = System.currentTimeMillis(),
            selectedPreviewYear = null,
            evePreviewEnabled = false
        )
    )

    val settingsState: StateFlow<AppSettingsState> = combine(
        effectsEnabled,
        blossomStyle,
        isSettingsOpen
    ) { effects, style, open ->
        AppSettingsState(
            effectsEnabled = effects,
            blossomStyle = style,
            isSettingsOpen = open
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AppSettingsState()
    )

    fun selectYear(year: Int) {
        val autoYear = TetCalendar.findUpcomingTet(System.currentTimeMillis()).year
        val nextPreview = if (year == autoYear) null else year
        selectedPreviewYear.value = nextPreview
        evePreviewEnabled.value = false
        viewModelScope.launch {
            preferences.setSelectedPreviewYear(nextPreview)
        }
    }

    fun resetToUpcomingTet() {
        selectedPreviewYear.value = null
        evePreviewEnabled.value = false
        viewModelScope.launch {
            preferences.setSelectedPreviewYear(null)
        }
    }

    fun toggleEvePreview() {
        evePreviewEnabled.value = !evePreviewEnabled.value
    }

    fun toggleEffects() {
        val updated = !effectsEnabled.value
        effectsEnabled.value = updated
        viewModelScope.launch {
            preferences.setEffectsEnabled(updated)
        }
    }

    fun setBlossomStyle(style: BlossomStyle) {
        blossomStyle.value = style
        viewModelScope.launch {
            preferences.setBlossomStyle(style)
        }
    }

    fun openSettings() {
        isSettingsOpen.value = true
    }

    fun closeSettings() {
        isSettingsOpen.value = false
    }
}
