package com.example.ams

import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.ActionCodeSettings
import com.google.firebase.auth.FirebaseAuth

class ForgotPasswordActivity : AppCompatActivity() {
    private val auth by lazy { FirebaseAuth.getInstance() }

    private lateinit var emailInput: EditText
    private lateinit var resetButton: Button
    private lateinit var backButton: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)
        window.statusBarColor = ContextCompat.getColor(this, R.color.ams_blue_header)

        emailInput = findViewById(R.id.etResetEmail)
        resetButton = findViewById(R.id.btnSendReset)
        backButton = findViewById(R.id.tvBackToLogin)

        backButton.setOnClickListener { finish() }
        resetButton.setOnClickListener { sendResetEmail() }
    }

    private fun sendResetEmail() {
        val email = emailInput.text.toString().trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.error = "Masukkan alamat email yang valid"
            return
        }

        setLoading(true)
        val actionSettings = ActionCodeSettings.newBuilder()
            .setUrl("https://amsproject-c87e5.firebaseapp.com/reset-password")
            .setHandleCodeInApp(true)
            .setAndroidPackageName(packageName, true, null)
            .build()

        auth.sendPasswordResetEmail(email, actionSettings)
            .addOnCompleteListener { task ->
                setLoading(false)
                if (task.isSuccessful) {
                    showNeutralResult()
                } else {
                    Toast.makeText(
                        this,
                        "Email reset belum dapat dikirim. Pastikan email terdaftar dan domain action Firebase sudah diizinkan.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun setLoading(loading: Boolean) {
        resetButton.isEnabled = !loading
        resetButton.text = if (loading) "Mengirim..." else "Reset kata sandi"
    }

    private fun showNeutralResult() {
        Toast.makeText(
            this,
            "Jika email terdaftar, tautan reset kata sandi akan dikirim. Periksa kotak masuk Anda.",
            Toast.LENGTH_LONG
        ).show()
    }
}
