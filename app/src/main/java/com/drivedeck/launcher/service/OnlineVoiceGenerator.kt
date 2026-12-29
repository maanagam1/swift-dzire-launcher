package com.drivedeck.launcher.service

import android.content.Context
import android.util.Base64
import com.drivedeck.launcher.R
import com.drivedeck.launcher.data.StudioVoiceProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tanh

data class GeneratedVoiceResult(
    val file: File,
    val durationSec: Float,
    val providerLabel: String
)

object OnlineVoiceGenerator {

    private const val TARGET_SR = 24000
    const val GEMINI_MODEL = "gemini-3.8-flash-tts"

    val GEMINI_VOICES = listOf(
        "Charon" to "Deep Informative Male",
        "Orus" to "Firm Bold Male",
        "Alnilam" to "Authoritative Male",
        "Algieba" to "Smooth Warm Male",
        "Fenrir" to "Energetic Male"
    )

    val AZURE_VOICES = listOf(
        "en-IN-PrabhatNeural" to "Prabhat (Exact VMS Voice)",
        "hi-IN-MadhurNeural" to "Madhur (Hindi Male)",
        "en-US-ChristopherNeural" to "Christopher (Deep US)"
    )

    val AZURE_REGIONS = listOf(
        "centralindia",
        "southindia",
        "eastus",
        "westus2",
        "southeastasia"
    )

    suspend fun generateCustomWelcome(
        context: Context,
        provider: StudioVoiceProvider,
        apiKey: String,
        text: String,
        voiceName: String,
        azureRegion: String,
        addVmsChime: Boolean
    ): Result<GeneratedVoiceResult> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanText = text.trim()
            val cleanKey = apiKey.trim()
            require(cleanText.isNotEmpty()) { "Pehle apna welcome message likhein." }
            require(cleanText.length <= 600) { "Message 600 characters se chhota rakhein." }
            require(cleanKey.isNotEmpty()) { "Pehle ${provider.shortLabel} API key enter karein." }

            val rawAudioBytes: ByteArray
            val providerLabel: String

            when (provider) {
                StudioVoiceProvider.AZURE -> {
                    val region = azureRegion.trim().ifEmpty { "centralindia" }
                    val voice = voiceName.ifBlank { "en-IN-PrabhatNeural" }
                    rawAudioBytes = callAzureTts(
                        apiKey = cleanKey,
                        region = region,
                        voiceName = voice,
                        text = cleanText
                    )
                    providerLabel = "Azure ($voice)"
                }
                StudioVoiceProvider.GEMINI -> {
                    val voice = voiceName.ifBlank { "Charon" }
                    rawAudioBytes = callGeminiTts(
                        apiKey = cleanKey,
                        voiceName = voice,
                        text = cleanText
                    )
                    providerLabel = "Gemini 3.8 ($voice)"
                }
            }

            val voiceSamples = decodeWavOrPcmToMonoFloat(rawAudioBytes, TARGET_SR)
            require(voiceSamples.isNotEmpty()) { "Audio response decode nahi ho paya. Dobara try karein." }

            val finalSamples = if (addVmsChime) {
                masterWithVmsChime(context, voiceSamples)
            } else {
                normalizePeak(applyVmsVoiceEq(trimSilence(voiceSamples, 0.007f)), 0.92f)
            }

            val outFile = File(context.filesDir, "custom_studio_welcome.wav")
            writeMono16BitWav(outFile, finalSamples, TARGET_SR)

