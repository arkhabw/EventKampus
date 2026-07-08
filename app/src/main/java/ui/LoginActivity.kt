package com.example.eventkampus.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.eventkampus.R
import com.example.eventkampus.network.ApiClient
import com.example.eventkampus.network.AuthRequest
import com.example.eventkampus.network.AuthResponse
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.material.card.MaterialCardView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var btnGoogleSignIn: MaterialCardView
    private lateinit var btnMockSignIn: com.google.android.material.button.MaterialButton

    private val PREFS_NAME = "event_kampus_prefs"

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                handleGoogleSignInSuccess(account)
            } catch (e: ApiException) {
                Log.e("LoginActivity", "Google sign in failed", e)
                Toast.makeText(this, "Login Google Gagal: ${e.statusCode}. Menggunakan fallback Mock Login.", Toast.LENGTH_LONG).show()
                // Fallback ke mock login jika gagal (misalnya karena Client ID belum valid di Google Cloud Console)
                performMockLogin("Google User Mock", "google.mock@gmail.com")
            }
        } else {
            Toast.makeText(this, "Login dibatalkan. Silakan gunakan Coba Uji Coba.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        btnGoogleSignIn = findViewById(R.id.btnGoogleSignIn)
        btnMockSignIn = findViewById(R.id.btnMockSignIn)

        setupGoogleSignIn()

        btnGoogleSignIn.setOnClickListener {
            val signInIntent = googleSignInClient.signInIntent
            googleSignInLauncher.launch(signInIntent)
        }

        btnMockSignIn.setOnClickListener {
            performMockLogin("Mahasiswa Uji Coba", "mahasiswa@kampus.ac.id")
        }
    }

    private fun setupGoogleSignIn() {
        val clientId = getString(R.string.google_client_id)
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(clientId)
            .requestEmail()
            .requestProfile()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private fun handleGoogleSignInSuccess(account: GoogleSignInAccount?) {
        val idToken = account?.idToken
        val email = account?.email ?: ""
        val displayName = account?.displayName ?: "User Google"

        if (idToken != null && idToken.isNotEmpty() && !idToken.startsWith("YOUR_GOOGLE_CLIENT")) {
            // Kirim token ke backend Node.js
            ApiClient.service.loginWithGoogle(AuthRequest(idToken))
                .enqueue(object : Callback<AuthResponse> {
                    override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                        if (response.isSuccessful && response.body() != null) {
                            val authResponse = response.body()!!
                            saveLoginSession(authResponse.userId, authResponse.name, authResponse.email, "google")
                            navigateToMain()
                        } else {
                            // Fallback lokal jika backend gagal/merespon error
                            saveLoginSession("google_${account.id}", displayName, email, "google")
                            navigateToMain()
                        }
                    }

                    override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                        Log.e("LoginActivity", "Failed to connect to backend", t)
                        // Fallback lokal jika server offline
                        saveLoginSession("google_${account.id}", displayName, email, "google")
                        navigateToMain()
                    }
                })
        } else {
            // Fallback lokal jika google_client_id belum dikonfigurasi oleh user
            saveLoginSession("google_mock_id", displayName, email, "google")
            navigateToMain()
        }
    }

    private fun performMockLogin(name: String, email: String) {
        saveLoginSession("mock_user_123", name, email, "mock")
        navigateToMain()
    }

    private fun saveLoginSession(userId: String, name: String, email: String, loginType: String) {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putBoolean("is_logged_in", true)
            putString("user_id", userId)
            putString("user_nama", name)
            putString("user_email", email)
            putString("login_type", loginType)
            apply()
        }
        Toast.makeText(this, "Selamat datang, $name!", Toast.LENGTH_SHORT).show()
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
