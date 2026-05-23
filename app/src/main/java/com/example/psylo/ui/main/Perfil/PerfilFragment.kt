package com.example.psylo.ui.main.perfil

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import coil.load
import coil.request.CachePolicy
import coil.transform.CircleCropTransformation
import com.example.psylo.R
import com.example.psylo.data.UsuarioRepository
import com.example.psylo.ui.main.Perfil.EditarPerfilFragment
import kotlinx.coroutines.launch

class PerfilFragment : Fragment() {
    private var ivFoto: ImageView? = null
    private var tvNombre: TextView? = null
    private var tvRol: TextView? = null
    private var tvCorreo: TextView? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_perfil, container, false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ivFoto = view.findViewById(R.id.iv_foto_perfil)
        tvNombre = view.findViewById(R.id.tv_perfil_nombre)
        tvRol = view.findViewById(R.id.tv_perfil_rol)
        tvCorreo = view.findViewById(R.id.tv_perfil_correo)

        val btnEditar = view.findViewById<Button>(R.id.btn_editar_perfil)

        btnEditar.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, EditarPerfilFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    override fun onResume() {
        super.onResume()
        cargarDatosUsuario()
    }

    private fun cargarDatosUsuario() {
        lifecycleScope.launch {
            val usuario = UsuarioRepository.obtenerUsuarioActual()
            Log.d("DEBUG_PERFIL", "foto_url: ${usuario?.foto_url}")

            if (usuario != null) {
                tvNombre?.text = "${usuario.nombres} ${usuario.apellidos}"
                tvCorreo?.text = usuario.correo ?: ""
                tvRol?.text = usuario.rol
                    .replaceFirstChar { it.uppercase() } //Cliente = cliente BDD

                Log.d("DEBUG_PERFIL", "Nombre: ${usuario.nombres} ${usuario.apellidos}")

                if (!usuario.foto_url.isNullOrEmpty()) {
                    val urlConTimestamp =
                        "${usuario.foto_url}?t=${System.currentTimeMillis()}"
                    ivFoto?.load(urlConTimestamp) {
                        transformations(CircleCropTransformation())
                        placeholder(R.mipmap.logopsylo)
                        error(R.mipmap.logopsylo)
                        memoryCachePolicy(CachePolicy.DISABLED)
                        diskCachePolicy(CachePolicy.DISABLED)
                    }
                    Log.d("DEBUG_PERFIL", "URL: $urlConTimestamp")
                } else {
                    Log.d("DEBUG_PERFIL", "Usuario es null o sin foto")
                    Toast.makeText(requireContext(), "No hay foto", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
