package com.example.ams

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }
    private val prefs by lazy { getSharedPreferences(PREFS_NAME, MODE_PRIVATE) }

    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var ivToggle: ImageView
    private lateinit var cbRemember: CheckBox
    private lateinit var tvForgot: TextView
    private lateinit var btnLogin: Button

    private var passwordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Sesi masih aktif: lewati halaman login hanya jika "Ingat Saya" dicentang sebelumnya.
        if (auth.currentUser != null) {
            if (prefs.getBoolean(KEY_REMEMBER, false)) {
                openMain()
                return
            } else {
                auth.signOut()
            }
        }

        setContentView(R.layout.activity_login)
        window.statusBarColor = ContextCompat.getColor(this, R.color.ams_blue_header)

        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        ivToggle = findViewById(R.id.ivTogglePassword)
        cbRemember = findViewById(R.id.cbRemember)
        tvForgot = findViewById(R.id.tvForgotPassword)
        btnLogin = findViewById(R.id.btnLogin)

        // Isi ulang NIK jika sebelumnya "Ingat Saya" dicentang
        if (prefs.getBoolean(KEY_REMEMBER, false)) {
            etUsername.setText(prefs.getString(KEY_NIK, ""))
            cbRemember.isChecked = true
        }

        ivToggle.setOnClickListener { togglePassword() }
        tvForgot.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }
        btnLogin.setOnClickListener { attemptLogin() }

        etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin()
                true
            } else false
        }
    }

    // ---------------------------------------------------------------- Login

    private fun attemptLogin() {
        val nik = etUsername.text.toString().trim()
        val sandi = etPassword.text.toString()

        if (nik.isEmpty()) {
            etUsername.error = "Nama pengguna wajib diisi"
            return
        }
        if (!NIK_REGEX.matches(nik)) {
            etUsername.error = "Format nama pengguna tidak valid"
            return
        }
        if (sandi.isEmpty()) {
            etPassword.error = "Kata sandi wajib diisi"
            return
        }

        setLoading(true)

        // 1. Cari email berdasarkan NIK
        db.collection("users").document(nik).get()
            .addOnSuccessListener { doc ->
                val email = doc.getString("email")
                val aktif = doc.getBoolean("aktif") ?: true

                // Pesan sengaja sama untuk semua kasus agar tidak membocorkan NIK yang terdaftar
                if (!doc.exists() || email.isNullOrBlank() || !aktif) {
                    setLoading(false)
                    toast(MSG_CREDENTIAL_ERROR)
                    return@addOnSuccessListener
                }

                // 2. Login ke Firebase Auth dengan email asli
                auth.signInWithEmailAndPassword(email, sandi)
                    .addOnCompleteListener { task ->
                        setLoading(false)
                        if (task.isSuccessful) {
                            saveRememberState(nik)
                            openMain()
                        } else {
                            when (task.exception) {
                                is FirebaseNetworkException -> toast(MSG_NETWORK_ERROR)
                                is FirebaseTooManyRequestsException ->
                                    toast("Terlalu banyak percobaan. Coba lagi beberapa saat lagi.")
                                else -> toast(MSG_CREDENTIAL_ERROR)
                            }
                        }
                    }
            }
            .addOnFailureListener {
                setLoading(false)
                toast(MSG_NETWORK_ERROR)
            }
    }

    private fun saveRememberState(nik: String) {
        prefs.edit()
            .putBoolean(KEY_REMEMBER, cbRemember.isChecked)
            .putString(KEY_NIK, if (cbRemember.isChecked) nik else "")
            .apply()
    }

    // ------------------------------------------------------------------ Util

    private fun togglePassword() {
        passwordVisible = !passwordVisible
        if (passwordVisible) {
            etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
            ivToggle.setImageResource(R.drawable.ic_visibility)
        } else {
            etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
            ivToggle.setImageResource(R.drawable.ic_visibility_off)
        }
        etPassword.setSelection(etPassword.text.length)
    }

    private fun setLoading(loading: Boolean) {
        btnLogin.isEnabled = !loading
        btnLogin.text = if (loading) "Memproses..." else "Masuk"
    }

    private fun toast(message: String, long: Boolean = false) {
        Toast.makeText(
            this,
            message,
            if (long) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
        ).show()
    }

    private fun openMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    companion object {
        private const val PREFS_NAME = "ams_login"
        private const val KEY_REMEMBER = "remember"
        private const val KEY_NIK = "nik"

        // ID dokumen Firestore tidak boleh mengandung "/"
        private val NIK_REGEX = Regex("^[A-Za-z0-9._-]+$")

        private const val MSG_CREDENTIAL_ERROR = "NIK atau kata sandi salah."
        private const val MSG_NETWORK_ERROR = "Tidak dapat terhubung. Periksa koneksi internet Anda."
    }
}
