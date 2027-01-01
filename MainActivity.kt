package com.dhaval.aiassistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private var speech: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private lateinit var status: TextView
    private lateinit var transcript: TextView
    private var listening = false
    private var awaitingCommand = false
    private var language = "gu-IN"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildUi()
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 44)
        }
        status.text = "તૈયાર છે. Start Listening દબાવો અને કહો: Hey Dhaval"
    }

    private fun buildUi() {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 48, 28, 24)
            setBackgroundColor(0xFFF4F8F5.toInt())
        }
        val heading = TextView(this).apply {
            text = "DHAVAL AI ASSISTANT"
            textSize = 24f
            setTextColor(0xFF145C3A.toInt())
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            textSize = 17f; gravity = Gravity.CENTER
            setTextColor(0xFF25352B.toInt()); setPadding(8, 28, 8, 20)
        }
        val start = Button(this).apply {
            text = "Start Listening"; setOnClickListener { startListening() }
        }
        val stop = Button(this).apply {
            text = "Stop"; setOnClickListener { stopListening(); say("Listening બંધ કર્યું.") }
        }
        val gu = Button(this).apply {
            text = "ગુજરાતી"; setOnClickListener { language = "gu-IN"; say("ગુજરાતી ભાષા પસંદ કરી.") }
        }
        val hi = Button(this).apply {
            text = "हिन्दी"; setOnClickListener { language = "hi-IN"; say("हिन्दी भाषा चुनी गई.") }
        }
        transcript = TextView(this).apply {
            text = "અહીં તમારી વાત દેખાશે."; textSize = 16f
            setTextColor(0xFF26352B.toInt()); setPadding(12, 20, 12, 20)
        }
        outer.addView(heading)
        outer.addView(status)
        outer.addView(start)
        outer.addView(stop)
        outer.addView(gu)
        outer.addView(hi)
        outer.addView(transcript)
        setContentView(ScrollView(this).apply { addView(outer) })
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "આ મોબાઇલમાં Speech Recognition ઉપલબ્ધ નથી."
            return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 44); return
        }
        listening = true
        awaitingCommand = false
        if (speech == null) speech = SpeechRecognizer.createSpeechRecognizer(this)
        speech?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { status.text = "સાંભળું છું… કહો: Hey Dhaval" }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) { if (listening) restartListening() }
            override fun onResults(results: Bundle?) {
                val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                handleSpeech(words)
                if (listening) restartListening()
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        restartListening()
    }

    private fun restartListening() {
        if (!listening) return
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }
            speech?.startListening(intent)
        } catch (_: Exception) {
            status.text = "માઇક્રોફોન શરૂ ન થયો. ફરી Start Listening દબાવો."
        }
    }

    private fun handleSpeech(raw: String) {
        if (raw.isBlank()) return
        transcript.text = "તમે કહ્યું: $raw"
        val s = raw.lowercase(Locale.ROOT)
        val wake = s.contains("hey dhaval") || s.contains("હે ધવલ") ||
                   s.contains("હે ધવાલ") || s.contains("हे धवल")
        if (!awaitingCommand && wake) {
            awaitingCommand = true
            say("જી, બોલો. શું કામ કરું?")
            status.text = "Wake word મળ્યો. હવે કમાન્ડ આપો."
            return
        }
        if (!awaitingCommand) {
            status.text = "Wake word માટે રાહ જોઉં છું: Hey Dhaval"
            return
        }
        awaitingCommand = false
        runCommand(s)
    }

    private fun runCommand(command: String) {
        when {
            command.contains("whatsapp") || command.contains("વોટ્સએપ") || command.contains("व्हाट्सएप") -> {
                openApp("com.whatsapp", "WhatsApp")
            }
            command.contains("youtube") || command.contains("યુટ્યુબ") || command.contains("यूट्यूब") -> {
                openApp("com.google.android.youtube", "YouTube")
            }
            command.contains("maps") || command.contains("નકશો") || command.contains("मैप") -> {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=")))
                say("Google Maps ખોલી રહ્યો છું.")
            }
            command.contains("settings") || command.contains("સેટિંગ") || command.contains("सेटिंग") -> {
                startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
                say("Settings ખોલી રહ્યું છું.")
            }
            command.contains("volume down") || command.contains("વોલ્યુમ ઓછું") || command.contains("आवाज़ कम") -> {
                val audio = getSystemService(AUDIO_SERVICE) as android.media.AudioManager
                audio.adjustVolume(android.media.AudioManager.ADJUST_LOWER, android.media.AudioManager.FLAG_SHOW_UI)
                say("વોલ્યુમ ઓછું કર્યું.")
            }
            command.contains("volume up") || command.contains("વોલ્યુમ વધારો") || command.contains("आवाज़ बढ़ाओ") -> {
                val audio = getSystemService(AUDIO_SERVICE) as android.media.AudioManager
                audio.adjustVolume(android.media.AudioManager.ADJUST_RAISE, android.media.AudioManager.FLAG_SHOW_UI)
                say("વોલ્યુમ વધાર્યું.")
            }
            else -> say("આ કમાન્ડ હજી ઉમેર્યો નથી. તમે WhatsApp, YouTube, Maps અથવા Settings ખોલવાનું કહી શકો છો.")
        }
        status.text = "કામ પૂર્ણ. ફરી Hey Dhaval બોલો."
    }

    private fun openApp(packageName: String, label: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) {
            startActivity(launch); say("$label ખોલી રહ્યો છું.")
        } else say("$label ઇન્સ્ટોલ કરેલું મળ્યું નથી.")
    }

    private fun say(message: String) {
        status.text = message
        val locale = if (language == "hi-IN") Locale("hi", "IN") else Locale("gu", "IN")
        tts?.language = locale
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "dhaval_reply")
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) {
            tts?.language = Locale("gu", "IN")
        }
    }

    private fun stopListening() {
        listening = false
        awaitingCommand = false
        speech?.stopListening()
        status.text = "Listening બંધ છે."
    }

    override fun onDestroy() {
        stopListening()
        speech?.destroy()
        tts?.shutdown()
        super.onDestroy()
    }
}
