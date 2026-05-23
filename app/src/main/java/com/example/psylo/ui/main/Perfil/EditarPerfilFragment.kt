package com.example.psylo.ui.main.Perfil

import android.Manifest
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import coil.load
import coil.transform.CircleCropTransformation
import com.example.psylo.data.UsuarioRepository
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch
import java.io.File
import com.example.psylo.R
import com.example.psylo.SupabaseClient

class EditarPerfilFragment : Fragment() {
    private var uriFotoSeleccionada: Uri? = null
    private lateinit var  ivEditarFoto: ImageView
    private lateinit var archivoFotoTemp: File
    private val lanzadorPermisoCamara =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ){concedido ->
            if(concedido){
                abrirCamara()
            }else{
                Toast.makeText(
                    requireContext(),
                    "Se necesita el permiso de la camara",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    private val lanzadorCamara =
        registerForActivityResult(
            ActivityResultContracts.TakePicture()
        ) { exito ->
            if (exito) {
                uriFotoSeleccionada = Uri.fromFile(archivoFotoTemp)
                ivEditarFoto.load(uriFotoSeleccionada) {
                    transformations(CircleCropTransformation())
                }
            }
        }

    private val lanzadorGaleria =
        registerForActivityResult(
            ActivityResultContracts.GetContent()
        ){uri ->
            if(uri != null){
                uriFotoSeleccionada = uri
                ivEditarFoto.load(uriFotoSeleccionada){
                    transformations(CircleCropTransformation())
                }
            }
        }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_editar_perfil, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ivEditarFoto = view.findViewById(R.id.iv_editar_foto)
        val ivCamaraIcon = view.findViewById<ImageView>(R.id.iv_camara_icon)
        val etNombres = view.findViewById<EditText>(R.id.et_editar_nombres)
        val etApellidos = view.findViewById<EditText>(R.id.et_editar_apellidos)
        val etCorreo = view.findViewById<EditText>(R.id.et_editar_correo)
        val etContrasena = view.findViewById<EditText>(R.id.et_editar_contrasena)
        val etReContrasena = view.findViewById<EditText>(R.id.et_editar_recontrasena)
        val btnGuardar = view.findViewById<Button>(R.id.btn_guardar_perfil)

        //Cargar los datos actuales en los capos para que el usuario los pueda editar
        lifecycleScope.launch {
            val usuario = UsuarioRepository.obtenerUsuarioActual()
            if (usuario != null) {
                etNombres.setText(usuario.nombres)
                etApellidos.setText(usuario.apellidos)
                etCorreo.setText(usuario.correo)

                if (!usuario.foto_url.isNullOrEmpty()) {
                    ivEditarFoto.load(usuario.foto_url) {
                        transformations(CircleCropTransformation())
                        placeholder(R.mipmap.logopsylo)
                        error(R.mipmap.logopsylo)
                    }
                }
            }
        }

        //muestre las opciones de la camara al hacer click en el icono

        ivCamaraIcon.setOnClickListener {
            mostrarOpcionesFoto()
        }

        btnGuardar.setOnClickListener {
            guardarCambios(etNombres,etApellidos,etCorreo,etContrasena,etReContrasena)
        }


    }

    private fun mostrarOpcionesFoto(){
        Log.d("DEBUG_CAMARA","mostrarOpcionesFoto")
        val opciones = arrayOf("Tomar foto","Seleccionar foto de la galeria")
        AlertDialog.Builder(requireContext())
            .setTitle("Foto de Perfil")
            .setItems(opciones){_,indice ->
                Log.d("DEBUG_CAMARA","indice: $indice")
                when(indice){
                    0 -> verificarPermisoCamara()
                    1 -> lanzadorGaleria.launch("image/*")
                }
            }
            .show()
    }
    private fun verificarPermisoCamara(){
        when{
            ContextCompat.checkSelfPermission(
                requireContext(), Manifest.permission.CAMERA
            )== PackageManager.PERMISSION_GRANTED ->{
                abrirCamara()
            }

            shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) ->{
                AlertDialog.Builder(requireContext())
                    .setTitle("Permiso necesario")
                    .setMessage("Se necesita el permiso para acceder a la camara")
                    .setPositiveButton("Aceptar"){_,_ ->
                        lanzadorPermisoCamara.launch(Manifest.permission.CAMERA)
                    }
                    .setNegativeButton("Cancelar",null)
                    .show()
            }
            else ->{
                lanzadorPermisoCamara.launch(Manifest.permission.CAMERA)
            }

        }
    }

    private fun abrirCamara(){
        val carpeta = File(requireContext().cacheDir,"images")
        carpeta.mkdirs()

        archivoFotoTemp = File(carpeta,"foto_perfil_temp.jpg")

        val uri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            archivoFotoTemp
        )
        lanzadorCamara.launch(uri)
    }

    private fun guardarCambios(
        etNombres: EditText,
        etApellidos: EditText,
        etCorreo: EditText,
        etContrasena: EditText,
        etReContrasena: EditText
    ){
        val nombres = etNombres.text.toString().trim()
        val apellidos = etApellidos.text.toString().trim()
        val correo = etCorreo.text.toString().trim()
        val contrasena = etContrasena.text.toString()
        val reContrasena = etReContrasena.text.toString()

        if(nombres.isEmpty() || apellidos.isEmpty() || correo.isEmpty()){
            Toast.makeText(requireContext(),"Todos los campos son obligatorios",Toast.LENGTH_SHORT).show()
            return
        }

        if(contrasena.isNotEmpty() && contrasena != reContrasena){
            Toast.makeText(requireContext(),"Las contraseñas no coinciden",Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try{
                var fotoUrl: String? = null
                if (uriFotoSeleccionada != null){
                    fotoUrl = UsuarioRepository.subirFotoPerfil(
                        requireContext(),
                        uriFotoSeleccionada!!
                    )
                    Log.d("DEBUG_CAMARA","fotoUrl retornada: $fotoUrl")
                }else{
                    Log.d("DEBUG_CAMARA","No hay foto seleccionada")
                }

                UsuarioRepository.actualizarPerfil(
                    nombres = nombres,
                    apellidos = apellidos,
                    correo = correo,
                    fotoUrl = fotoUrl
                )

                //Cambiar contrase en supabase solo si el usuario ingresó

                if (contrasena.isNotEmpty()){
                    SupabaseClient.client.auth.updateUser {
                        password = contrasena
                    }
                }

                activity?.runOnUiThread {
                    Toast.makeText(requireContext(),"Perfil actualizado",Toast.LENGTH_SHORT).show()
                    parentFragmentManager.popBackStack()
                }

            }catch (e: Exception){
                activity?.runOnUiThread {
                    Toast.makeText(requireContext(),"Error al actualizar el perfil",Toast.LENGTH_SHORT).show()
                }
            }
        }


    }

}