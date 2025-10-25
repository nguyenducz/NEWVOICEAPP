package com.example.newvoice

import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

class MainActivity : AppCompatActivity() {

    @SuppressLint("InlinedApi")
    private val requiredPermissions = arrayOf(
        android.Manifest.permission.RECORD_AUDIO,
        android.Manifest.permission.POST_NOTIFICATIONS,
        android.Manifest.permission.CALL_PHONE,
        android.Manifest.permission.READ_CONTACTS
    )
    private val requestCodePermissions = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // Không cần setContentView vì Activity này chỉ làm nhiệm vụ trung gian
        // để hiển thị màn hình chờ và xin quyền, sau đó chuyển trang ngay lập tức.

        // Sau khi hiển thị màn hình chờ, kiểm tra quyền và chuyển trang
        checkAndRequestPermissions()
    }

    private fun checkAndRequestPermissions() {
        val missingPermissions = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missingPermissions.isNotEmpty()) {
            // Nếu có quyền còn thiếu, yêu cầu người dùng cấp
            ActivityCompat.requestPermissions(this, missingPermissions.toTypedArray(), requestCodePermissions)
        } else {
            // Nếu đã có đủ quyền, chuyển sang màn hình chính ngay lập tức
            navigateToSecondActivity()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        // Sau khi người dùng trả lời yêu cầu cấp quyền (dù đồng ý hay từ chối),
        // chuyển sang màn hình chính.
        if (requestCode == requestCodePermissions) {
            navigateToSecondActivity()
        }
    }

    private fun navigateToSecondActivity() {
        val intent = Intent(this, SecondActivity::class.java)
        startActivity(intent)
        finish() // Đóng MainActivity để người dùng không thể quay lại màn hình này
    }
}
