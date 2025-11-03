package com.example.uploadfile


import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.example.uploadfile.FileListActivity
import com.example.uploadfile.OTPActivity
import com.example.uploadfile.R
import com.google.firebase.FirebaseException
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var etPhone: EditText
    private lateinit var btnSendOtp: Button
    private var storedVerificationId: String? = null
    private val auth = Firebase.auth
    private var callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etPhone = findViewById(R.id.etPhone)
        btnSendOtp = findViewById(R.id.btnSendOtp)

        callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: com.google.firebase.auth.PhoneAuthCredential) {
                auth.signInWithCredential(credential).addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        postLogin()
                    }
                }
            }
            override fun onVerificationFailed(e: FirebaseException) {
                e.printStackTrace()
            }
            override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                storedVerificationId = verificationId
                val i = Intent(this@MainActivity, OTPActivity::class.java)
                i.putExtra("phone", etPhone.text.toString())
                i.putExtra("verificationId", verificationId)
                startActivity(i)
            }
        }

        btnSendOtp.setOnClickListener {
            val phone = etPhone.text.toString().trim()
            if (phone.isEmpty()) {
                etPhone.error = "Enter phone"
                return@setOnClickListener
            }
            val options = PhoneAuthOptions.newBuilder(auth)
                .setPhoneNumber(phone)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(callbacks!!)
                .build()
            PhoneAuthProvider.verifyPhoneNumber(options)
        }
    }

    private fun postLogin() {
        startActivity(Intent(this, FileListActivity::class.java))
        finish()
    }
}
