package com.example.psylo.ui.Auth

import android.content.Intent
import android.os.Bundle
import android.provider.ContactsContract
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.psylo.R
import com.example.psylo.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put


class RegistroActivity : AppCompatActivity() {

    private lateinit var et_nombres: EditText
    private lateinit var et_apellidos: EditText
    private lateinit var et_correo: EditText
    private lateinit var et_contreseña: EditText
    private lateinit var et_recontreseña: EditText
    private lateinit var re_check_terminos: CheckBox
    private lateinit var btn_registrar: TextView
    private lateinit var tvCuenta: TextView
    private lateinit var re_cuenta: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_registro)

        re_cuenta = findViewById(R.id.re_cuenta)
        re_cuenta.setOnClickListener {
            val intent = Intent(this@RegistroActivity, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        val rootView = findViewById<ViewGroup>(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            val bottomPadding = maxOf(systemBars.bottom, imeInsets.bottom)
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, bottomPadding
            )
            insets
        }

        et_nombres = findViewById(R.id.re_nombres)
        et_apellidos = findViewById(R.id.re_apellidos)
        et_correo = findViewById(R.id.re_correo)
        et_contreseña = findViewById(R.id.re_contreseña)
        et_recontreseña = findViewById(R.id.re_recontreseña)
        re_check_terminos = findViewById(R.id.re_check_terminos)
        btn_registrar = findViewById(R.id.btn_registrar)
        tvCuenta = findViewById(R.id.re_cuenta)

        //listener del boton registrar
        btn_registrar.setOnClickListener {
            val nombres = et_nombres.text.toString().trim()
            val apellidos = et_apellidos.text.toString().trim()
            val correo = et_correo.text.toString().trim()
            val contraseña = et_contreseña.text.toString().trim()
            val recontraseña = et_recontreseña.text.toString().trim()
            val terminos = re_check_terminos.isChecked

            //validaciones locales de los campos
            if (nombres.isEmpty() || apellidos.isEmpty() || correo.isEmpty() || contraseña.isEmpty() || recontraseña.isEmpty() || !terminos) {
                Toast.makeText(this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (contraseña != recontraseña) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (contraseña.length < 8) {
                Toast.makeText(this, "La contraseña debe tener al menos 8 caracteres", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!terminos) {
                Toast.makeText(this, "Acepte los términos y condiciones", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            //Registar en la base de datos
            lifecycleScope.launch {
                try {
                    //Paso 1: Registro correo y contraseña en la base de datos
                    SupabaseClient.client.auth.signUpWith(Email) {
                        email = correo
                        password = contraseña
                    }

                    val userId = SupabaseClient.client.auth.currentUserOrNull()?.id ?: ""

                    SupabaseClient.client.postgrest["usuarios"].insert(
                        buildJsonObject {
                            put("id", userId)
                            put("nombres", nombres)
                            put("apellidos", apellidos)
                        }
                    )


                    //paso 3: Redirigir usuario a login
                    runOnUiThread {
                        Toast.makeText(this@RegistroActivity, "Registro exitoso", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this@RegistroActivity, LoginActivity::class.java))
                        finish()

                    }
                }catch (e: Exception){
                    runOnUiThread {
                        Toast.makeText(this@RegistroActivity, "Error en el registro: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        //listener del texto de cuenta
        tvCuenta.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}