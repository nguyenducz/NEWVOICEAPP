package com.example.newvoice

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import android.widget.Toast

class SecondActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_second)

        // Khai báo các nút từ layout mới
        val readTextButton: Button = findViewById(R.id.read_text_button)
        val navigationButton: Button = findViewById(R.id.navigation_button)
        val settingsButton: Button = findViewById(R.id.settings_button)
        val helpButton: Button = findViewById(R.id.help_button)

        // Xử lý sự kiện cho nút Đọc văn bản
        readTextButton.setOnClickListener {
            Toast.makeText(this, "Bạn chọn: Đọc văn bản", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, ReadTextActivity::class.java)
            startActivity(intent)
        }

        // Xử lý sự kiện cho nút Điều hướng
        navigationButton.setOnClickListener {
            Toast.makeText(this, "Mở trang điều hướng...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, NavigationActivity::class.java)
            startActivity(intent)
        }

        // Xử lý sự kiện cho nút Cài đặt
        settingsButton.setOnClickListener {
            Toast.makeText(this, "Bạn chọn: Cài đặt", Toast.LENGTH_SHORT).show()
            // Thêm logic cho màn hình Cài đặt ở đây
        }

        // Xử lý sự kiện cho nút Trợ giúp
        helpButton.setOnClickListener {
            Toast.makeText(this, "Mở trang trợ giúp...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, HelpActivity::class.java)
            startActivity(intent)
        }
    }
}
