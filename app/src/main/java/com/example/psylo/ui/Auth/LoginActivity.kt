package com.example.psylo.ui.Auth

import android.content.Intent
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.psylo.R
import com.example.psylo.SupabaseClient
import com.example.psylo.data.CredencialesManager
import com.example.psylo.data.UsuarioRepository
import com.example.psylo.ui.MainActivity
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import kotlinx.coroutines.launch


class LoginActivity : AppCompatActivity() {
    private lateinit var tv_registrase: TextView
    private lateinit var btnIniciarSesion: Button

    private lateinit var layoutgoogle: LinearLayout
    private lateinit var tvhuella: TextView
    private lateinit var etCorreo: EditText
    private lateinit var etContraseña: EditText
    private lateinit var tvReContraseña: TextView




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }



        //Referenciar las vistas de XML
        etCorreo = findViewById(R.id.et_Email_login)
        etContraseña = findViewById(R.id.et_password)
        btnIniciarSesion = findViewById(R.id.btn_iniciar_sesion)
        tv_registrase = findViewById(R.id.tv_Registrase)
        tvReContraseña = findViewById(R.id.tv_Olvido_Contraseña)
        layoutgoogle = findViewById(R.id.btn_google)
        tvhuella = findViewById(R.id.tv_inc_biometrico)


        tv_registrase.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
            finish()
        }
        tvReContraseña.setOnClickListener {
            Toast.makeText(this, "proximamente", Toast.LENGTH_SHORT).show()
        }
        btnIniciarSesion.setOnClickListener {
            iniciarSesion()
        }
        layoutgoogle.setOnClickListener {
            iniciarSesionConGoogle()
        }
        tvhuella.setOnClickListener {
            mostrarDialogoHuella()
        }

    }

    private fun mostrarDialogoHuella() {
        val excutor = ContextCompat.getMainExecutor(this)
        val biometricPrompt = BiometricPrompt(this, excutor,
            object : BiometricPrompt.AuthenticationCallback() {

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    val correo = CredencialesManager.obtenerCorreo(this@LoginActivity)
                    val contraseña = CredencialesManager.obtenerContraseña(this@LoginActivity)
                    if (correo != null && contraseña != null) {
                        lifecycleScope.launch {
                            try {
                                SupabaseClient.client.auth.signInWith(Email) {
                                    email = correo
                                    password = contraseña
                                }
                                irAPantallaPrincipal()
                            } catch (e: Exception) {
                                runOnUiThread {
                                    Toast.makeText(
                                        this@LoginActivity, "Error al iniciar sesión: ${e.message}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    } else {
                        Toast.makeText(
                            this@LoginActivity,
                            "Primero debes iniciar sesión manualmente una vez",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                         override fun onAuthenticationError(errorCode: Int, errString: CharSequence){
                             if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                                 errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                                 Toast.makeText(
                                     this@LoginActivity,
                                     "Error biometrico: $errString",
                                     Toast.LENGTH_SHORT
                                 ).show()
                             }
                         }

                         override fun onAuthenticationFailed() {
                             Toast.makeText(this@LoginActivity,
                                 "Huella no reconocida, intente de nuevo",
                                 Toast.LENGTH_SHORT
                             ).show()
                         }
                     })

            val promptInfo = BiometricPrompt.PromptInfo.Builder()
                .setTitle("Iniciar Sesión con Huella")
                .setSubtitle("Utiliza tu Huella para Iniciar Sesión")
                .setNegativeButtonText("Cancelar")
                .build()

            biometricPrompt.authenticate(promptInfo)

    }

    private fun iniciarSesion(){
        val correo = etCorreo.text.toString().trim()
        val contraseña = etContraseña.text.toString().trim()

        if (correo.isEmpty() || contraseña.isEmpty()){
            Toast.makeText(this, "por favor ingresa tu correo y comtraseña", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                SupabaseClient.client.auth.signInWith(Email) {
                    email = correo
                    password = contraseña
                }

                //guardar credenciales localmente para habilitar huella
                CredencialesManager.guardarCredenciales(this@LoginActivity, correo, contraseña)
                irAPantallaPrincipal()
            } catch (e: Exception) {
                val mensaje = when{
                    e.message?.contains("Invalid login credentials")== true -> "Credenciales invalidas"
                    else -> "Error al iniciar sesión: ${e.message}"
                }
                runOnUiThread {
                    Toast.makeText(this@LoginActivity, mensaje, Toast.LENGTH_SHORT).show()
                }

                }
            }
        }


    private fun iniciarSesionConGoogle(){
        lifecycleScope.launch {
            try{
                val googleIdOption= GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId("114816955691-b1i6s6arilhu5kfa2su0stcfh04ajg8p.apps.googleusercontent.com")
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val credentialManager = CredentialManager.create(this@LoginActivity)
                val result = credentialManager.getCredential(this@LoginActivity, request)

                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
                //Enviar el token de google a supabase
                SupabaseClient.client.auth.signInWith(IDToken){
                    idToken = googleIdTokenCredential.idToken
                    provider = Google
                }

                val user = SupabaseClient.client.auth.currentUserOrNull()
                if (user != null) {
                    val existe = UsuarioRepository.existeUsuario(user.id)

                    if (!existe) {
                        val nombreCompleto = user.userMetadata
                            ?.get("full_name")?.toString()
                            ?.replace("\"", "") ?: ""

                        val partes = nombreCompleto.split(" ")
                        val nombres = partes.getOrNull(0) ?: "Usuario"
                        val apellidos = if (partes.size > 1) partes.drop(1).joinToString(" ") else ""

                        UsuarioRepository.insertarUsuario(user.id, nombres, apellidos, user.email)
                    }
                }
                irAPantallaPrincipal()
            }catch (e: Exception){
                runOnUiThread {
                    Toast.makeText(this@LoginActivity, "Error al iniciar sesión con Google: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

        private fun irAPantallaPrincipal(){
            startActivity(Intent(this, MainActivity::class.java))
            finishAffinity()//despues de login no puede retroceder
        }
    }

