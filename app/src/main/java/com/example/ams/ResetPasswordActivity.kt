package com.example.ams

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth

class ResetPasswordActivity : AppCompatActivity() {
    private val auth by lazy { FirebaseAuth.getInstance() }
    private var passwordVisible = false
    private var confirmationVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reset_password)
        if (intent.action == "android.intent.action.VIEW") {
            val mode = intent.data?.getQueryParameter("mode")
            if (mode != null && mode != "resetPassword") {
                showError("Tautan ini bukan tautan reset kata sandi.")
            }
        }
        window.statusBarColor = ContextCompat.getColor(this, R.color.ams_blue_header)

        val password = findViewById<EditText>(R.id.etNewPassword)
        val confirmation = findViewById<EditText>(R.id.etConfirmPassword)
        val passwordToggle = findViewById<ImageView>(R.id.ivToggleNewPassword)
        val confirmationToggle = findViewById<ImageView>(R.id.ivToggleConfirmPassword)
        val resetButton = findViewById<Button>(R.id.btnConfirmReset)
        val backButton = findViewById<TextView>(R.id.tvResetBack)

        passwordToggle.setOnClickListener {
            passwordVisible = !passwordVisible
            password.transformationMethod = if (passwordVisible) {
                HideReturnsTransformationMethod.getInstance()
            } else {
                PasswordTransformationMethod.getInstance()
            }
            passwordToggle.setImageResource(if (passwordVisible) R.drawable.ic_visibility else R.drawable.ic_visibility_off)
            password.setSelection(password.text.length)
        }
        confirmationToggle.setOnClickListener {
            confirmationVisible = !confirmationVisible
            confirmation.transformationMethod = if (confirmationVisible) {
                HideReturnsTransformationMethod.getInstance()
            } else {
                PasswordTransformationMethod.getInstance()
            }
            confirmationToggle.setImageResource(if (confirmationVisible) R.drawable.ic_visibility else R.drawable.ic_visibility_off)
            confirmation.setSelection(confirmation.text.length)
        }
        backButton.setOnClickListener { finish() }
        resetButton.setOnClickListener {
            val newPassword = password.text.toString()
            val confirmPassword = confirmation.text.toString()
            if (newPassword.length < 8) {
                password.error = "Kata sandi minimal 8 karakter"
                return@setOnClickListener
            }
            if (newPassword != confirmPassword) {
                confirmation.error = "Konfirmasi kata sandi tidak cocok"
                return@setOnClickListener
            }

            val code = intent.getStringExtra(EXTRA_OOB_CODE)
            ?: findOobCode(intent.data)
            ?: ""
            if (code.isBlank()) {
                showError("Tautan reset tidak valid atau sudah kedaluwarsa.")
                return@setOnClickListener
            }

            resetButton.isEnabled = false
            resetButton.text = "Memproses..."
            auth.confirmPasswordReset(code, newPassword)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(this, "Kata sandi berhasil diperbarui. Silakan masuk kembali.", Toast.LENGTH_LONG).show()
                        startActivity(Intent(this, LoginActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        })
                        finish()
                    } else {
                        resetButton.isEnabled = true
                        resetButton.text = "Reset kata sandi"
                        showError("Tautan reset tidak valid atau sudah kedaluwarsa. Minta tautan baru.")
                    }
                }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    private fun findOobCode(uri: Uri?): String? {
        if (uri == null) return null
        uri.getQueryParameter("oobCode")?.let { return it }
        val nestedLink = uri.getQueryParameter("link")
        if (!nestedLink.isNullOrBlank()) {
            return Uri.parse(nestedLink).getQueryParameter("oobCode")
        }
        return null
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    companion object {
        const val EXTRA_OOB_CODE = "extra_oob_code"
    }
}
