package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.BackendAdapter
import com.example.domain.model.EngineConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.engineDataStore: DataStore<Preferences> by preferencesDataStore(name = "beautizy_engine_prefs")

class EnginePreferencesStore(private val context: Context) {

    private object Keys {
        val ENDPOINT_URL = stringPreferencesKey("endpoint_url")
        val BEARER_TOKEN = stringPreferencesKey("bearer_token")
        val ADAPTER_ID = stringPreferencesKey("adapter_id")
        val MODEL_ID = stringPreferencesKey("model_id")
        val LAST_ENGINE_NAME = stringPreferencesKey("last_engine_name")
        val LAST_LATENCY_MS = longPreferencesKey("last_latency_ms")
    }

    val configFlow: Flow<EngineConfig> = context.engineDataStore.data.map { prefs ->
        EngineConfig(
            endpointUrl = prefs[Keys.ENDPOINT_URL].orEmpty(),
            bearerToken = prefs[Keys.BEARER_TOKEN].orEmpty(),
            adapter = BackendAdapter.fromId(prefs[Keys.ADAPTER_ID].orEmpty()),
            selectedModelId = prefs[Keys.MODEL_ID] ?: "hadra_tts_piper",
            lastKnownEngineName = prefs[Keys.LAST_ENGINE_NAME].orEmpty(),
            lastLatencyMs = prefs[Keys.LAST_LATENCY_MS] ?: -1L
        )
    }

    suspend fun saveConfig(
        endpointUrl: String,
        bearerToken: String,
        adapter: BackendAdapter,
        selectedModelId: String
    ) {
        context.engineDataStore.edit { prefs ->
            prefs[Keys.ENDPOINT_URL] = endpointUrl.trim().trimEnd('/')
            prefs[Keys.BEARER_TOKEN] = bearerToken.trim()
            prefs[Keys.ADAPTER_ID] = adapter.id
            prefs[Keys.MODEL_ID] = selectedModelId
        }
    }

    suspend fun updateConnectionMetrics(engineName: String, latencyMs: Long) {
        context.engineDataStore.edit { prefs ->
            prefs[Keys.LAST_ENGINE_NAME] = engineName
            prefs[Keys.LAST_LATENCY_MS] = latencyMs
        }
    }
}