            GeneratedVoiceResult(
                file = outFile,
                durationSec = finalSamples.size.toFloat() / TARGET_SR.toFloat(),
                providerLabel = providerLabel
            )
        }
    }

    private fun callAzureTts(
        apiKey: String,
        region: String,
        voiceName: String,
        text: String
    ): ByteArray {
        val url = URL("https://$region.tts.speech.microsoft.com/cognitiveservices/v1")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 35_000
            doOutput = true
            setRequestProperty("Ocp-Apim-Subscription-Key", apiKey)
            setRequestProperty("Content-Type", "application/ssml+xml")
            setRequestProperty("X-Microsoft-OutputFormat", "riff-24khz-16bit-mono-pcm")
            setRequestProperty("User-Agent", "DriveDeckLauncher/1.8")
        }

        val lang = if (voiceName.startsWith("hi-IN")) "hi-IN"
        else if (voiceName.startsWith("en-US")) "en-US"
        else "en-IN"

        val ssml = """
            <speak version='1.0' xml:lang='$lang'>
                <voice name='$voiceName'>
                    <prosody rate='-8%' pitch='-4Hz'>${escapeXml(text)}</prosody>
                </voice>
            </speak>
        """.trimIndent()

        conn.outputStream.use { it.write(ssml.toByteArray(Charsets.UTF_8)) }

        val code = conn.responseCode
        if (code !in 200..299) {
            val errBody = runCatching { conn.errorStream?.bufferedReader()?.readText() }.getOrNull().orEmpty()
            conn.disconnect()
            throw IllegalStateException(
                when (code) {
                    401, 403 -> "Azure API key ya region galat hai ($code). Key & region check karein."
                    429 -> "Azure limit cross ho gayi (429). Thodi der baad try karein."
                    else -> "Azure TTS error ($code): ${errBody.take(120)}"
                }
            )
        }

        val bytes = conn.inputStream.use { it.readBytes() }
        conn.disconnect()
        return bytes
    }

    private fun callGeminiTts(
        apiKey: String,
        voiceName: String,
        text: String
    ): ByteArray {
        val url = URL("https://generativelanguage.googleapis.com/v1beta/interactions")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 45_000
            doOutput = true
            setRequestProperty("x-goog-api-key", apiKey)
            setRequestProperty("Content-Type", "application/json")
        }

        val payload = JSONObject().apply {
            put("model", GEMINI_MODEL)
            put(
                "input",
                JSONArray().put(
                    JSONObject().apply {
                        put("type", "user_input")
                        put(
                            "content",
                            JSONArray().put(
                                JSONObject().apply {
                                    put("type", "text")
                                    put("text", text)
                                    put(
                                        "annotations",
                                        JSONArray().put(
                                            JSONObject().apply {
                                                put("type", "speech_metadata")
                                                put(
                                                    "style",
                                                    "calm, deep, authoritative luxury car welcome announcement, measured pace, warm dignified Indian English tone"
                                                )
                                            }
                                        )
                                    )
                                }
                            )
                        )
                    }
                )
            )
            put("response_format", JSONObject().put("type", "audio"))
            put(
                "generation_config",
                JSONObject().put(
                    "speech_config",
                    JSONArray().put(JSONObject().put("voice", voiceName))
                )
            )
        }

        conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }

        val code = conn.responseCode
        val responseText = if (code in 200..299) {
            conn.inputStream.use { it.readBytes().toString(Charsets.UTF_8) }
        } else {
            val err = runCatching { conn.errorStream?.bufferedReader()?.readText() }.getOrNull().orEmpty()
            conn.disconnect()
            throw IllegalStateException(
                when (code) {
                    400, 401, 403 -> "Gemini API key invalid ya model unavailable ($code). AI Studio key check karein."
                    429 -> "Gemini quota limit hit (429). Thodi der baad try karein."
                    else -> "Gemini TTS error ($code): ${err.take(120)}"
                }
            )
        }
        conn.disconnect()

        val root = JSONObject(responseText)
        val steps = root.optJSONArray("steps") ?: throw IllegalStateException("Gemini audio output missing.")
        var lastAudioB64: String? = null
        for (i in 0 until steps.length()) {
            val step = steps.optJSONObject(i) ?: continue
            if (step.optString("type") != "model_output") continue
            val content = step.optJSONArray("content") ?: continue
            for (j in 0 until content.length()) {
                val item = content.optJSONObject(j) ?: continue
                if (item.optString("type") == "audio") {
                    val data = item.optString("data")
                    if (data.isNotBlank()) lastAudioB64 = data
                }
            }
        }
        val b64 = lastAudioB64 ?: throw IllegalStateException("Gemini response me audio data nahi mila.")
        return Base64.decode(b64, Base64.DEFAULT)
    }

    private fun masterWithVmsChime(context: Context, rawVoice: FloatArray): FloatArray {
        val voice = applyVmsVoiceEq(trimSilence(rawVoice, 0.007f))
        val intro = context.resources.openRawResource(R.raw.vms_intro_chime).use { readWavStream(it, TARGET_SR) }
        val outro = context.resources.openRawResource(R.raw.vms_outro_ping).use { readWavStream(it, TARGET_SR) }

        val voiceStart = (1.18f * TARGET_SR).roundToInt()
        val outroStart = voiceStart + voice.size + (0.12f * TARGET_SR).roundToInt()
        val totalLen = max(outroStart + outro.size, voiceStart + voice.size + (1.25f * TARGET_SR).roundToInt())

        val mix = FloatArray(totalLen)
        val invSr = 1.0 / TARGET_SR.toDouble()
        val totalDur = totalLen * invSr

        // Subtle warm OEM cabin harmonic pad
        for (i in 0 until totalLen) {
            val t = i * invSr
            val fadeIn = min(1.0, t / 0.8)
            val fadeOut = min(1.0, (totalDur - t) / 1.2)
            val pad = 0.022 * sin(2 * PI * 65.41 * t) +
                0.015 * sin(2 * PI * 130.81 * t) +
                0.010 * sin(2 * PI * 196.00 * t)
            mix[i] = (pad * fadeIn * fadeOut).toFloat()
        }

        for (i in intro.indices) {
            if (i < mix.size) mix[i] += intro[i] * 0.78f
        }
        for (i in voice.indices) {
            val idx = voiceStart + i
            if (idx < mix.size) mix[idx] += voice[i] * 0.96f
        }
        for (i in outro.indices) {
            val idx = outroStart + i
            if (idx < mix.size) mix[idx] += outro[i] * 0.75f
        }

        // Soft limiter for punchy car door speakers
        var peak = 0.0001f
        for (i in mix.indices) {
            val s = (tanh(mix[i] * 1.18).toFloat() / 0.90f)
            mix[i] = s
            val a = abs(s)
            if (a > peak) peak = a
        }
        val scale = 0.93f / peak
        for (i in mix.indices) {
            mix[i] = (mix[i] * scale).coerceIn(-0.99f, 0.99f)
        }
        return mix
    }

    private fun applyVmsVoiceEq(input: FloatArray): FloatArray {
        if (input.isEmpty()) return input
        // High-pass ~75 Hz + warm low-mid shelf ~260 Hz
        val dt = 1.0 / TARGET_SR.toDouble()
        val rcHp = 1.0 / (2.0 * PI * 75.0)
        val alphaHp = (rcHp / (rcHp + dt)).toFloat()
        val rcLp = 1.0 / (2.0 * PI * 260.0)
        val alphaLp = (dt / (rcLp + dt)).toFloat()

        var prevIn = 0f
        var prevHp = 0f
        var lp = 0f
        val eq = FloatArray(input.size)
        for (i in input.indices) {
            val x = input[i]
            val hp = alphaHp * (prevHp + x - prevIn)
            prevIn = x
            prevHp = hp
            lp += alphaLp * (hp - lp)
            eq[i] = hp * 0.90f + lp * 0.34f
        }

        // Subtle dual-tap classic VMS cabin reflection (26ms + 58ms)
        val d1 = (0.026f * TARGET_SR).roundToInt()
        val d2 = (0.058f * TARGET_SR).roundToInt()
        val out = FloatArray(eq.size + d2 + (0.1f * TARGET_SR).roundToInt())
        for (i in eq.indices) {
            out[i] += eq[i]
            if (i + d1 < out.size) out[i + d1] += eq[i] * 0.11f
            if (i + d2 < out.size) out[i + d2] += eq[i] * 0.055f
        }
        return normalizePeak(out, 0.88f)
    }

    private fun trimSilence(samples: FloatArray, threshold: Float): FloatArray {
        if (samples.isEmpty()) return samples
        var s = 0
        while (s < samples.size && abs(samples[s]) < threshold) s++
        var e = samples.size - 1
        while (e > s && abs(samples[e]) < threshold) e--
        val padStart = (0.06f * TARGET_SR).roundToInt()
        val padEnd = (0.14f * TARGET_SR).roundToInt()
        val safeS = max(0, s - padStart)
        val safeE = min(samples.size, e + padEnd + 1)
        return if (safeS < safeE) samples.copyOfRange(safeS, safeE) else samples
    }

    private fun normalizePeak(samples: FloatArray, target: Float): FloatArray {
        var peak = 0f
        for (s in samples) {
            val a = abs(s)
            if (a > peak) peak = a
        }
        if (peak < 0.001f) return samples
        val scale = target / peak
        return FloatArray(samples.size) { (samples[it] * scale).coerceIn(-1f, 1f) }
    }

    private fun decodeWavOrPcmToMonoFloat(bytes: ByteArray, targetSr: Int): FloatArray {
        if (bytes.size >= 44 && String(bytes, 0, 4) == "RIFF" && String(bytes, 8, 4) == "WAVE") {
            return parseWavBytes(bytes, targetSr)
        }
        // Fallback: treat as raw 16-bit little-endian mono PCM at 24 kHz
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val count = bytes.size / 2
        return FloatArray(count) { buf.getShort(it * 2).toFloat() / 32768f }
    }

    private fun readWavStream(input: InputStream, targetSr: Int): FloatArray {
        return parseWavBytes(input.readBytes(), targetSr)
    }

    private fun parseWavBytes(bytes: ByteArray, targetSr: Int): FloatArray {
        if (bytes.size < 44) return FloatArray(0)
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        var audioFormat = 1
        var numChannels = 1
        var sampleRate = targetSr
        var bitsPerSample = 16
        var dataOffset = -1
        var dataSize = 0
        var pos = 12
        while (pos + 8 <= bytes.size) {
            val id = String(bytes, pos, 4)
            val size = buf.getInt(pos + 4)
            val payload = pos + 8
            if (size < 0 || payload > bytes.size) break
            if (id == "fmt " && payload + 16 <= bytes.size) {
                audioFormat = buf.getShort(payload).toInt() and 0xFFFF
                numChannels = (buf.getShort(payload + 2).toInt() and 0xFFFF).coerceAtLeast(1)
                sampleRate = buf.getInt(payload + 4).coerceAtLeast(8000)
                bitsPerSample = buf.getShort(payload + 14).toInt() and 0xFFFF
            } else if (id == "data") {
                dataOffset = payload
                dataSize = min(size, bytes.size - payload)
                break
            }
            pos = payload + size + (size and 1)
        }
        if (dataOffset < 0 || dataSize <= 0) return FloatArray(0)

        val mono = if (audioFormat == 1 && bitsPerSample == 16) {
            val frameBytes = 2 * numChannels
            val frames = dataSize / frameBytes
            FloatArray(frames) { f ->
                var sum = 0f
                val base = dataOffset + f * frameBytes
                for (c in 0 until numChannels) sum += buf.getShort(base + c * 2).toFloat() / 32768f
                sum / numChannels.toFloat()
            }
        } else FloatArray(0)

        if (sampleRate == targetSr || mono.isEmpty()) return mono
        val ratio = sampleRate.toDouble() / targetSr.toDouble()
        val outLen = max(1, (mono.size / ratio).roundToInt())
        return FloatArray(outLen) { i ->
            val sp = i * ratio
            val i0 = sp.toInt().coerceIn(0, mono.lastIndex)
            val i1 = (i0 + 1).coerceIn(0, mono.lastIndex)
            val frac = (sp - i0).toFloat()
            mono[i0] + (mono[i1] - mono[i0]) * frac
        }
    }

    private fun writeMono16BitWav(file: File, samples: FloatArray, sampleRate: Int) {
        val dataSize = samples.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + dataSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16)
            putShort(1.toShort())
            putShort(1.toShort())
            putInt(sampleRate)
            putInt(sampleRate * 2)
            putShort(2.toShort())
            putShort(16.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }
        val pcm = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        for (s in samples) pcm.putShort((s.coerceIn(-1f, 1f) * 32767f).roundToInt().toShort())
        BufferedOutputStream(FileOutputStream(file)).use { out ->
            out.write(header.array())
            out.write(pcm.array())
            out.flush()
        }
    }

    private fun escapeXml(input: String): String =
        input.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
}
