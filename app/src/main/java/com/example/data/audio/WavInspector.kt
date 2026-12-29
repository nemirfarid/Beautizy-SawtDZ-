package com.example.data.audio

import java.io.File
import java.io.RandomAccessFile
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class WavMetadata(
    val isValidWav: Boolean,
    val sampleRate: Int,
    val channels: Int,
    val bitsPerSample: Int,
    val durationMs: Long,
    val fileSizeBytes: Long,
    val waveformPeaks: List<Float>
)

object WavInspector {

    fun inspect(file: File, barCount: Int = 56): WavMetadata {
        if (!file.exists() || file.length() < 44L) {
            return fallback(file.length(), barCount)
        }

        return try {
            RandomAccessFile(file, "r").use { raf ->
                val header = ByteArray(12)
                if (raf.read(header) != 12) return fallback(file.length(), barCount)

                val riff = String(header, 0, 4, Charsets.US_ASCII)
                val wave = String(header, 8, 4, Charsets.US_ASCII)
                if (riff != "RIFF" || wave != "WAVE") {
                    return fallback(file.length(), barCount)
                }

                var sampleRate = 22050
                var channels = 1
                var bitsPerSample = 16
                var dataOffset = 44L
                var dataSize = max(0L, file.length() - 44L)

                var pos = 12L
                val chunkHeader = ByteArray(8)
                while (pos + 8 <= file.length()) {
                    raf.seek(pos)
                    if (raf.read(chunkHeader) != 8) break
                    val chunkId = String(chunkHeader, 0, 4, Charsets.US_ASCII)
                    val chunkSize = readLeUInt32(chunkHeader, 4)

                    if (chunkId == "fmt " && chunkSize >= 16) {
                        val fmt = ByteArray(16)
                        raf.read(fmt)
                        channels = max(1, readLeUInt16(fmt, 2))
                        sampleRate = max(8000, readLeUInt32(fmt, 4).toInt())
                        bitsPerSample = max(8, readLeUInt16(fmt, 14))
                    } else if (chunkId == "data") {
                        dataOffset = pos + 8
                        dataSize = min(chunkSize, file.length() - dataOffset)
                        break
                    }

                    val paddedSize = chunkSize + (chunkSize % 2L)
                    pos += 8L + max(0L, paddedSize)
                }

                val bytesPerSample = max(1, bitsPerSample / 8)
                val byteRate = max(1L, sampleRate.toLong() * channels * bytesPerSample)
                val durationMs = (dataSize * 1000L) / byteRate

                val peaks = extractPeaks(
                    raf = raf,
                    dataOffset = dataOffset,
                    dataSize = dataSize,
                    bitsPerSample = bitsPerSample,
                    channels = channels,
                    barCount = barCount
                )

                WavMetadata(
                    isValidWav = true,
                    sampleRate = sampleRate,
                    channels = channels,
                    bitsPerSample = bitsPerSample,
                    durationMs = durationMs,
                    fileSizeBytes = file.length(),
                    waveformPeaks = peaks
                )
            }
        } catch (_: Exception) {
            fallback(file.length(), barCount)
        }
    }

    private fun extractPeaks(
        raf: RandomAccessFile,
        dataOffset: Long,
        dataSize: Long,
        bitsPerSample: Int,
        channels: Int,
        barCount: Int
    ): List<Float> {
        if (dataSize <= 0 || barCount <= 0) return List(barCount.coerceAtLeast(1)) { 0.12f }
        val bytesPerFrame = max(1, (bitsPerSample / 8) * channels)
        val totalFrames = max(1L, dataSize / bytesPerFrame)
        val framesPerBar = max(1L, totalFrames / barCount)

        val rawPeaks = FloatArray(barCount)
        val sampleStep = max(1L, framesPerBar / 64L)
        val buffer = ByteArray(bytesPerFrame)

        for (i in 0 until barCount) {
            val barStartFrame = i * framesPerBar
            val barEndFrame = min(totalFrames, barStartFrame + framesPerBar)
            var peak = 0f
            var frame = barStartFrame
            while (frame < barEndFrame) {
                val bytePos = dataOffset + frame * bytesPerFrame
                if (bytePos + bytesPerFrame > raf.length()) break
                raf.seek(bytePos)
                if (raf.read(buffer) == bytesPerFrame) {
                    val sampleAbs = when (bitsPerSample) {
                        16 -> {
                            val lo = buffer[0].toInt() and 0xFF
                            val hi = buffer[1].toInt()
                            val sample = (hi shl 8) or lo
                            abs(sample) / 32768f
                        }
                        8 -> abs((buffer[0].toInt() and 0xFF) - 128) / 128f
                        else -> abs(buffer[0].toInt()) / 128f
                    }
                    if (sampleAbs > peak) peak = sampleAbs
                }
                frame += sampleStep
            }
            rawPeaks[i] = peak
        }

        val maxPeak = rawPeaks.maxOrNull()?.takeIf { it > 0.01f } ?: 1f
        return rawPeaks.map { value ->
            (value / maxPeak).coerceIn(0.08f, 1f)
        }
    }

    private fun readLeUInt16(bytes: ByteArray, offset: Int): Int {
        return (bytes[offset].toInt() and 0xFF) or
            ((bytes[offset + 1].toInt() and 0xFF) shl 8)
    }

    private fun readLeUInt32(bytes: ByteArray, offset: Int): Long {
        return (bytes[offset].toLong() and 0xFFL) or
            ((bytes[offset + 1].toLong() and 0xFFL) shl 8) or
            ((bytes[offset + 2].toLong() and 0xFFL) shl 16) or
            ((bytes[offset + 3].toLong() and 0xFFL) shl 24)
    }

    private fun fallback(fileSizeBytes: Long, barCount: Int): WavMetadata {
        return WavMetadata(
            isValidWav = false,
            sampleRate = 0,
            channels = 1,
            bitsPerSample = 16,
            durationMs = 0L,
            fileSizeBytes = fileSizeBytes,
            waveformPeaks = List(barCount.coerceAtLeast(1)) { 0.14f }
        )
    }
}
