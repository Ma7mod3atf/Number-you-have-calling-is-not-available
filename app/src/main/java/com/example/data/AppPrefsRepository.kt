package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class AppPrefsState(
    val carrier: EgyptianCarrier = EgyptianCarrier.VODAFONE,
    val selectedCodeId: String = EgyptianCarrier.VODAFONE.codes.first().id,
    val cancelMode: CancelMode = CancelMode.CANCEL_ALL,
    val directCallEnabled: Boolean = false,
    val isServiceActive: Boolean = false,
    val lastActionTimeMillis: Long = 0L,
    val customPresets: List<UssdPreset> = emptyList(),
) {
    val allPresetsForCarrier: List<UssdPreset>
        get() = carrier.codes + customPresets

    val activePreset: UssdPreset
        get() = allPresetsForCarrier.firstOrNull { it.id == selectedCodeId }
            ?: carrier.codes.first()

    val effectiveCancelCode: String
        get() = activePreset.cancelOverride ?: cancelMode.code
}

/**
 * Ultra-lightweight local SharedPreferences repository — zero database bloat,
 * instantly readable by both Compose ViewModel and AppWidget RemoteViews.
 */
class AppPrefsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): AppPrefsState {
        val carrier = EgyptianCarrier.fromId(prefs.getString(KEY_CARRIER_ID, null))
        val customPresets = readCustomPresets()
        val defaultId = carrier.codes.first().id
        val savedCodeId = prefs.getString(KEY_SELECTED_CODE_ID, defaultId) ?: defaultId
        val validIds = (carrier.codes + customPresets).map { it.id }.toSet()
        val resolvedCodeId = if (savedCodeId in validIds) savedCodeId else defaultId

        return AppPrefsState(
            carrier = carrier,
            selectedCodeId = resolvedCodeId,
            cancelMode = CancelMode.fromCode(prefs.getString(KEY_CANCEL_CODE, CancelMode.CANCEL_ALL.code)),
            directCallEnabled = prefs.getBoolean(KEY_DIRECT_CALL, false),
            isServiceActive = prefs.getBoolean(KEY_SERVICE_ACTIVE, false),
            lastActionTimeMillis = prefs.getLong(KEY_LAST_ACTION_TIME, 0L),
            customPresets = customPresets,
        )
    }

    fun setCarrier(carrier: EgyptianCarrier): AppPrefsState {
        prefs.edit()
            .putString(KEY_CARRIER_ID, carrier.id)
            .putString(KEY_SELECTED_CODE_ID, carrier.codes.first().id)
            .apply()
        return load()
    }

    fun setSelectedCode(codeId: String): AppPrefsState {
        prefs.edit().putString(KEY_SELECTED_CODE_ID, codeId).apply()
        return load()
    }

    fun setCancelMode(mode: CancelMode): AppPrefsState {
        prefs.edit().putString(KEY_CANCEL_CODE, mode.code).apply()
        return load()
    }

    fun setDirectCallEnabled(enabled: Boolean): AppPrefsState {
        prefs.edit().putBoolean(KEY_DIRECT_CALL, enabled).apply()
        return load()
    }

    fun setServiceActive(active: Boolean): AppPrefsState {
        prefs.edit()
            .putBoolean(KEY_SERVICE_ACTIVE, active)
            .putLong(KEY_LAST_ACTION_TIME, System.currentTimeMillis())
            .apply()
        return load()
    }

    fun addCustomPreset(label: String, normalizedCode: String): AppPrefsState {
        val existing = readCustomPresets().toMutableList()
        val newId = "custom_${System.currentTimeMillis()}"
        existing.add(
            UssdPreset(
                id = newId,
                code = normalizedCode,
                label = label.ifBlank { "كود مخصص" },
                note = "رقم / كود أضفته يدوياً",
                isCustom = true,
            ),
        )
        writeCustomPresets(existing)
        prefs.edit().putString(KEY_SELECTED_CODE_ID, newId).apply()
        return load()
    }

    fun removeCustomPreset(presetId: String): AppPrefsState {
        val remaining = readCustomPresets().filterNot { it.id == presetId }
        writeCustomPresets(remaining)
        return load()
    }

    private fun readCustomPresets(): List<UssdPreset> {
        val json = prefs.getString(KEY_CUSTOM_PRESETS, null) ?: return emptyList()
        return try {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.optString("id")
                    val code = obj.optString("code")
                    val label = obj.optString("label")
                    if (id.isNotBlank() && code.isNotBlank()) {
                        add(
                            UssdPreset(
                                id = id,
                                code = code,
                                label = label.ifBlank { "كود مخصص" },
                                note = "رقم / كود أضفته يدوياً",
                                isCustom = true,
                            ),
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun writeCustomPresets(presets: List<UssdPreset>) {
        val array = JSONArray()
        presets.forEach { preset ->
            array.put(
                JSONObject()
                    .put("id", preset.id)
                    .put("code", preset.code)
                    .put("label", preset.label),
            )
        }
        prefs.edit().putString(KEY_CUSTOM_PRESETS, array.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "gher_motah_prefs"
        private const val KEY_CARRIER_ID = "carrier_id"
        private const val KEY_SELECTED_CODE_ID = "selected_code_id"
        private const val KEY_CANCEL_CODE = "cancel_code"
        private const val KEY_DIRECT_CALL = "direct_call"
        private const val KEY_SERVICE_ACTIVE = "service_active"
        private const val KEY_LAST_ACTION_TIME = "last_action_time"
        private const val KEY_CUSTOM_PRESETS = "custom_presets"
    }
}
