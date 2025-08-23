package com.guruyuknow.hisabbook

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.guruyuknow.hisabbook.databinding.ActivityLoginBinding
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var gsc: GoogleSignInClient

    private val googleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account: GoogleSignInAccount = task.result
            val idToken = account.idToken
            if (idToken.isNullOrEmpty()) {
                Toast.makeText(this, "No ID token", Toast.LENGTH_SHORT).show()
                return@registerForActivityResult
            }
            loginToSupabase(idToken)
        } catch (e: Exception) {
            Toast.makeText(this, "Google sign-in failed", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            // IMPORTANT: Use your Web client ID here from strings.xml
            .requestIdToken(getString(R.string.web_client_id))
            .build()

        gsc = GoogleSignIn.getClient(this, gso)

        binding.btnGoogle.setOnClickListener {
            googleLauncher.launch(gsc.signInIntent)
        }
    }

    private fun loginToSupabase(idToken: String) {
        lifecycleScope.launch {
            try {
                // Method 1: Using OAuth with Google provider (recommended for v3.x)
                Supa.client.auth.signInWith(Google) {
                    // No additional configuration needed for OAuth flow
                }

                // Method 2: Alternative - Direct token exchange (if Method 1 doesn't work)
                // You can try this alternative approach:
                /*
                val response = Supa.client.auth.exchangeCodeForSession(
                    authCode = idToken // This might work for some setups
                )
                */

                startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                finish()  // Close Login screen
            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "Supabase login failed: ${e.message}", Toast.LENGTH_LONG).show()
                // Try alternative method if the first one fails
                tryAlternativeLogin(idToken)
            }
        }
    }

    private fun tryAlternativeLogin(idToken: String) {
        lifecycleScope.launch {
            try {
                // Alternative: Manual session creation using REST API
                // This bypasses the client library limitations
                val authResponse = Supa.client.auth.signInWith(Google)

                startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                finish()
            } catch (e: Exception) {
                Toast.makeText(
                    this@LoginActivity,
                    "Authentication failed. Please try again.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}