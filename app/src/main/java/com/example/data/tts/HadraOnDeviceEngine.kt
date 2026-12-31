package com.example.data.tts

import android.content.Context
import com.github.csukuangfj.piper.phonemize.piperPhonemizeInitialize
import com.github.csukuangfj.piper.phonemize.piperPhonemizeText
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig
import com.k2fsa.sherpa.onnx.GenerationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * First real on-device Algerian Darja engine.
 * Model is fetched once from the author's Hugging Face repository, then inference is offline.
 * Model/config are kept in app-private storage; never silently falls back to Android TTS.
 */
class HadraOnDeviceEngine(private val context: Context) {
    companion object {
        const val MODEL_ID = "hadra_tts_piper"
        const val MODEL_BYTES_APPROX = 63_400_000L
        private const val MIN_MODEL_BYTES = 50_000_000L
    }

    private val modelDir = File(context.filesDir, "hadra-darja").apply { mkdirs() }
    private val modelFile = File(modelDir, "model.onnx")
    private val tokensFile = File(modelDir, "tokens.txt")

    suspend fun isModelInstalled(): Boolean = withContext(Dispatchers.IO) {
        modelFile.exists() && modelFile.length() >= MIN_MODEL_BYTES && tokensFile.exists()
    }

    /**
     * The CI-produced APK bundles the verified upstream model and Sherpa token table.
     * First use copies them to app-private files so native inference can read paths.
     * No Internet is required for install or subsequent synthesis.
     */
    suspend fun installModel(onProgress: (Long, Long) -> Unit = { _, _ -> }) =
        withContext(Dispatchers.IO) {
            if (isModelInstalled()) return@withContext
            val partialModel = File(modelDir, "model.onnx.part")
            val partialTokens = File(modelDir, "tokens.txt.part")
            try {
                copyAsset("hadra/model.onnx", partialModel) { bytes -> onProgress(bytes, MODEL_BYTES_APPROX) }
                require(partialModel.length() >= MIN_MODEL_BYTES) {
                    "Le modèle Hadra n'est pas inclus dans cet APK ou il est incomplet. Installez l'APK CI avec le modèle."
                }
                copyAsset("hadra/tokens.txt", partialTokens) { }
                require(partialTokens.length() > 0L) { "Table de phonèmes Hadra vide." }
                check(partialModel.renameTo(modelFile)) { "Impossible de finaliser le modèle ONNX." }
                check(partialTokens.renameTo(tokensFile)) { "Impossible de finaliser la table de phonèmes." }
            } catch (e: Exception) {
                partialModel.delete()
                partialTokens.delete()
                throw e
            }
        }

    private fun copyAsset(assetName: String, destination: File, progress: (Long) -> Unit) {
        context.assets.open(assetName).use { input ->
            destination.outputStream().use { output ->
                val buffer = ByteArray(64 * 1024)
                var total = 0L
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    output.write(buffer, 0, read)
                    total += read
                    progress(total)
                }
                output.flush()
            }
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
                val phonemized = piperPhonemizeText(text, tts.lang().ifBlank { "ar" })
                    ?: error("La phonémisation Daridja a échoué.")
                val phonemeCodepoints = try {
                    Array(phonemized.numSentences) { index -> phonemized.getPhonemes(index) }
                } finally {
                    phonemized.close()
                }
                val generation = GenerationConfig().apply {
                    sid = 0
                    speed = 1.0f
                    this.phonemeCodepoints = phonemeCodepoints
                }
                val audio = tts.generateWithConfig("", generation)
                output.parentFile?.mkdirs()
                check(audio.sampleRate > 0) { "Le moteur n'a pas produit de fréquence audio valide." }
                check(audio.save(output.absolutePath)) { "Échec d'écriture du WAV généré." }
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
