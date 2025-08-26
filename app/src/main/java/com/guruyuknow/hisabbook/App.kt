package com.guruyuknow.hisabbook

import android.app.Application
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object Supa {
    @Volatile private var _client: SupabaseClient? = null
    fun init(client: SupabaseClient) { _client = client }
    val client: SupabaseClient
        get() = _client ?: error("Supabase not initialized. Check App in AndroidManifest.")
}

class App : Application() {
    override fun onCreate() {
        super.onCreate()

        val url = BuildConfig.SUPABASE_URL
        val anon = BuildConfig.SUPABASE_ANON_KEY

        require(url.isNotBlank()) { "BuildConfig.SUPABASE_URL is empty" }
        require(anon.isNotBlank()) { "BuildConfig.SUPABASE_ANON_KEY is empty" }

        val client = createSupabaseClient(url, anon) {
            install(Auth)
            install(Postgrest)
            install(Storage)
        }
        Supa.init(client)
    }
}
