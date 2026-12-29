package com.example.data.remote

import android.util.Base64
import com.example.domain.model.BackendAdapter
import com.example.domain.model.ConnectionStatus
import com.example.domain.model.EngineConfig
import com.example.domain.model.PauseMode
import com.example.domain.model.VoiceStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.URI
import java.util.concurrent.TimeUnit

data class TtsSynthRequest(
    val text: String,
    val style: VoiceStyle,
    val speed: Float,
    val pauseMode: PauseMode,
    val expressiveness: Float,
    val modelId: String,
    val voiceId: String?,
    val referenceAudioBytes: ByteArray?
)

sealed interface TtsSynthResult {
    data class Success(val audioFile: File, val engineLabel: String) : TtsSynthResult
    data class Error(val message: String) : TtsSynthResult
}

/**
 * Real HTTP client connecting BEAUTIZY SAWT AI to user-configured free/open-source
 * Algerian Daridja TTS backends (FastAPI wrapper, Hugging Face Inference Endpoint, or Piper HTTP).
 * Never returns mocked/fake audio bytes.
 */
class TtsBackendClient {

    private val healthClient = OkHttpClient.Builder()
        .connectTimeout(7, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(7, TimeUnit.SECONDS)
        .build()

    private val synthClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    fun isValidUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false
        return try {
            val uri = URI(trimmed)
            val scheme = uri.scheme?.lowercase()
            (scheme == "https" || scheme == "http") && !uri.host.isNullOrBlank()
        } catch (_: Exception) {
            false
        }
    }

    suspend fun testConnection(config: EngineConfig): ConnectionStatus = withContext(Dispatchers.IO) {
        val baseUrl = config.endpointUrl.trim().trimEnd('/')
        if (baseUrl.isEmpty()) {
            return@withContext ConnectionStatus.Disconnected
        }
        if (!isValidUrl(baseUrl)) {
            return@withContext ConnectionStatus.Error("URL invalide. Utilisez http://... ou https://...")
        }

        val isHttps = baseUrl.startsWith("https://", ignoreCase = true)
        val probeUrl = when (config.adapter) {
            BackendAdapter.FASTAPI_BEAUTIZY -> "$baseUrl/health"
            BackendAdapter.PIPER_COMPATIBLE -> "$baseUrl/health"
            BackendAdapter.HUGGINGFACE_INFERENCE -> baseUrl
        }

        val reqBuilder = Request.Builder().url(probeUrl).get()
        if (config.bearerToken.isNotBlank()) {
            reqBuilder.header("Authorization", "Bearer ${config.bearerToken.trim()}")
        }

        val start = System.currentTimeMillis()
        try {
            healthClient.newCall(reqBuilder.build()).execute().use { response ->
                val latency = System.currentTimeMillis() - start
                val bodyStr = response.body?.string().orEmpty()

                when {
                    response.isSuccessful -> {
                        val engineName = parseEngineName(bodyStr, config)
                        val note = parseCapabilities(bodyStr, config.adapter)
                        ConnectionStatus.Connected(
                            engineName = engineName,
                            latencyMs = latency,
                            isHttps = isHttps,
                            capabilitiesNote = note
                        )
                    }
                    response.code == 401 || response.code == 403 -> {
                        ConnectionStatus.Error("Authentification requise (HTTP ${response.code}). Ajoutez un token Hugging Face gratuit valide.")
                    }
                    response.code == 503 -> {
                        ConnectionStatus.Error("Modèle en cours de chargement sur le serveur (HTTP 503). Réessayez dans 30–60 s.")
                    }
                    config.adapter == BackendAdapter.HUGGINGFACE_INFERENCE && response.code == 405 -> {
                        // Many HF inference endpoints only accept POST
                        ConnectionStatus.Connected(
                            engineName = "Hugging Face (${config.selectedModelId})",
                            latencyMs = latency,
                            isHttps = isHttps,
                            capabilitiesNote = "Endpoint joignable (POST requis pour la synthèse)"
                        )
                    }
                    else -> {
                        ConnectionStatus.Error("Réponse HTTP ${response.code} depuis le serveur.")
                    }
                }
            }
        } catch (e: IOException) {
            ConnectionStatus.Error(
                "Impossible de joindre le serveur (${e.localizedMessage ?: "réseau ou serveur arrêté"})."
            )
        } catch (e: Exception) {
            ConnectionStatus.Error("Erreur de connexion : ${e.localizedMessage ?: "inconnue"}")
        }
    }

