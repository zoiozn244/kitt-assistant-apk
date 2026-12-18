package com.example.kittassistant

import com.example.kittassistant.R
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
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
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var speechRecognizer: SpeechRecognizer
    private lateinit var tvResultado: TextView
    private lateinit var btnOuvir: Button
    private lateinit var prefs: SharedPreferences

    // Cliente HTTP reutilizável
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    // Launcher moderno de permissão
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

    override fun onCreate(savedInstanceedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvResultado = findViewById(R.id.tvResultado)
        btnOuvir = findViewById(R.id.btnOuvir)

        // SharedPreferences para configuração dinâmica da API
        prefs = getSharedPreferences("speech_config", Context.MODE_PRIVATE)

        // Verifica se o dispositivo suporta reconhecimento de voz
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(
                this,
                "Reconhecimento de voz não disponível neste dispositivo",
                Toast.LENGTH_LONG
            ).show()
            btnOuvir.isEnabled = false
            return
        }

        // Cria e configura o SpeechRecognizer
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

            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                tvResultado.text = "Processando voz..."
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
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)

                if (matches.isNullOrEmpty()) {
                    tvResultado.text = "Nenhum resultado de voz"
                    btnOuvir.isEnabled = true
                    return
                }

                val textoReconhecido = matches[0]
                tvResultado.text = "Enviando: \"$textoReconhecido\"..."

                // Chama a API de forma assíncrona
                enviarTextoParaApi(textoReconhecido)
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    tvResultado.text = matches[0]
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        }
    }

    /**
     * Envia o texto reconhecido para a API de forma assíncrona
     */
    private fun enviarTextoParaApi(texto: String) {
        lifecycleScope.launch {
            try {
                val resposta = withContext(Dispatchers.IO) {
                    realizarChamadaHttp(texto)
                }
                tvResultado.text = resposta
            } catch (e: Exception) {
                tvResultado.text = "Erro na chamada de rede:\n${e.message}"
            } finally {
                btnOuvir.isEnabled = true
            }
        }
    }

    /**
     * Realiza a chamada HTTP.
     * URL e API Key são lidas dinamicamente do SharedPreferences.
     */
    private fun realizarChamadaHttp(texto: String): String {
        val apiUrl = prefs.getString("api_url", null)
            ?: throw IllegalStateException("URL da API não configurada (chave: api_url)")

        val apiKey = prefs.getString("api_key", null)
            ?: throw IllegalStateException("Chave de autenticação não configurada (chave: api_key)")

        // Payload JSON
        val jsonBody = JSONObject().apply {
            put("text", texto)
        }

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = jsonBody.toString().toRequestBody(mediaType)

        val request = Request.Builder()
            .url(apiUrl)
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept", "application/json")
            .post(requestBody)
            .build()

        httpClient.newCall(request).execute().use { response ->
            val body = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                throw Exception("HTTP ${response.code}: $body")
            }

            // Tenta extrair campos comuns de resposta
            return try {
                val json = JSONObject(body)
                when {
                    json.has("result") -> json.getString("result")
                    json.has("message") -> json.getString("message")
                    json.has("response") -> json.getString("response")
                    else -> body
                }
            } catch (e: Exception) {
                body
            }
        }
    }

    /**
     * Método auxiliar para configurar a URL e a chave da API em tempo de execução
     */
    fun configurarApi(url: String, apiKey: String) {
        prefs.edit()
            .putString("api_url", url)
            .putString("api_key", apiKey)
            .apply()

        Toast.makeText(this, "Configuração da API salva com sucesso", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::speechRecognizer.isInitialized) {
            speechRecognizer.destroy()
        }
    }
}
