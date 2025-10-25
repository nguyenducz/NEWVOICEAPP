package com.example.newvoice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.widget.Toast
import java.util.Locale

/**
 * Một lớp trợ giúp đơn giản để xử lý việc đọc văn bản (Text-to-Speech).
 * Logic xử lý lệnh đã được chuyển sang các Activity tương ứng.
 */
class VoiceCommandHandler(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isTtsInitialized = false

    init {
        tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.forLanguageTag("vi-VN"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                speak("Cảnh báo: Tiếng Việt không được hỗ trợ đầy đủ.")
            }
            isTtsInitialized = true
        } else {
            isTtsInitialized = false
            Toast.makeText(context, "Lỗi khởi tạo giọng nói", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Đọc to một đoạn văn bản.
     * Sẽ sử dụng Toast làm dự phòng nếu TTS chưa sẵn sàng.
     */
    internal fun speak(text: String) {
        if (isTtsInitialized) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "")
        } else {
            Toast.makeText(context, text, Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Giải phóng tài nguyên TTS khi không còn sử dụng.
     */
    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}
