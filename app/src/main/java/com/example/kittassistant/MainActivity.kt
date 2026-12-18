package com.example.kittassistant

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import java.util.Locale
import okhttp3.Call

private const val PREFS_NAME = "ai_prefs"
private const val KEY_API = "api_key"

private fun Context.getSavedApiKey(): String =
    getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_API, "") ?: ""

private fun detectaIaAtiva(key: String): String = when {
    key.startsWith("AIza") || key.startsWith("AQ.") -> "Google Gemini AI"
    key.startsWith("sk-") -> "OpenAI"
    key.isNotBlank() -> "Formato de chave não reconhecido"
    else -> "Nenhuma configurada"
}

class MainActivity : AppCompatActivity() {

    private lateinit var tvActiveAiStatus: TextView
    private lateinit var btnApiKeyConfig: MaterialButton
    private lateinit var tvResultado: TextView
    private lateinit var btnOuvir: Button
    private lateinit var requestAudioPermission: ActivityResultLauncher<String>
    private lateinit var speechResult: ActivityResultLauncher<Intent>

    private val assistantClient = AiAssistantClient()
    private var activeRequest: Call? = null
    private var textToSpeech: TextToSpeech? = null
    private var textToSpeechReady = false
    private var pendingSpeech: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvActiveAiStatus = findViewById(R.id.tvActiveAiStatus)
        btnApiKeyConfig = findViewById(R.id.btnApiKeyConfig)
        tvResultado = findViewById(R.id.tvResultado)
        btnOuvir = findViewById(R.id.btnOuvir)

        requestAudioPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                startSpeechRecognition()
            } else {
                tvResultado.text = "A permissão do microfone é necessária para falar com o KITT."
            }
        }
        speechResult = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            setBusy(false)
            if (result.resultCode != Activity.RESULT_OK) {
                tvResultado.text = "Não consegui entender. Toque em Ouvir e tente novamente."
                return@registerForActivityResult
            }

            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spokenText.isBlank()) {
                tvResultado.text = "Não reconheci a fala. Tente novamente."
                return@registerForActivityResult
            }

            askAssistant(spokenText)
        }

        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val languageStatus = textToSpeech?.setLanguage(Locale.forLanguageTag("pt-BR"))
                textToSpeechReady = languageStatus != TextToSpeech.LANG_MISSING_DATA &&
                    languageStatus != TextToSpeech.LANG_NOT_SUPPORTED
                if (textToSpeechReady) pendingSpeech?.let(::speak)
            }
        }

        atualizarStatusIa()

        btnApiKeyConfig.setOnClickListener {
            startActivity(Intent(this, ApiSettingsActivity::class.java))
        }

        btnOuvir.setOnClickListener {
            val apiKey = getSavedApiKey()
            if (apiKey.isBlank()) {
                Toast.makeText(this, "Configure uma API Key primeiro.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!apiKey.startsWith("AIza") && !apiKey.startsWith("AQ.") && !apiKey.startsWith("sk-")) {
                tvResultado.text = "Chave não reconhecida. Configure uma chave Gemini ou OpenAI."
                return@setOnClickListener
            }

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                startSpeechRecognition()
            } else {
                requestAudioPermission.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        atualizarStatusIa()
    }

    override fun onDestroy() {
        activeRequest?.cancel()
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        super.onDestroy()
    }

    private fun startSpeechRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Fale com o KITT")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }

        try {
            setBusy(true, "Fale com o KITT…")
            speechResult.launch(intent)
        } catch (_: android.content.ActivityNotFoundException) {
            setBusy(false)
            tvResultado.text = "O reconhecimento de voz não está disponível neste dispositivo."
        }
    }

    private fun askAssistant(spokenText: String) {
        val apiKey = getSavedApiKey()
        tvResultado.text = "Você: $spokenText\n\nKITT está pensando…"
        setBusy(true, "CONSULTANDO IA…")

        activeRequest = assistantClient.ask(apiKey, spokenText) { answer, error ->
            runOnUiThread {
                activeRequest = null
                if (isFinishing || isDestroyed) return@runOnUiThread

                setBusy(false)
                if (answer != null) {
                    tvResultado.text = "Você: $spokenText\n\nKITT: $answer"
                    speak(answer)
                } else {
                    tvResultado.text = error ?: "Não consegui obter uma resposta. Tente novamente."
                }
            }
        }
    }

    private fun setBusy(busy: Boolean, label: String = "Ouvir") {
        btnOuvir.isEnabled = !busy
        btnOuvir.text = if (busy) label else "Ouvir"
    }

    private fun speak(text: String) {
        if (!textToSpeechReady) {
            pendingSpeech = text
            return
        }
        pendingSpeech = null
        textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "kitt-reply")
    }

    private fun atualizarStatusIa() {
        tvActiveAiStatus.text = "IA Ativa: ${detectaIaAtiva(getSavedApiKey())}"
    }
}
