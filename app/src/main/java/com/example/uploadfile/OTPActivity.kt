package com.example.uploadfile

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.uploadfile.FileListActivity
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class OTPActivity : AppCompatActivity() {
    private val auth = Firebase.auth
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp)

        val tvPhone: TextView = findViewById(R.id.tvPhone)
        val etOtp: EditText = findViewById(R.id.etOtp)
        val btnVerify: Button = findViewById(R.id.btnVerify)

        val phone = intent.getStringExtra("phone") ?: ""
        val verificationId = intent.getStringExtra("verificationId") ?: ""
        tvPhone.text = "Verify $phone"

        btnVerify.setOnClickListener {
            val code = etOtp.text.toString()
            if (code.isEmpty()) return@setOnClickListener
            val credential = PhoneAuthProvider.getCredential(verificationId, code)
            auth.signInWithCredential(credential).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    user?.let {
                    }
                    startActivity(Intent(this, FileListActivity::class.java))
                    finish()
                } else {
                    etOtp.error = "Invalid code"
                }
            }
        }
    }
}
