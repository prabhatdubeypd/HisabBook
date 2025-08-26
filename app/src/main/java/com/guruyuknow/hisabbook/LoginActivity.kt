package com.guruyuknow.hisabbook

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.guruyuknow.hisabbook.databinding.ActivityLoginBinding
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.user.UserSession
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var gsc: GoogleSignInClient

    private val googleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account: GoogleSignInAccount = task.getResult(ApiException::class.java)
            val idToken = account.idToken
            if (idToken.isNullOrEmpty()) {
                setLoading(false)
                toast("No Google ID token. Check WEB_CLIENT_ID.")
                Log.e(TAG, "Google ID token is null/empty. WEB_CLIENT_ID=${BuildConfig.WEB_CLIENT_ID}")
                return@registerForActivityResult
            }
            exchangeIdTokenWithSupabase(idToken)
        } catch (e: ApiException) {
            setLoading(false)
            toast("Google sign-in failed (${e.statusCode}).")
            Log.e(TAG, "Google sign-in ApiException status=${e.statusCode}", e)
        } catch (e: Exception) {
            setLoading(false)
            toast("Google sign-in failed.")
            Log.e(TAG, "Google sign-in failed", e)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            // MUST be your Google OAuth "Web application" client ID
            .requestIdToken(BuildConfig.WEB_CLIENT_ID)
            .build()
        gsc = GoogleSignIn.getClient(this, gso)

        binding.btnGoogle.setOnClickListener {
            setLoading(true)
            googleLauncher.launch(gsc.signInIntent)
        }
    }

    private fun exchangeIdTokenWithSupabase(idToken: String) {
        lifecycleScope.launch {
            try {
                val url = URL("${BuildConfig.SUPABASE_URL}/auth/v1/token?grant_type=id_token")
                val conn = withContext(Dispatchers.IO) {
                    (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "POST"
                        setRequestProperty("apikey", BuildConfig.SUPABASE_ANON_KEY)
                        setRequestProperty("Content-Type", "application/json")
                        doOutput = true
                        outputStream.use { os ->
                            val body = JSONObject().apply {
                                put("provider", "google")
                                put("id_token", idToken)
                            }.toString().toByteArray()
                            os.write(body)
                        }
                    }
                }

                val (code, text) = withContext(Dispatchers.IO) {
                    val code = conn.responseCode
                    val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                    code to stream.bufferedReader().use { it.readText() }
                }

                if (code !in 200..299) {
                    setLoading(false)
                    val err = text.ifBlank { "Unknown error" }
                    toast("Supabase auth failed: $code")
                    Log.e(TAG, "Supabase auth failed ($code): $err")
                    return@launch
                }

                // Parse Supabase Auth response and import session
                val json = JSONObject(text)
                val accessToken: String = json.optString("access_token", "")
                val refreshToken: String = json.optString("refresh_token", "")
                val tokenType: String = json.optString("token_type", "bearer")
                val expiresIn: Long = json.optLong("expires_in", 3600L)

                // Optional provider tokens (map empty string -> null)
                val providerToken: String? =
                    json.optString("provider_token", "").takeIf { it.isNotBlank() }
                val providerRefreshToken: String? =
                    json.optString("provider_refresh_token", "").takeIf { it.isNotBlank() }

                if (accessToken.isBlank()) {
                    setLoading(false)
                    toast("No access token from Supabase")
                    Log.e(TAG, "Supabase response missing access_token: $text")
                    return@launch
                }

                val session = UserSession(
                    accessToken = accessToken,
                    refreshToken = refreshToken,                 // non-null String
                    providerRefreshToken = providerRefreshToken, // nullable
                    providerToken = providerToken,               // nullable
                    expiresIn = expiresIn,                       // Long
                    tokenType = tokenType,
                    user = null
                )

                // Persist the session
                Supa.client.auth.importSession(session /* persist handled by session manager */)

                // Upsert profile
                upsertProfile()

                startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                finish()
            } catch (e: Exception) {
                setLoading(false)
                toast("Login error: ${e.message}")
                Log.e(TAG, "Login error", e)
            }
        }
    }

    private suspend fun upsertProfile() {
        try {
            val user = Supa.client.auth.currentUserOrNull() ?: return
            val email = user.email ?: return
            Supa.client.postgrest["user_profiles"].upsert(
                mapOf("id" to user.id, "email" to email)
            )
        } catch (e: Exception) {
            Log.w(TAG, "upsertProfile failed", e)
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.btnGoogle.isEnabled = !loading
        binding.progress.visibility = if (loading) View.VISIBLE else View.GONE
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    companion object {
        private const val TAG = "LoginActivity"
    }
}
