package com.example.psylo

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.storage.Storage

object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = "https://wljhlgrzswcbizxzqtzj.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6IndsamhsZ3J6c3djYml6eHpxdHpqIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzkyMzA1ODcsImV4cCI6MjA5NDgwNjU4N30.TRZJDdka766ZsgVQRh683l3zsNY_tOh2WYyNYyntG1c"
    ){
        install(Postgrest)
        install(Auth)
        install(Storage)

    }

}