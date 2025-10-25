package com.example.newvoice

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.Telephony
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.core.net.toUri
import java.util.Locale

class NavigationActivity : AppCompatActivity(), TextToSpeech.OnInitListener, RecognitionListener {

    private var tts: TextToSpeech? = null
    private var isTtsInitialized = false
    private var speechRecognizer: SpeechRecognizer? = null
    private lateinit var voiceButton: ImageButton
    private lateinit var feedbackText: TextView
    private var isListening = false

    // Bổ sung quyền CALL_PHONE
    private val requiredPermissions = arrayOf(
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.CALL_PHONE
    )
    private val requestCodePermissions = 1002

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_navigation)

        tts = TextToSpeech(this, this)
        voiceButton = findViewById(R.id.navigation_voice_command_button)
        feedbackText = findViewById(R.id.feedback_text)

        voiceButton.setOnClickListener {
            if (isListening) {
                stopListening()
            } else {
                startListening()
            }
        }

        checkAndRequestPermissions()
        setupSpeechRecognizer()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.forLanguageTag("vi-VN"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                speak("Tiếng Việt không được hỗ trợ.")
            }
            isTtsInitialized = true
            speak("Đây là mục điều hướng. Chạm vào micro và ra lệnh.")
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

    private fun setupSpeechRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
            speechRecognizer?.setRecognitionListener(this)
        } else {
            speak("Thiết bị không hỗ trợ nhận dạng giọng nói.")
        }
    }

    private fun startListening() {
        if (speechRecognizer == null) {
            speak("Trình nhận dạng giọng nói chưa sẵn sàng.")
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.forLanguageTag("vi-VN"))
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        speechRecognizer?.startListening(intent)
    }

    private fun stopListening() {
        speechRecognizer?.stopListening()
    }

    // --- RecognitionListener Callbacks ---
    override fun onReadyForSpeech(params: Bundle?) {
        isListening = true
        feedbackText.text = "Đang nghe..."
        val micDrawable = DrawableCompat.wrap(voiceButton.drawable).mutate()
        DrawableCompat.setTint(micDrawable, ContextCompat.getColor(this, android.R.color.holo_red_light))
    }

    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}

    override fun onEndOfSpeech() {
        isListening = false
        feedbackText.text = "Đang xử lý..."
        val micDrawable = DrawableCompat.wrap(voiceButton.drawable).mutate()
        DrawableCompat.setTintList(micDrawable, null) // Trở về màu mặc định
    }

    override fun onError(error: Int) {
        isListening = false
        feedbackText.text = "Chạm vào micro và ra lệnh..."
        val micDrawable = DrawableCompat.wrap(voiceButton.drawable).mutate()
        DrawableCompat.setTintList(micDrawable, null)
    }

    override fun onResults(results: Bundle?) {
        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        if (!matches.isNullOrEmpty()) {
            val spokenText = matches[0]
            feedbackText.text = "Bạn nói: $spokenText"
            handleNavigationCommand(spokenText)
        }
    }

    override fun onPartialResults(partialResults: Bundle?) {
        val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        if (!matches.isNullOrEmpty()) {
            feedbackText.text = matches[0]
        }
    }

    override fun onEvent(eventType: Int, params: Bundle?) {}

    // --- Command Handling Logic ---
    private fun handleNavigationCommand(command: String) {
        val lowercasedCommand = command.lowercase()
        when {
            lowercasedCommand.startsWith("mở ứng dụng") || lowercasedCommand.startsWith("mở app") -> openApp(lowercasedCommand)
            lowercasedCommand.startsWith("soạn tin nhắn") || lowercasedCommand.startsWith("soạn tin") -> composeSms(lowercasedCommand)
            lowercasedCommand.startsWith("gọi điện") -> makePhoneCall(lowercasedCommand)
            else -> speak("Lệnh không xác định. Vui lòng thử lại.")
        }
    }

    private fun openApp(command: String) {
        val appName = command.replace("mở ứng dụng", "").replace("mở app", "").trim()
        val packageName = getAppPackageName(appName)
        if (packageName == null) {
            speak("Không biết gói cho ứng dụng: $appName")
            return
        }
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            startActivity(intent)
            speak("Đang mở $appName")
        } else {
            speak("Không tìm thấy ứng dụng: $appName")
        }
    }

    private fun composeSms(command: String) {
        val recipientPart = command.substringAfter("cho", "").substringBefore("với nội dung").trim()
        val messagePart = command.substringAfter("nội dung", "").trim()

        if (recipientPart.isBlank()) {
            speak("Bạn muốn soạn tin nhắn cho ai?")
            return
        }

        val phoneNumber = getPhoneNumber(recipientPart)
        if (phoneNumber == null) {
            speak("Không tìm thấy số của: $recipientPart")
            return
        }

        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = "smsto:$phoneNumber".toUri()
            if (messagePart.isNotBlank()) {
                putExtra("sms_body", messagePart)
            }
        }
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
            speak("Đang mở soạn tin cho $recipientPart")
        } else {
            speak("Không có ứng dụng nhắn tin.")
        }
    }

    // Bổ sung hàm gọi điện
    private fun makePhoneCall(command: String) {
        val contactName = command.replace("gọi điện cho", "").trim()
        if (contactName.isBlank()) {
            speak("Bạn muốn gọi cho ai?")
            return
        }
        val phoneNumber = getPhoneNumber(contactName)
        if (phoneNumber != null) {
            try {
                val intent = Intent(Intent.ACTION_CALL, "tel:$phoneNumber".toUri())
                startActivity(intent)
                speak("Đang gọi cho $contactName")
            } catch (e: SecurityException) {
                speak("Lỗi: Hãy chắc chắn bạn đã cấp quyền gọi điện.")
            }
        } else {
            speak("Không tìm thấy số của: $contactName trong danh bạ")
        }
    }

    private fun getAppPackageName(appName: String): String? {
        return when (appName.lowercase()) {
            "facebook" -> "com.facebook.katana"
            "youtube" -> "com.google.android.youtube"
            "zalo" -> "com.zing.zalo"
            "tin nhắn" -> Telephony.Sms.getDefaultSmsPackage(this)
            else -> null
        }
    }

    private fun getPhoneNumber(contactName: String): String? {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            speak("Lỗi: Hãy chắc chắn bạn đã cấp quyền đọc danh bạ.")
            return null
        }
        val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER)
        val selection = "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?"
        val selectionArgs = arrayOf("%$contactName%")
        val cursor = contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            null
        )
        cursor?.use {
            if (it.moveToFirst()) {
                val numberColumnIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                if (numberColumnIndex >= 0) {
                    return it.getString(numberColumnIndex)
                }
            }
        }
        return null
    }

    // --- Permission Management ---
    private fun checkAndRequestPermissions() {
        val missingPermissions = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missingPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missingPermissions.toTypedArray(), requestCodePermissions)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        // Có thể thêm logic xử lý sau khi người dùng cấp/từ chối quyền
    }

    override fun onDestroy() {
        super.onDestroy()
        tts?.stop()
        tts?.shutdown()
        speechRecognizer?.destroy()
    }
}
