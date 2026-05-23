package com.example.psylo.data

import android.content.Context
import androidx.core.content.edit

object CredencialesManager {

    private const val PREF_NAME = "auth"
    private const val KEY_CORREO = "correo"
    private const val KEY_CONTRASEÑA = "contraseña"
    private const val KEY_HUELLA = "huella-activa"

    fun guardarCredenciales(context: Context, correo: String, contraseña: String){
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit {
                putString(KEY_CORREO, correo)
                    .putString(KEY_CONTRASEÑA, contraseña)
                    .putBoolean(KEY_HUELLA, true)
            }
            }



    fun limpiarCredenciales(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit {
                clear()
            }
    }

    fun huellaActiva(context: Context): Boolean =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_HUELLA,false)

    fun obtenerCorreo(context: Context): String? =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CORREO,null)

    fun obtenerContraseña(context: Context): String? =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CONTRASEÑA,null)


}