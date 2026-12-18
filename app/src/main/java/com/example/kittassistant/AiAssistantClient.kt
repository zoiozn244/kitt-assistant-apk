package com.example.kittassistant

import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Makes one text-generation request using the provider implied by the saved API key. */
class AiAssistantClient {
    private val http = OkHttpClient.Builder()
        .callTimeout(45, TimeUnit.SECONDS)
        .build()

    fun ask(
        apiKey: String,
        userText: String,
        callback: (answer: String?, error: String?) -> Unit
    ): Call? {
        val prompt = "Responda em português do Brasil, de forma clara e concisa. " +
            "O usuário falou: $userText"
        val json: JSONObject
        val requestBuilder = Request.Builder().header("Content-Type", "application/json")

        when {
            apiKey.startsWith("AIza") || apiKey.startsWith("AQ.") -> {
                val parts = JSONArray().put(JSONObject().put("text", prompt))
                json = JSONObject().put(
                    "contents",
                    JSONArray().put(JSONObject().put("parts", parts))
                )
                requestBuilder
                    .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent")
                    .header("x-goog-api-key", apiKey)
            }

            apiKey.startsWith("sk-") -> {
                json = JSONObject()
                    .put("model", "gpt-6.3-astra")
                    .put("input", prompt)
                requestBuilder
                    .url("https://api.openai.com/v1/responses")
                    .header("Authorization", "Bearer $apiKey")
            }

            else -> {
                callback(null, "Formato de chave não reconhecido. Use uma chave Gemini ou OpenAI.")
                return null
            }
        }

        val request = requestBuilder
            .post(json.toString().toRequestBody(JSON_MEDIA_TYPE))
            .build()

        return http.newCall(request).also { call ->
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    callback(null, "Falha de conexão: ${e.localizedMessage ?: "verifique a internet"}")
                }

                override fun onResponse(call: Call, response: Response) {
                    response.use {
                        val body = it.body?.string().orEmpty()
                        if (!it.isSuccessful) {
                            callback(null, readError(body, it.code))
                            return
                        }

                        val answer = try {
                            if (apiKey.startsWith("sk-")) parseOpenAi(body) else parseGemini(body)
                        } catch (_: Exception) {
                            null
                        }
                        if (answer.isNullOrBlank()) {
                            callback(null, "A IA respondeu sem texto. Tente novamente.")
                        } else {
                            callback(answer.trim(), null)
                        }
                    }
                }
            })
        }
    }

    private fun parseGemini(body: String): String? {
        val candidates = JSONObject(body).optJSONArray("candidates") ?: return null
        val parts = candidates.optJSONObject(0)
            ?.optJSONObject("content")
            ?.optJSONArray("parts") ?: return null
        return (0 until parts.length()).mapNotNull { index ->
            parts.optJSONObject(index)?.optString("text")?.takeIf(String::isNotBlank)
        }.joinToString("\n")
    }

    private fun parseOpenAi(body: String): String? {
        val output = JSONObject(body).optJSONArray("output") ?: return null
        val texts = mutableListOf<String>()
        for (itemIndex in 0 until output.length()) {
            val content = output.optJSONObject(itemIndex)?.optJSONArray("content") ?: continue
            for (contentIndex in 0 until content.length()) {
                val part = content.optJSONObject(contentIndex) ?: continue
                if (part.optString("type") == "output_text") {
                    part.optString("text").takeIf(String::isNotBlank)?.let(texts::add)
                }
            }
        }
        return texts.joinToString("\n")
    }

    private fun readError(body: String, statusCode: Int): String {
        val detail = try {
            val root = JSONObject(body)
            root.optJSONObject("error")?.optString("message")
                ?: root.optString("message")
        } catch (_: Exception) {
            body
        }
        val safeDetail = detail?.takeIf { it.isNotBlank() && it != "null" }
            ?.take(300)
            ?: "sem detalhes do provedor"
        return "A API recusou a solicitação (HTTP $statusCode): $safeDetail"
    }

    companion object {
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
