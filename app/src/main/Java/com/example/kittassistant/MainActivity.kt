package com.example.kittassistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var speechRecognizer: SpeechRecognizer
    private lateinit var tvResultado: TextView
    private lateinit var btnOuvir: Button

    // Launcher moderno para pedir a permissão
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startListening()
        } else {
            Toast.makeText(
                this,
                "Permissão de microfone é necessária para reconhecimento de voz",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Certifique-se de ter esse layout

        tvResultado = findViewById(R.id.tvResultado)
        btnOuvir = findViewById(R.id.btnOuvir)

        // Verifica se o dispositivo suporta SpeechRecognizer
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Reconhecimento de voz não disponível neste dispositivo", Toast.LENGTH_LONG).show()
            btnOuvir.isEnabled = false
            return
        }

        // Cria o SpeechRecognizer
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer.setRecognitionListener(createRecognitionListener())

        btnOuvir.setOnClickListener {
            checkPermissionAndStart()
        }
    }

    private fun checkPermissionAndStart() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED -> {
                startListening()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    private fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault()) // ou "pt-BR"
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Fale agora...")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            // Opcional: força o uso do Google
            // putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, false)
        }

        try {
            speechRecognizer.startListening(intent)
            tvResultado.text = "Ouvindo..."
            btnOuvir.isEnabled = false
        } catch (e: Exception) {
            Toast.makeText(this, "Erro ao iniciar reconhecimento: ${e.message}", Toast.LENGTH_SHORT).show()
            btnOuvir.isEnabled = true
        }
    }

    private fun createRecognitionListener(): RecognitionListener {
        return object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                // Pronto para ouvir
            }

            override fun onBeginningOfSpeech() {
                // Começou a falar
            }

            override fun onRmsChanged(rmsdB: Float) {
                // Volume da voz (útil para animações de microfone)
            }

            override fun onBufferReceived(buffer: ByteArray?) {
                // Buffer de áudio recebido
            }

            override fun onEndOfSpeech() {
                // Terminou de falar
                tvResultado.text = "Processando..."
            }

            override fun onError(error: Int) {
                btnOuvir.isEnabled = true
                val mensagem = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> "Erro de áudio"
                    SpeechRecognizer.ERROR_CLIENT -> "Erro no cliente"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permissão insuficiente"
                    SpeechRecognizer.ERROR_NETWORK -> "Erro de rede"
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Timeout de rede"
                    SpeechRecognizer.ERROR_NO_MATCH -> "Nenhuma fala reconhecida"
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Reconhecedor ocupado"
                    SpeechRecognizer.ERROR_SERVER -> "Erro no servidor"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Nenhuma fala detectada"
                    else -> "Erro desconhecido ($error)"
                }
                tvResultado.text = "Erro: $mensagem"
                Toast.makeText(this@MainActivity, mensagem, Toast.LENGTH_SHORT).show()
            }

            override fun onResults(results: Bundle?) {
                btnOuvir.isEnabled = true
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    val texto = matches[0]
                    tvResultado.text = texto
                    // Aqui você pode processar o texto como quiser
                    // ex: processarComando(texto)
                } else {
                    tvResultado.text = "Nenhum resultado"
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                // Resultados parciais (opcional)
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    tvResultado.text = matches[0]
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {
                // Eventos adicionais
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Libera o recurso
        if (::speechRecognizer.isInitialized) {
            speechRecognizer.destroy()
        }
    }
}
