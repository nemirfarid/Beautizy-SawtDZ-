package com.example

import com.example.data.audio.WavInspector
import com.example.domain.daridja.DaridjaNormalizer
import com.example.domain.daridja.ScriptGenerator
import com.example.domain.license.ModelCatalog
import com.example.domain.model.LicenseStatus
import com.example.domain.model.PauseMode
import com.example.domain.model.ScriptCategory
import com.example.domain.model.ScriptLanguageMix
import com.example.domain.model.VoiceStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

class DaridjaStudioUnitTest {

    @Test
    fun normalizer_convertsArabiziAndCurrencyAndBrand() {
        val raw = "rani bzzf content, 2500 DA chez beautisy 58 wilaya!"
        val res = DaridjaNormalizer.normalize(raw, PauseMode.MOYENNES)

        assertTrue(res.normalizedText.contains("راني"))
        assertTrue(res.normalizedText.contains("بزاف"))
        assertTrue(res.normalizedText.contains("2500 دينار"))
        assertTrue(res.normalizedText.contains("BEAUTIZY"))
        assertTrue(res.normalizedText.contains("58 ولاية"))
        assertTrue(res.changes.isNotEmpty())
    }

    @Test
    fun normalizer_emptyInputReturnsCleanEmpty() {
        val res = DaridjaNormalizer.normalize("   ")
        assertEquals("", res.normalizedText)
        assertTrue(res.changes.isEmpty())
    }

    @Test
    fun scriptGenerator_includesProductPromoAndDelivery() {
        val script = ScriptGenerator.generate(
            category = ScriptCategory.SERUM,
            style = VoiceStyle.ELEGANTE,
            languageMix = ScriptLanguageMix.MIX_FR_DZ,
            productName = "Sérum Or 24K",
            promoText = "-20%",
            includeDelivery = true,
            variationIndex = 0
        )
        assertTrue(script.contains("Sérum Or 24K"))
        assertTrue(script.contains("-20%"))
        assertTrue(script.contains("58 wilaya"))
    }

    @Test
    fun modelCatalog_flagsNonCommercialLicensesAccurately() {
        val elHarrachi = ModelCatalog.findById("el_harrachi_lite")
        val hadraPiper = ModelCatalog.findById("hadra_tts_piper")
        val kasbah = ModelCatalog.findById("kasbah_tts_v0")
        val hadraXtts = ModelCatalog.findById("hadra_tts_xtts")

        assertEquals(LicenseStatus.NON_COMMERCIAL_ONLY, elHarrachi.licenseStatus)
        assertEquals(LicenseStatus.NON_COMMERCIAL_ONLY, hadraXtts.licenseStatus)
        assertEquals(LicenseStatus.COMMERCIAL_PERMITTED_WITH_NOTICE, hadraPiper.licenseStatus)
        assertEquals(LicenseStatus.COMMERCIAL_PERMITTED_WITH_NOTICE, kasbah.licenseStatus)
        assertFalse(hadraPiper.supportsVoiceCloning)
        assertTrue(kasbah.supportsVoiceCloning)
    }

    @Test
    fun wavInspector_parsesValidPcm16HeaderAndPeaks() {
        val sampleRate = 16000
        val sampleCount = 16000 // 1 second
        val dataBytes = sampleCount * 2
        val wavFile = File.createTempFile("beautizy_test", ".wav")
        try {
            val buffer = ByteBuffer.allocate(44 + dataBytes).order(ByteOrder.LITTLE_ENDIAN)
            buffer.put("RIFF".toByteArray(Charsets.US_ASCII))
            buffer.putInt(36 + dataBytes)
            buffer.put("WAVE".toByteArray(Charsets.US_ASCII))
            buffer.put("fmt ".toByteArray(Charsets.US_ASCII))
            buffer.putInt(16)
            buffer.putShort(1) // PCM
            buffer.putShort(1) // Mono
            buffer.putInt(sampleRate)
            buffer.putInt(sampleRate * 2)
            buffer.putShort(2)
            buffer.putShort(16)
            buffer.put("data".toByteArray(Charsets.US_ASCII))
            buffer.putInt(dataBytes)
            for (i in 0 until sampleCount) {
                val sample = if (i % 100 < 50) 12000 else -12000
                buffer.putShort(sample.toShort())
            }
            wavFile.writeBytes(buffer.array())

            val meta = WavInspector.inspect(wavFile, barCount = 16)
            assertTrue(meta.isValidWav)
            assertEquals(16000, meta.sampleRate)
            assertEquals(1000L, meta.durationMs)
            assertEquals(16, meta.waveformPeaks.size)
        } finally {
            wavFile.delete()
        }
    }
}
