package com.example.psylo.ui.inicio

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.psylo.R
import com.example.psylo.ui.Auth.LoginActivity
import com.example.psylo.ui.Auth.RegistroActivity

class InicioActivity : AppCompatActivity() {

    private lateinit var btnIngresar: Button
    private lateinit var tvRegistrate: TextView



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_inicio)

        btnIngresar = findViewById(R.id.btn_ingresar)
        btnIngresar.setOnClickListener {

            startActivity(Intent(this, LoginActivity::class.java))
        }
        tvRegistrate = findViewById(R.id.tv_Registrase)
        tvRegistrate.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
            finish()
        }
    }
}