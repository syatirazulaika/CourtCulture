package com.courtculture.app.util

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.GoTrue
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = "https://yizjhiowingfuwcmzqqf.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InlpempoaW93aW5nZnV3Y216cXFmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3Nzk2Njc0NTUsImV4cCI6MjA5NTI0MzQ1NX0._Ndok3YBTEUC_bcDeRc0j902IpjiOAPxi43Ocb-P1U4"
    ) {
        install(GoTrue)
        install(Postgrest)
        install(Storage)
    }
}