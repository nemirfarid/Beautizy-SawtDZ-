package com.example.data.tts

import android.content.Context
import com.github.csukuangfj.piper.phonemize.piperPhonemizeInitialize
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import java.security.MessageDigest
import org.json.JSONObject

/**
 * First real on-device Algerian Darja engine.
 * Model is fetched once from the author's Hugging Face repository, then inference is offline.
 * Model/config are kept in app-private storage; never silently falls back to Android TTS.
 */
class HadraOnDeviceEngine(private val context: Context) {
    companion object {
        const val MODEL_ID = "hadra_tts_piper"
        const val MODEL_BYTES_APPROX = 63_400_000L
        private const val MODEL_URL =
            "https://huggingface.co/touati-kamel/Hadra-TTS-piper/resolve/main/model.onnx"
        private const val CONFIG_URL =
            "https://huggingface.co/touati-kamel/Hadra-TTS-piper/resolve/main/model.onnx.json"
        private const val MIN_MODEL_BYTES = 50_000_000L
    }

    private val modelDir = File(context.filesDir, "hadra-darja").apply { mkdirs() }
    private val modelFile = File(modelDir, "model.onnx")
    private val configFile = File(modelDir, "model.onnx.json")
    private val tokensFile = File(modelDir, "tokens.txt")

    suspend fun isModelInstalled(): Boolean = withContext(Dispatchers.IO) {
        modelFile.exists() && modelFile.length() >= MIN_MODEL_BYTES &&
            configFile.exists() && tokensFile.exists()
    }

    suspend fun installModel(onProgress: (Long, Long) -> Unit = { _, _ -> }) =
        withContext(Dispatchers.IO) {
            if (isModelInstalled()) return@withContext
            val partialModel = File(modelDir, "model.onnx.part")
            val partialConfig = File(modelDir, "model.onnx.json.part")
            try {
                download(MODEL_URL, partialModel, onProgress)
                require(partialModel.length() >= MIN_MODEL_BYTES) {
                    "Le fichier ONNX téléchargé est trop petit ou incomplet."
                }
                download(CONFIG_URL, partialConfig) { _, _ -> }
                val config = JSONObject(partialConfig.readText(Charsets.UTF_8))
                require(config.has("phoneme_id_map") && config.has("audio")) {
                    "Configuration Piper invalide : table de phonèmes ou audio absente."
                }
                val map = config.getJSONObject("phoneme_id_map")
                val tokenLines = buildString {
                    val entries = map.keys().asSequence().map { it to map.getJSONArray(it).getInt(0) }
                        .sortedBy { it.second }
                    entries.forEach { (phoneme, id) -> append(phoneme).append(' ').append(id).append('\n') }
                }
                tokensFile.writeText(tokenLines, Charsets.UTF_8)
                check(partialModel.renameTo(modelFile)) { "Impossible de finaliser le modèle ONNX." }
                check(partialConfig.renameTo(configFile)) { "Impossible de finaliser la configuration." }
            } catch (e: Exception) {
                partialModel.delete()
                partialConfig.delete()
                tokensFile.delete()
                throw e
            }
        }

    suspend fun synthesize(text: String, output: File, speed: Float): File =
        withContext(Dispatchers.IO) {
            require(text.isNotBlank()) { "Le texte Daridja est vide." }
            check(isModelInstalled()) { "Le moteur Hadra n'est pas installé. Téléchargez le modèle (~63 Mo) d'abord." }
            piperPhonemizeInitialize(context)
            val config = OfflineTtsConfig(
                model = OfflineTtsModelConfig(
                    vits = OfflineTtsVitsModelConfig(
                        model = modelFile.absolutePath,
                        tokens = tokensFile.absolutePath,
                        dataDir = "",
                        noiseScale = 0.667f,
                        noiseScaleW = 0.8f,
                        lengthScale = (1f / speed.coerceIn(0.65f, 1.45f))
                    ),
                    numThreads = 2,
                    debug = false,
                    provider = "cpu"
                ),
                maxNumSentences = 1
            )
            val tts = OfflineTts(config = config)
            try {
                val audio = tts.generate(text, sid = 0, speed = 1.0f)
                output.parentFile?.mkdirs()
                check(audio.sampleRate() > 0) { "Le moteur n'a pas produit de fréquence audio valide." }
                audio.save(output.absolutePath)
                check(output.exists() && output.length() > 44) { "La génération WAV a échoué." }
                output
            } finally {
                tts.free()
            }
        }

    private fun download(
        url: String,
        destination: File,
        progress: (Long, Long) -> Unit = { _, _ -> }
    ) {
        val connection = URL(url).openConnection().apply {
            connectTimeout = 20_000
            readTimeout = 90_000
            setRequestProperty("User-Agent", "SawtDZ-Android/1.0")
        }
        connection.getInputStream().use { input ->
            FileOutputStream(destination).use { output ->
                val buffer = ByteArray(64 * 1024)
                var total = 0L
                val expected = connection.contentLengthLong
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    output.write(buffer, 0, read)
                    total += read
                    progress(total, expected)
                }
                output.fd.sync()
                if (expected > 0) require(total == expected) { "Téléchargement incomplet." }
            }
        }
    }
}