    suspend fun synthesize(
        config: EngineConfig,
        request: TtsSynthRequest,
        outputFile: File
    ): TtsSynthResult = withContext(Dispatchers.IO) {
        val baseUrl = config.endpointUrl.trim().trimEnd('/')
        if (!isValidUrl(baseUrl)) {
            return@withContext TtsSynthResult.Error("Aucun endpoint TTS valide configuré.")
        }

        val (targetUrl, jsonPayload) = when (config.adapter) {
            BackendAdapter.FASTAPI_BEAUTIZY -> {
                val obj = JSONObject().apply {
                    put("text", request.text)
                    put("style", request.style.id)
                    put("speed", request.speed.toDouble())
                    put("pause_mode", request.pauseMode.id)
                    put("pause_ms", request.pauseMode.silenceMs)
                    put("expressiveness", request.expressiveness.toDouble())
                    put("model_id", request.modelId)
                    if (!request.voiceId.isNullOrBlank()) put("voice_id", request.voiceId)
                    if (request.referenceAudioBytes != null && request.referenceAudioBytes.isNotEmpty()) {
                        put(
                            "reference_audio_base64",
                            Base64.encodeToString(request.referenceAudioBytes, Base64.NO_WRAP)
                        )
                    }
                }
                "$baseUrl/tts" to obj
            }
            BackendAdapter.HUGGINGFACE_INFERENCE -> {
                val params = JSONObject().apply {
                    put("speed", request.speed.toDouble())
                    put("expressiveness", request.expressiveness.toDouble())
                    if (!request.voiceId.isNullOrBlank()) put("speaker", request.voiceId)
                }
                val obj = JSONObject().apply {
                    put("inputs", request.text)
                    put("parameters", params)
                }
                baseUrl to obj
            }
            BackendAdapter.PIPER_COMPATIBLE -> {
                val lengthScale = (1.0f / request.speed.coerceIn(0.6f, 1.5f)).toDouble()
                val noiseScale = (0.35 + request.expressiveness * 0.55).coerceIn(0.2, 1.0)
                val obj = JSONObject().apply {
                    put("text", request.text)
                    put("length_scale", lengthScale)
                    put("noise_scale", noiseScale)
                    put("sentence_silence", request.pauseMode.silenceMs / 1000.0)
                    if (!request.voiceId.isNullOrBlank()) put("speaker", request.voiceId)
                }
                "$baseUrl/api/tts" to obj
            }
        }

        val httpReqBuilder = Request.Builder()
            .url(targetUrl)
            .post(jsonPayload.toString().toRequestBody(jsonMediaType))
            .header("Accept", "audio/wav, audio/mpeg, application/octet-stream")

        if (config.bearerToken.isNotBlank()) {
            httpReqBuilder.header("Authorization", "Bearer ${config.bearerToken.trim()}")
        }

        try {
            synthClient.newCall(httpReqBuilder.build()).execute().use { response ->
                val contentType = response.header("Content-Type").orEmpty().lowercase()
                if (!response.isSuccessful) {
                    val errBody = response.body?.string().orEmpty().take(240)
                    return@withContext when (response.code) {
                        401, 403 -> TtsSynthResult.Error("Accès refusé (HTTP ${response.code}). Vérifiez votre token Hugging Face.")
                        501 -> TtsSynthResult.Error("Modèle non installé sur le backend (HTTP 501). Consultez docs/BACKEND_GUIDE.md.")
                        503 -> TtsSynthResult.Error("Serveur ou modèle en cours de démarrage (HTTP 503). Patientez puis réessayez.")
                        else -> TtsSynthResult.Error(
                            "Erreur serveur HTTP ${response.code}${if (errBody.isNotBlank()) " : $errBody" else ""}"
                        )
                    }
                }

                if (contentType.contains("application/json")) {
                    val jsonBody = response.body?.string().orEmpty()
                    val parsed = runCatching { JSONObject(jsonBody) }.getOrNull()
                    val b64 = parsed?.optString("audio_base64").orEmpty()
                    if (b64.isNotBlank()) {
                        val decoded = Base64.decode(b64, Base64.DEFAULT)
                        outputFile.parentFile?.mkdirs()
                        outputFile.writeBytes(decoded)
                        val label = parsed?.optString("engine").orEmpty().ifBlank { config.selectedModelId }
                        return@withContext TtsSynthResult.Success(outputFile, label)
                    }
                    return@withContext TtsSynthResult.Error(
                        "Le serveur a renvoyé du JSON sans flux audio WAV."
                    )
                }

                val bytes = response.body?.bytes()
                if (bytes == null || bytes.size < 44) {
                    return@withContext TtsSynthResult.Error("Flux audio reçu vide ou invalide.")
                }

                outputFile.parentFile?.mkdirs()
                outputFile.writeBytes(bytes)
                val engineHeader = response.header("X-Beautizy-Engine")
                    ?.takeIf { it.isNotBlank() }
                    ?: config.lastKnownEngineName.ifBlank { config.selectedModelId }
                TtsSynthResult.Success(outputFile, engineHeader)
            }
        } catch (e: IOException) {
            TtsSynthResult.Error("Erreur réseau pendant la synthèse : ${e.localizedMessage ?: "serveur inaccessible"}")
        } catch (e: Exception) {
            TtsSynthResult.Error("Échec de synthèse : ${e.localizedMessage ?: "erreur inconnue"}")
        }
    }

    private fun parseEngineName(body: String, config: EngineConfig): String {
        return runCatching {
            val obj = JSONObject(body)
            val name = obj.optString("engine").ifBlank { obj.optString("model") }
            name.ifBlank { config.selectedModelId }
        }.getOrDefault(config.selectedModelId)
    }

    private fun parseCapabilities(body: String, adapter: BackendAdapter): String {
        return runCatching {
            val obj = JSONObject(body)
            val status = obj.optString("status")
            val license = obj.optString("license")
            buildString {
                append(if (status.isNotBlank()) status else adapter.label)
                if (license.isNotBlank()) append(" · $license")
            }
        }.getOrDefault(adapter.label)
    }
}
