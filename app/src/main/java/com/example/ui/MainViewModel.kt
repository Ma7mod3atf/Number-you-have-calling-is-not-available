package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.AppPrefsRepository
import com.example.data.AppPrefsState
import com.example.data.CallActionHelper
import com.example.data.CancelMode
import com.example.data.EgyptianCarrier
import com.example.data.UssdCodes
import com.example.widget.WidgetUpdater
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class MainUiState(
    val prefs: AppPrefsState = AppPrefsState(),
    val hasCallPermission: Boolean = false,
    val showInfoSheet: Boolean = false,
    val showCustomCodeDialog: Boolean = false,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppPrefsRepository(application)

    private val _uiState = MutableStateFlow(
        MainUiState(
            prefs = repository.load(),
            hasCallPermission = CallActionHelper.hasCallPermission(application),
        ),
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun refreshFromStorage() {
        val context = getApplication<Application>()
        _uiState.value = _uiState.value.copy(
            prefs = repository.load(),
            hasCallPermission = CallActionHelper.hasCallPermission(context),
        )
    }

    fun selectCarrier(carrier: EgyptianCarrier) {
        val updated = repository.setCarrier(carrier)
        _uiState.value = _uiState.value.copy(prefs = updated)
        WidgetUpdater.updateAll(getApplication())
    }

    fun selectCode(codeId: String) {
        val updated = repository.setSelectedCode(codeId)
        _uiState.value = _uiState.value.copy(prefs = updated)
        WidgetUpdater.updateAll(getApplication())
    }

    fun setCancelMode(mode: CancelMode) {
        val updated = repository.setCancelMode(mode)
        _uiState.value = _uiState.value.copy(prefs = updated)
        WidgetUpdater.updateAll(getApplication())
    }

    fun setDirectCallEnabled(enabled: Boolean) {
        val context = getApplication<Application>()
        val updated = repository.setDirectCallEnabled(enabled)
        _uiState.value = _uiState.value.copy(
            prefs = updated,
            hasCallPermission = CallActionHelper.hasCallPermission(context),
        )
        WidgetUpdater.updateAll(context)
    }

    fun activateService() {
        val context = getApplication<Application>()
        val state = _uiState.value.prefs
        val launched = CallActionHelper.executeMmiCode(
            context = context,
            code = state.activePreset.code,
            preferDirectCall = state.directCallEnabled,
        )
        if (launched) {
            val updated = repository.setServiceActive(true)
            _uiState.value = _uiState.value.copy(prefs = updated)
            WidgetUpdater.updateAll(context)
        }
    }

    fun cancelService() {
        val context = getApplication<Application>()
        val state = _uiState.value.prefs
        val launched = CallActionHelper.executeMmiCode(
            context = context,
            code = state.effectiveCancelCode,
            preferDirectCall = state.directCallEnabled,
        )
        if (launched) {
            val updated = repository.setServiceActive(false)
            _uiState.value = _uiState.value.copy(prefs = updated)
            WidgetUpdater.updateAll(context)
        }
    }

    fun toggleService() {
        if (_uiState.value.prefs.isServiceActive) {
            cancelService()
        } else {
            activateService()
        }
    }

    fun checkStatus() {
        val context = getApplication<Application>()
        val state = _uiState.value.prefs
        CallActionHelper.executeMmiCode(
            context = context,
            code = UssdCodes.CHECK_STATUS,
            preferDirectCall = state.directCallEnabled,
        )
    }

    fun copyCode(code: String) {
        CallActionHelper.copyCodeToClipboard(getApplication(), code)
    }

    fun addCustomCode(label: String, rawInput: String): Boolean {
        val normalized = UssdCodes.normalizeCustomCode(rawInput) ?: return false
        val updated = repository.addCustomPreset(label.trim(), normalized)
        _uiState.value = _uiState.value.copy(
            prefs = updated,
            showCustomCodeDialog = false,
        )
        WidgetUpdater.updateAll(getApplication())
        return true
    }

    fun removeCustomCode(presetId: String) {
        val updated = repository.removeCustomPreset(presetId)
        _uiState.value = _uiState.value.copy(prefs = updated)
        WidgetUpdater.updateAll(getApplication())
    }

    fun setShowInfoSheet(show: Boolean) {
        _uiState.value = _uiState.value.copy(showInfoSheet = show)
    }

    fun setShowCustomCodeDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showCustomCodeDialog = show)
    }
}
