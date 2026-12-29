package com.example.data.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.domain.model.VoiceStyle
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.resume

/**
 * Generates an offline system-voice WAV preview strictly labeled as
 * "Aperçu système Android (non-Daridja)" so users can validate pacing, duration,
 * playback, and WAV export even before connecting a real Daridja backend.
 * Never claims to be Algerian Daridja neural synthesis.
 */
class SystemPreviewSynthesizer(private val context: Context) {

    sealed interface Result {
        data class Success(val file: File, val localeLabel: String) : Result
        data class Failure(val reason: String) : Result
    }

    suspend fun synthesizeToWav(
        text: String,
        outputFile: File,
        style: VoiceStyle,
        speed: Float
    ): Result {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) {
            return Result.Failure("Le texte du script est vide.")
        }

        val outcome = withTimeoutOrNull(25_000L) {
            suspendCancellableCoroutine<Result> { cont ->
                var ttsRef: TextToSpeech? = null
                val utteranceId = "beautizy_${UUID.randomUUID()}"

                val cleanup: () -> Unit = {
                    runCatching {
                        ttsRef?.stop()
                        ttsRef?.shutdown()
                    }
                    ttsRef = null
                }

                cont.invokeOnCancellation { cleanup() }

                val listener = TextToSpeech.OnInitListener { status ->
                    val tts = ttsRef
                    if (status != TextToSpeech.SUCCESS || tts == null) {
                        cleanup()
                        if (cont.isActive) {
                            cont.resume(
                                Result.Failure(
                                    "La synthèse système Android n'est pas disponible sur cet appareil. Connectez un backend Daridja dans l'onglet Moteur."
                                )
                            )
                        }
                        return@OnInitListener
                    }

                    val containsArabic = cleanText.any { it in '\u0600'..'\u06FF' }
                    val candidateLocales = if (containsArabic) {
                        listOf(
                            Locale.forLanguageTag("ar-DZ"),
                            Locale.forLanguageTag("ar-MA"),
                            Locale.forLanguageTag("ar"),
                            Locale.FRENCH
                        )
                    } else {
                        listOf(Locale.FRANCE, Locale.FRENCH, Locale.getDefault())
                    }

                    var chosenLocale: Locale? = null
                    for (locale in candidateLocales) {
                        val availability = tts.isLanguageAvailable(locale)
                        if (availability >= TextToSpeech.LANG_AVAILABLE) {
                            tts.language = locale
                            chosenLocale = locale
                            break
                        }
                    }

                    val localeLabel = chosenLocale?.displayName ?: "Système par défaut"
                    val pitch = when (style) {
                        VoiceStyle.ELEGANTE -> 0.96f
                        VoiceStyle.CHALEUREUSE -> 1.03f
                        VoiceStyle.DYNAMIQUE -> 1.10f
                        VoiceStyle.HOMME_PRO -> 0.80f
                    }
                    tts.setPitch(pitch)
                    tts.setSpeechRate(speed.coerceIn(0.6f, 1.5f))

                    tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(id: String?) = Unit

                        override fun onDone(id: String?) {
                            if (id == utteranceId && cont.isActive) {
                                cleanup()
                                if (outputFile.exists() && outputFile.length() > 44L) {
                                    cont.resume(Result.Success(outputFile, localeLabel))
                                } else {
                                    cont.resume(
                                        Result.Failure("Fichier WAV d'aperçu vide. Vérifiez la voix système installée.")
                                    )
                                }
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(id: String?) {
                            if (id == utteranceId && cont.isActive) {
                                cleanup()
                                cont.resume(
                                    Result.Failure("Échec de l'export WAV système Android.")
                                )
                            }
                        }

                        override fun onError(id: String?, errorCode: Int) {
                            if (id == utteranceId && cont.isActive) {
                                cleanup()
                                cont.resume(
                                    Result.Failure("Erreur synthèse système (code $errorCode).")
                                )
                            }
                        }
                    })

                    outputFile.parentFile?.mkdirs()
                    val params = Bundle().apply {
                        putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
                    }
                    val enqueue = tts.synthesizeToFile(cleanText, params, outputFile, utteranceId)
                    if (enqueue != TextToSpeech.SUCCESS) {
                        cleanup()
                        if (cont.isActive) {
                            cont.resume(
                                Result.Failure("Impossible de lancer l'aperçu système Android.")
                            )
                        }
                    }
                }

                ttsRef = TextToSpeech(context.applicationContext, listener)
            }
        }

        return outcome ?: Result.Failure("Délai dépassé lors de la génération d'aperçu système.")
    }
}
