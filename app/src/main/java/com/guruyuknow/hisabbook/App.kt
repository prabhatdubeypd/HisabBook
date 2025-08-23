package com.guruyuknow.hisabbook

import android.app.Application
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

// ---- SAFE SINGLETON (no lateinit crash) ----
object Supa {
    @Volatile
    private var _client: SupabaseClient? = null

    fun init(client: SupabaseClient) {
        _client = client
    }

    val client: SupabaseClient
        get() = _client ?: error(
            "Supabase not initialized. Ensure App.onCreate() ran and AndroidManifest.xml has android:name=\".App\"."
        )
}

class App : Application() {
    override fun onCreate() {
        super.onCreate()

        val url = "https://your-project.supabase.co"
        val anon = "your-anon-key"

        val client = createSupabaseClient(url, anon) {
            install(Auth)       // Authentication
            install(Postgrest)  // Database access
            install(Storage)    // File storage
        }

        Supa.init(client)
    }
}
