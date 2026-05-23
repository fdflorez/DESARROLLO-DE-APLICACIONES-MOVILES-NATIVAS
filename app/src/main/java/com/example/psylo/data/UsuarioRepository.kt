package com.example.psylo.data

import android.util.Log
import com.example.psylo.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.selects.select
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.Locale.filter



@Serializable
data class UsuarioData(
    val id: String,
    val nombres: String,
    val apellidos: String,
    val correo: String? = null,
    val rol: String = "cliente",
    val foto_url: String? = null

)
object UsuarioRepository {




    suspend fun existeUsuario(userId: String):Boolean {
        return try{
            val resultado = SupabaseClient.client
                .postgrest["usuarios"]
                .select (Columns.raw("id")){
                    filter {
                        eq("id", userId)
                    }
                }
                .data
            resultado != "[]" && resultado.isNotEmpty()
        }catch (e: Exception){
            Log.e("UsuarioRepository", "Error en existeUsuario: ${e.message}")
            false
        }
    }

    suspend fun obtenerUsuarioActual(): UsuarioData?{
        val userId = SupabaseClient.client.auth.currentUserOrNull()?.id?:return null
        return try {
            SupabaseClient.client
                .postgrest["usuarios"]
                .select{
                    filter {
                        eq("id", userId)

                    }
                }
                .decodeList<UsuarioData>()
                .firstOrNull()
        }catch (e: Exception){
            Log.e("UsuarioRepository", "Error al obtener el usuario actual", e)
            null
        }
    }

    suspend fun insertarUsuario(
        id: String,
        nombres: String,
        apellidos: String,
        correo: String? = null
    ){
        Log.d("UsuarioRepository", "Insertando usuario con ID: $id")
        val datos = buildJsonObject {
            put("id", id)
            put("nombres", nombres)
            put("apellidos", apellidos)
            if (correo != null) put("correo", correo)
        }
        SupabaseClient.client.postgrest["usuarios"].insert(datos)
    }

    suspend fun obtenerRolActual(): String{
        return try {
            val userId = SupabaseClient.client.auth.currentUserOrNull()?.id?:return "cliente"
            Log.d("UsuarioRepository", "userId: $userId")
            val resultado = SupabaseClient.client
                .postgrest["usuario"]
                .select {
                    filter {
                        eq("id", userId)
                    }
                }
                .decodeList<UsuarioData>()
            resultado.firstOrNull()?.rol?: "cliente"

        }catch (e: Exception){
            "cliente"
        }

    }

    suspend fun actualizarPerfil(
        nombres: String,
        apellidos: String,
        correo: String? = null,
        fotoUrl: String? = null
    ){
        val userId = SupabaseClient.client.auth
            .currentUserOrNull()?.id ?: return

        val datos = buildJsonObject {
            put("nombres", nombres)
            put("apellidos", apellidos)
            put("correo", correo)
            //Solo incluir la foto si se subio una foto nueva
            if(fotoUrl != null) put("foto_url", fotoUrl)
        }

        SupabaseClient.client.postgrest["usuarios"]
            .update(datos){
                filter { eq("id", userId) }
            }
    }

    suspend fun subirFotoPerfil(
        contexto: android.content.Context,
        uri: android.net.Uri
    ): String {
        val userId = SupabaseClient.client.auth
            .currentUserOrNull()?.id ?: return ""

        val bytes = if (uri.scheme == "content") {
            contexto.contentResolver.openInputStream(uri)?.readBytes()
        }else{
            java.io.File(uri.path!!).readBytes()
        }?:return ""

        val rutaArchivo = "perfil_$userId.jpg"

        SupabaseClient.client.storage["avatars"]
            .upload(
                path = rutaArchivo,
                data = bytes,
                options = {upsert = true}
            )

        return  SupabaseClient.client.storage["avatars"]
            .publicUrl(rutaArchivo)

    }




}