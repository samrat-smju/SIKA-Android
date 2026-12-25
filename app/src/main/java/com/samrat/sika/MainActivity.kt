package com.samrat.sika

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.samrat.sika.ui.SikaApp
import com.samrat.sika.ui.SikaTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: SikaViewModel by viewModels()
    private var textToSpeech: TextToSpeech? = null
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        textToSpeech = TextToSpeech(this) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) textToSpeech?.language = Locale.US
        }

        setContent {
            val settings by viewModel.settings.collectAsState()
            SikaTheme(themeMode = settings.themeMode, accent = settings.accent) {
                SikaApp(viewModel = viewModel, settings = settings, onSpeak = ::speak)
            }
        }
    }

    private fun speak(text: String) {
        if (!ttsReady || text.isBlank()) return
        textToSpeech?.speak(text.take(2_500), TextToSpeech.QUEUE_FLUSH, null, "sika-response")
    }

    override fun onDestroy() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        super.onDestroy()
    }
}
