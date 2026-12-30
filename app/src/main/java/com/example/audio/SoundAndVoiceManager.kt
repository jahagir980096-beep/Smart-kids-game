package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundAndVoiceManager(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null

    @Volatile
    private var ttsReady: Boolean = false
    @Volatile
    private var initializing: Boolean = false
    @Volatile
    private var hasDevanagariVoice: Boolean = false
    @Volatile
    private var activeVoiceLang: String = "en"
    @Volatile
    private var devanagariLangCode: String = "ne"
    @Volatile
    private var pendingUtterance: PendingSpeech? = null

    private data class PendingSpeech(
        val text: String,
        val preferEnglish: Boolean,
        val fallbackEnglish: String?
    )

    private val lastUtteranceTexts = java.util.concurrent.ConcurrentHashMap<String, String>()

    private val _voiceStatusNe = MutableStateFlow("आवाज तयार हुँदैछ...")
    val voiceStatusNe: StateFlow<String> = _voiceStatusNe.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(3))

    var voiceEnabled: Boolean = true
    var soundEnabled: Boolean = true

    private var devanagariVoiceObj: Voice? = null
    private var englishVoiceObj: Voice? = null
    private var hindiVoiceObj: Voice? = null
    private val nepaliLocale = Locale.Builder().setLanguage("ne").setRegion("NP").build()
    private val hindiLocale = Locale.Builder().setLanguage("hi").setRegion("IN").build()

    init {
        initTts()
    }

    private fun isGoogleTtsInstalled(): Boolean {
        return try {
            @Suppress("DEPRECATION")
            appContext.packageManager.getPackageInfo("com.google.android.tts", 0)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun initTts(forceDefaultEngine: Boolean = false) {
        if (initializing) return
        initializing = true
        try {
            val useGoogle = !forceDefaultEngine && isGoogleTtsInstalled()
            val listener = TextToSpeech.OnInitListener { status ->
                initializing = false
                if (status == TextToSpeech.SUCCESS) {
                    configureBestVoice()
                } else if (useGoogle) {
                    // Retry with system default engine if Google TTS binding failed
                    try {
                        tts?.shutdown()
                    } catch (_: Exception) {
                    }
                    tts = null
                    initTts(forceDefaultEngine = true)
                } else {
                    ttsReady = false
                    _voiceStatusNe.value = "फोनमा आवाज (TTS) इन्जिन भेटिएन — TTS सेटिङ जाँच्नुहोस्।"
                }
            }
            tts = if (useGoogle) {
                TextToSpeech(appContext, listener, "com.google.android.tts")
            } else {
                TextToSpeech(appContext, listener)
            }
        } catch (e: Exception) {
            initializing = false
            ttsReady = false
            Log.w(TAG, "TextToSpeech unavailable: ${e.message}")
            _voiceStatusNe.value = "आवाज सेवा उपलब्ध छैन — TTS सेटिङ जाँच्नुहोस्।"
        }
    }

    private fun configureBestVoice() {
        val engine = tts ?: return
        try {
            engine.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
        } catch (_: Exception) {
        }

        val installedVoices: List<Voice> = try {
            engine.voices?.toList().orEmpty()
        } catch (_: Exception) {
            emptyList()
        }

        fun pickBestVoice(langCode: String, regionCode: String? = null): Voice? {
            return installedVoices
                .filter { v ->
                    val loc = v.locale ?: return@filter false
                    loc.language.equals(langCode, ignoreCase = true) &&
                        (regionCode == null || loc.country.equals(regionCode, ignoreCase = true)) &&
                        v.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) != true
                }
                .maxByOrNull { v ->
                    var score = v.quality
                    // Strongly prefer offline voices so speech starts immediately with no network wait
                    if (!v.isNetworkConnectionRequired) score += 200
                    if (v.name.contains("neural", ignoreCase = true) ||
                        v.name.contains("natural", ignoreCase = true) ||
                        v.name.contains("wavenet", ignoreCase = true)
                    ) score += 80
                    score
                }
        }

        val bestNe = pickBestVoice("ne", "NP") ?: pickBestVoice("ne")
        val bestHi = pickBestVoice("hi", "IN") ?: pickBestVoice("hi")
        val bestEn = pickBestVoice("en", "IN") ?: pickBestVoice("en", "US") ?: pickBestVoice("en")

        devanagariVoiceObj = bestNe ?: bestHi
        hindiVoiceObj = bestHi
        englishVoiceObj = bestEn

        // Attach runtime fallback listener in case a selected voice errors silently during playback
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                if (utteranceId != null) lastUtteranceTexts.remove(utteranceId)
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                handleTtsError(utteranceId)
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                handleTtsError(utteranceId)
            }
        })

        when {
            bestNe != null -> {
                safeApplyVoice(engine, bestNe, nepaliLocale)
                hasDevanagariVoice = true
                devanagariLangCode = "ne"
                activeVoiceLang = "ne"
                _voiceStatusNe.value = "सक्रिय आवाज: नेपाली (${bestNe.locale} ✓)"
            }
            engine.isLanguageAvailable(nepaliLocale) >= TextToSpeech.LANG_AVAILABLE -> {
                engine.language = nepaliLocale
                hasDevanagariVoice = true
                devanagariLangCode = "ne"
                activeVoiceLang = "ne"
                _voiceStatusNe.value = "सक्रिय आवाज: नेपाली (ne-NP ✓)"
            }
            bestHi != null -> {
                safeApplyVoice(engine, bestHi, hindiLocale)
                hasDevanagariVoice = true
                devanagariLangCode = "hi"
                activeVoiceLang = "hi"
                _voiceStatusNe.value = "सक्रिय आवाज: देवनागरी/हिन्दी (स्पष्ट ✓)"
            }
            engine.isLanguageAvailable(hindiLocale) >= TextToSpeech.LANG_AVAILABLE -> {
                engine.language = hindiLocale
                hasDevanagariVoice = true
                devanagariLangCode = "hi"
                activeVoiceLang = "hi"
                _voiceStatusNe.value = "सक्रिय आवाज: देवनागरी/हिन्दी (hi-IN ✓)"
            }
            bestEn != null -> {
                safeApplyVoice(engine, bestEn, Locale.US)
                hasDevanagariVoice = false
                activeVoiceLang = "en"
                _voiceStatusNe.value = "अङ्ग्रेजी आवाज सक्रिय (नेपाली आवाज थप्न TTS सेटिङ खोल्नुहोस्)।"
            }
            else -> {
                engine.language = Locale.US
                hasDevanagariVoice = false
                activeVoiceLang = "en"
                _voiceStatusNe.value = "आवाज प्याक भेटिएन — TTS सेटिङबाट डाउनलोड गर्नुहोस्।"
            }
        }

        engine.setSpeechRate(if (hasDevanagariVoice) 0.90f else 0.94f)
        engine.setPitch(1.02f)
        ttsReady = true

        checkVolumeStatusHint()

        val queued = pendingUtterance
        if (queued != null) {
            pendingUtterance = null
            speakInternal(queued.text, queued.preferEnglish, queued.fallbackEnglish)
        }
    }

    private fun handleTtsError(utteranceId: String?) {
        val failedText = utteranceId?.let { lastUtteranceTexts.remove(it) } ?: return
        val engine = tts ?: return
        // If Devanagari failed at runtime (e.g., missing network voice), retry in Hindi or English fallback
        if (activeVoiceLang == "ne" && hindiVoiceObj != null) {
            safeApplyVoice(engine, hindiVoiceObj, hindiLocale)
            activeVoiceLang = "hi"
            speakRaw(engine, failedText, "retry_hi_${System.currentTimeMillis()}", storeForRetry = false)
        } else if (activeVoiceLang != "en") {
            safeApplyVoice(engine, englishVoiceObj, Locale.US)
            hasDevanagariVoice = false
            activeVoiceLang = "en"
            val roman = toPronounceableFallback(failedText)
            if (roman.isNotBlank()) {
                speakRaw(engine, roman, "retry_en_${System.currentTimeMillis()}", storeForRetry = false)
            }
        }
    }

    private fun safeApplyVoice(engine: TextToSpeech, voice: Voice?, fallbackLocale: Locale) {
        try {
            if (voice != null) {
                engine.voice = voice
            } else {
                engine.language = fallbackLocale
            }
        } catch (_: Exception) {
            try {
                engine.language = fallbackLocale
            } catch (_: Exception) {
            }
        }
    }

    private fun checkVolumeStatusHint() {
        try {
            val am = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            val vol = am.getStreamVolume(AudioManager.STREAM_MUSIC)
            if (vol == 0) {
                _voiceStatusNe.value = "⚠️ मोबाइलको Media Volume शून्य (0) छ — आवाज बढाउनुहोस्!"
            }
        } catch (_: Exception) {
        }
    }

    /** Bilingual smart speak entrypoint: plays English voice in EN mode, Nepali/Hindi in NE mode. */
    fun speak(neText: String, enText: String? = null, isEnglish: Boolean = false) {
        if (!voiceEnabled) return
        if (isEnglish && !enText.isNullOrBlank()) {
            speakInternal(enText, preferEnglish = true, fallbackEnglish = enText)
        } else {
            speakInternal(neText, preferEnglish = false, fallbackEnglish = enText)
        }
    }

    fun speakNepali(text: String) {
        if (!voiceEnabled || text.isBlank()) return
        speakInternal(text, preferEnglish = false, fallbackEnglish = null)
    }

    private fun speakInternal(rawText: String, preferEnglish: Boolean, fallbackEnglish: String?) {
        val cleanText = cleanForSpeech(rawText)
        if (cleanText.isBlank()) return

        if (!ttsReady || tts == null) {
            pendingUtterance = PendingSpeech(cleanText, preferEnglish, fallbackEnglish)
            if (!initializing) initTts()
            return
        }

        val engine = tts ?: return
        val containsDevanagari = cleanText.any { it in '\u0900'..'\u097F' }

        val textToSpeak: String
        if (preferEnglish || !containsDevanagari) {
            safeApplyVoice(engine, englishVoiceObj, Locale.US)
            activeVoiceLang = "en"
            engine.setSpeechRate(0.95f)
            textToSpeak = cleanText
        } else if (hasDevanagariVoice) {
            val targetLocale = if (devanagariLangCode == "ne") nepaliLocale else hindiLocale
            safeApplyVoice(engine, devanagariVoiceObj, targetLocale)
            activeVoiceLang = devanagariLangCode
            engine.setSpeechRate(0.92f)
            textToSpeak = cleanText
        } else {
            // Never silently stay mute! Fall back to English label or pronounceable Devanagari transliteration.
            safeApplyVoice(engine, englishVoiceObj, Locale.US)
            activeVoiceLang = "en"
            engine.setSpeechRate(0.94f)
            textToSpeak = fallbackEnglish?.let { cleanForSpeech(it) }?.takeIf { it.isNotBlank() }
                ?: toPronounceableFallback(cleanText)
        }

        if (textToSpeak.isBlank()) return
        val id = "playzone_${System.currentTimeMillis()}"
        lastUtteranceTexts[id] = cleanText
        val ok = speakRaw(engine, textToSpeak, id, storeForRetry = true)
        if (!ok && fallbackEnglish != null && textToSpeak != fallbackEnglish) {
            safeApplyVoice(engine, englishVoiceObj, Locale.US)
            speakRaw(engine, cleanForSpeech(fallbackEnglish), "fb_${System.currentTimeMillis()}", storeForRetry = false)
        }
    }

    private fun speakRaw(engine: TextToSpeech, text: String, id: String, storeForRetry: Boolean): Boolean {
        return try {
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
                putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
            }
            val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, id)
            if (result == TextToSpeech.ERROR) {
                if (storeForRetry) lastUtteranceTexts.remove(id)
                false
            } else {
                true
            }
        } catch (e: Exception) {
            Log.w(TAG, "TTS speak failed: ${e.message}")
            if (storeForRetry) lastUtteranceTexts.remove(id)
            false
        }
    }

    fun testVoice() {
        checkVolumeStatusHint()
        // Immediate musical feedback so user confirms speaker output works even while TTS warms up
        val prevSound = soundEnabled
        soundEnabled = true
        playCorrectSound()
        soundEnabled = prevSound

        val prevVoice = voiceEnabled
        voiceEnabled = true
        if (!ttsReady || tts == null) {
            initTts()
            pendingUtterance = PendingSpeech(
                text = if (hasDevanagariVoice) "नमस्ते! स्मार्ट किड्स गेमको आवाज ठीकसँग काम गरिरहेको छ।"
                else "Hello! Voice is working clearly in Smart Kids Game!",
                preferEnglish = !hasDevanagariVoice,
                fallbackEnglish = "Hello! Voice is working clearly in Smart Kids Game!"
            )
        } else if (hasDevanagariVoice) {
            speakInternal(
                rawText = "नमस्ते! म तपाईंको स्मार्ट किड्स गेम साथी हुँ। आवाज ठीकसँग काम गरिरहेको छ!",
                preferEnglish = false,
                fallbackEnglish = "Hello! Voice is working clearly in Smart Kids Game!"
            )
        } else {
            speakInternal(
                rawText = "Hello! Voice is working clearly in Smart Kids Game!",
                preferEnglish = true,
                fallbackEnglish = null
            )
        }
        voiceEnabled = prevVoice
    }

    /** Basic Devanagari → Latin transliteration fallback so phones without Nepali TTS are NEVER silent. */
    private fun toPronounceableFallback(text: String): String {
        val map = mapOf(
            'अ' to "a", 'आ' to "aa", 'इ' to "i", 'ई' to "ee", 'उ' to "u", 'ऊ' to "oo",
            'ए' to "e", 'ऐ' to "ai", 'ओ' to "o", 'औ' to "au",
            'क' to "ka", 'ख' to "kha", 'ग' to "ga", 'घ' to "gha", 'ङ' to "nga",
            'च' to "cha", 'छ' to "chha", 'ज' to "ja", 'झ' to "jha", 'ञ' to "nya",
            'ट' to "ta", 'ठ' to "tha", 'ड' to "da", 'ढ' to "dha", 'ण' to "na",
            'त' to "ta", 'थ' to "tha", 'द' to "da", 'ध' to "dha", 'न' to "na",
            'प' to "pa", 'फ' to "pha", 'ब' to "ba", 'भ' to "bha", 'म' to "ma",
            'य' to "ya", 'र' to "ra", 'ल' to "la", 'व' to "wa",
            'श' to "sha", 'ष' to "sha", 'स' to "sa", 'ह' to "ha",
            'ा' to "a", 'ि' to "i", 'ी' to "ee", 'ु' to "u", 'ू' to "oo",
            'े' to "e", 'ै' to "ai", 'ो' to "o", 'ौ' to "au",
            'ं' to "n", 'ँ' to "n", '्' to "", '।' to ". ",
            '०' to "0", '१' to "1", '२' to "2", '३' to "3", '४' to "4",
            '५' to "5", '६' to "6", '७' to "7", '८' to "8", '९' to "9",
        )
        val sb = StringBuilder(text.length * 2)
        for (ch in text) {
            sb.append(map[ch] ?: ch)
        }
        return sb.toString().replace(Regex("\\s+"), " ").trim()
    }

    /** Strip emojis and decorative punctuation so TTS speaks cleanly without reading symbol names. */
    private fun cleanForSpeech(raw: String): String {
        val sb = StringBuilder(raw.length)
        var i = 0
        while (i < raw.length) {
            val cp = raw.codePointAt(i)
            val charCount = Character.charCount(cp)
            val keep = cp in 0x0900..0x097F || // Devanagari
                cp in 0x0020..0x007E ||       // Basic Latin & punctuation
                cp == 0x2013 || cp == 0x2014 || cp == 0x0964
            if (keep) sb.appendCodePoint(cp)
            else sb.append(' ')
            i += charCount
        }
        return sb.toString()
            .replace("•", ", ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private val correctPcm: ShortArray by lazy {
        synthesizeMelodicNotes(
            listOf(
                ToneNote(523.25, 80, 0.72f),
                ToneNote(659.25, 85, 0.78f),
                ToneNote(783.99, 140, 0.84f),
            ),
            decayRate = 5.5
        )
    }
    private val wrongPcm: ShortArray by lazy {
        synthesizeMelodicNotes(
            listOf(
                ToneNote(311.13, 95, 0.68f),
                ToneNote(233.08, 130, 0.66f),
            ),
            decayRate = 5.2
        )
    }
    private val celebrationPcm: ShortArray by lazy {
        synthesizeMelodicNotes(
            listOf(
                ToneNote(523.25, 75, 0.74f),
                ToneNote(659.25, 75, 0.78f),
                ToneNote(783.99, 85, 0.82f),
                ToneNote(1046.50, 240, 0.88f),
            ),
            decayRate = 4.2
        )
    }
    private val tapPcm: ShortArray by lazy {
        synthesizeMelodicNotes(listOf(ToneNote(720.0, 42, 0.60f)), decayRate = 12.0)
    }
    private val diceRollPcm: ShortArray by lazy {
        synthesizeMelodicNotes(
            listOf(
                ToneNote(420.0, 32, 0.70f),
                ToneNote(560.0, 28, 0.66f),
                ToneNote(480.0, 30, 0.74f),
                ToneNote(640.0, 34, 0.78f),
                ToneNote(820.0, 55, 0.82f),
            ),
            gapMs = 18.0,
            decayRate = 14.0
        )
    }
    private val tokenStepPcm: ShortArray by lazy {
        synthesizeMelodicNotes(
            listOf(
                ToneNote(587.33, 55, 0.72f),
                ToneNote(783.99, 70, 0.76f),
            ),
            gapMs = 6.0,
            decayRate = 9.0
        )
    }
    private val capturePcm: ShortArray by lazy {
        synthesizeMelodicNotes(
            listOf(
                ToneNote(392.00, 55, 0.76f),
                ToneNote(587.33, 60, 0.80f),
                ToneNote(880.00, 110, 0.86f),
                ToneNote(1174.66, 150, 0.88f),
            ),
            gapMs = 8.0,
            decayRate = 5.0
        )
    }

    @Volatile
    private var lastTapMillis: Long = 0L

    fun playCorrectSound() {
        if (!soundEnabled) return
        scope.launch { playPcm(correctPcm) }
    }

    fun playWrongSound() {
        if (!soundEnabled) return
        scope.launch { playPcm(wrongPcm) }
    }

    fun playCelebrationSound() {
        if (!soundEnabled) return
        scope.launch { playPcm(celebrationPcm) }
    }

    fun playDiceRollSound() {
        if (!soundEnabled) return
        scope.launch { playPcm(diceRollPcm) }
    }

    fun playTokenStepSound() {
        if (!soundEnabled) return
        scope.launch { playPcm(tokenStepPcm) }
    }

    fun playCaptureSound() {
        if (!soundEnabled) return
        scope.launch { playPcm(capturePcm) }
    }

    fun playTapSound() {
        if (!soundEnabled) return
        val now = System.currentTimeMillis()
        if (now - lastTapMillis < 35L) return
        lastTapMillis = now
        scope.launch { playPcm(tapPcm) }
    }

    private data class ToneNote(
        val freqHz: Double,
        val durationMs: Int,
        val amplitude: Float,
    )

    private fun synthesizeMelodicNotes(
        notes: List<ToneNote>,
        gapMs: Double = 10.0,
        decayRate: Double = 6.0,
    ): ShortArray {
        val sampleRate = 22050
        val gapSamples = (sampleRate * (gapMs / 1000.0)).toInt()
        val totalSamples = notes.sumOf { (sampleRate * (it.durationMs / 1000.0)).toInt() + gapSamples }
        if (totalSamples <= 0) return ShortArray(0)

        val pcm = ShortArray(totalSamples)
        var offset = 0
        for (note in notes) {
            val count = (sampleRate * (note.durationMs / 1000.0)).toInt()
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val attack = if (i < 50) i / 50.0 else 1.0
                val decay = exp(-t * decayRate)
                val env = attack * decay
                val fundamental = sin(2.0 * PI * note.freqHz * t)
                val harmonic2 = 0.28 * sin(2.0 * PI * note.freqHz * 2.0 * t)
                val harmonic3 = 0.10 * sin(2.0 * PI * note.freqHz * 3.0 * t)
                val normalized = (fundamental + harmonic2 + harmonic3) / 1.38
                val sample = normalized * env * note.amplitude * Short.MAX_VALUE
                pcm[offset + i] = sample.toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }
            offset += count + gapSamples
        }
        return pcm
    }

    private suspend fun playPcm(pcm: ShortArray) {
        if (pcm.isEmpty()) return
        val sampleRate = 22050
        var track: AudioTrack? = null
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(pcm.size * 2)

            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            if (track.state != AudioTrack.STATE_INITIALIZED) {
                Log.w(TAG, "AudioTrack not initialized")
                return
            }

            track.setVolume(AudioTrack.getMaxVolume())
            val written = track.write(pcm, 0, pcm.size)
            if (written <= 0) {
                Log.w(TAG, "AudioTrack write returned $written")
                return
            }
            track.play()
            // Keep trailing buffer alive so short taps & chimes finish outputting on hardware speakers
            kotlinx.coroutines.delay((pcm.size * 1000L / sampleRate) + 140L)
        } catch (e: Exception) {
            Log.w(TAG, "AudioTrack chime skipped: ${e.message}")
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Exception) {
            }
        }
    }

    fun release() {
        scope.cancel()
        lastUtteranceTexts.clear()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        ttsReady = false
    }

    companion object {
        private const val TAG = "SoundAndVoiceManager"
    }
}
