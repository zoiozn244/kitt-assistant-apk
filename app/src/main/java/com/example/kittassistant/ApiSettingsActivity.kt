package com.example.kittassistent

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ApiSettingsActivity : AppCompatActivity() {

    private lateinit var etApiKey: EditText
    private lateinit var btnSave: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_api_settings)

        // Assumindo que exista um layout activity_api_settings
         etApiKey = findViewById(R.id.etApiKey)
        btnSave = findViewById(R.id.btnSave)

        // Carrega a chave atual, se houver
        val currentKey = getSavedApiKey()
        etApiKey.setText(currentKey)

        btnSave.setOnClickListener {
            val newKey = etApiKey.text.toString()
            saveApiKey(newKey)
            Toast.makeText(this, "API Key salva com sucesso!", Toast.LENGTH_SHORT).show()
            finish() // Volta para a tela anterior
        }
    }
}
