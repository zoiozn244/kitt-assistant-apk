​package com.example.kittassistent

​import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
​private const val PREFS_NAME = "ai_prefs"
private const val KEY_API = "api_key"
​private fun Context.getSavedApiKey(): String =
getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_API, "") ?: ""
​private fun Context.saveApiKey(key: String) {
getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putString(KEY_API, key).apply()
}
​private fun detectarIaAtiva(key: String): String = when {
key.startsWith("AIza") -> "Google Gemini AI"
key.startsWith("sk-") -> "OpenAI / Compatível"
key.isNotBlank() -> "Modelo Personalizado"
else -> "Nenhuma configurada"
}
​class MainActivity : AppCompatActivity() {
​}
