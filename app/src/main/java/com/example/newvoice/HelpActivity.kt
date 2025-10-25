package com.example.newvoice

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GestureDetectorCompat
import java.util.Locale

class HelpActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isTtsInitialized = false
    private lateinit var gestureDetector: GestureDetectorCompat

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_help)

        tts = TextToSpeech(this, this)

        gestureDetector = GestureDetectorCompat(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDoubleTap(e: MotionEvent): Boolean {
                speak("Đây là mục trợ giúp. Chạm hai lần để nghe lại hướng dẫn này. Quay lại màn hình trước để chọn các mục khác.")
                return true
            }
        })

        // Bắt sự kiện chạm cho toàn bộ layout
        val layout: View = findViewById(R.id.help_layout)
        layout.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            true
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.forLanguageTag("vi-VN"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                speak("Cảnh báo: Tiếng Việt không được hỗ trợ.")
            }
            isTtsInitialized = true
            speak("Đây là mục trợ giúp. Chạm hai lần vào màn hình để nghe hướng dẫn.")
        } else {
            isTtsInitialized = false
            Toast.makeText(this, "Lỗi khởi tạo giọng nói", Toast.LENGTH_LONG).show()
        }
    }

    private fun speak(text: String) {
        if (isTtsInitialized) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "")
        } else {
            Toast.makeText(this, text, Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        tts?.stop()
        tts?.shutdown()
    }
}
