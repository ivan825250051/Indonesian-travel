package com.indonesiatravelog.app.data

import com.indonesiatravelog.app.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.serializer.KotlinXSerializer
import io.github.jan.supabase.storage.Storage
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json

object SupabaseModule {
    @OptIn(ExperimentalSerializationApi::class)
    val json: Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = true
        explicitNulls = false
        isLenient = true
    }

    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_KEY
        ) {
            defaultSerializer = KotlinXSerializer(json)
            install(Auth) {
                scheme = "indonesiatravelog"
                host = "login-callback"
            }
            install(Postgrest)
            install(Storage)
        }
    }
}

object ErrorFormatter {
    fun clean(err: Throwable, fallback: String = "Terjadi kesalahan koneksi."): String =
        cleanMessage(err.message, fallback)

    fun cleanMessage(raw: String?, fallback: String = "Terjadi kesalahan koneksi."): String {
        if (raw.isNullOrBlank()) return fallback
        val markers = listOf("\nURL:", "URL:", "\nHeaders:", "Headers:", "\nHttp status")
        var cutIndex = raw.length
        for (marker in markers) {
            val idx = raw.indexOf(marker, ignoreCase = true)
            if (idx in 0 until cutIndex) {
                cutIndex = idx
            }
        }
        val stripped = raw.substring(0, cutIndex).trim()
        val firstLine = stripped.lineSequence().firstOrNull()?.trim().orEmpty()

        return when {
            stripped.contains("PGRST201", ignoreCase = true) ||
                stripped.contains("more than one relationship", ignoreCase = true) ->
                "Gagal memuat relasi data dari server."
            stripped.contains("violates not-null constraint", ignoreCase = true) ->
                "Data wajib profil belum lengkap."
            stripped.contains("unique", ignoreCase = true) ||
                stripped.contains("duplicate key", ignoreCase = true) ->
                "Data sudah digunakan, silakan coba nilai lain."
            stripped.contains("Invalid login credentials", ignoreCase = true) ->
                "Email atau password salah."
            stripped.contains("User already registered", ignoreCase = true) ->
                "Email sudah terdaftar. Silakan login."
            stripped.contains("Email not confirmed", ignoreCase = true) ->
                "Email belum dikonfirmasi. Cek inbox Anda."
            stripped.contains("Unable to resolve host", ignoreCase = true) ||
                stripped.contains("Failed to connect", ignoreCase = true) ||
                stripped.contains("timeout", ignoreCase = true) ->
                "Koneksi internet bermasalah. Periksa jaringan Anda."
            firstLine.isBlank() -> fallback
            firstLine.length > 140 -> firstLine.take(137) + "..."
            else -> firstLine
        }
    }
}
