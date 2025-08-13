package com.example.geminiai

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.launch
import java.util.*

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    lateinit var searchField: EditText
    lateinit var resultTv: TextView
    lateinit var sendBtn: ImageButton
    lateinit var generativeModel: GenerativeModel
    private lateinit var tts: TextToSpeech

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        searchField = findViewById(R.id.editTextText)
        resultTv = findViewById(R.id.TextView)
        sendBtn = findViewById(R.id.imageButton)

        // Initialize TTS
        tts = TextToSpeech(this, this)

        loadModel()

        sendBtn.setOnClickListener {
            val question = searchField.text.toString()
            if (question.isNotBlank()) {
                resultTv.text = "Loading..."
                hideKeyboard()
                lifecycleScope.launch {
                    performAction(question)
                }
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                resultTv.text = "TTS language not supported"
            }
        }
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(searchField.windowToken, 0)
    }

    suspend fun performAction(question: String) {
        try {
            val response = generativeModel.generateContent(question)
            val answer: String = response.text ?: "No answer"

            runOnUiThread {
                resultTv.text = answer
                speakOut(answer) // 🎤 ხმოვანი პასუხი
            }
        } catch (e: Exception) {
            runOnUiThread { resultTv.text = "Error: ${e.message}" }
        }
    }

    private fun speakOut(text: String) {
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "")
    }

    fun loadModel() {
        generativeModel = GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = "AIzaSyDETTEkfTbestxhOTaC2qwoTcFhDFay8qc" // სატესტო გასაღები
        )
    }

    override fun onDestroy() {
        // TTS გაშვება დაუშვა და რესურსები გათავისუფლებული
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }


}
