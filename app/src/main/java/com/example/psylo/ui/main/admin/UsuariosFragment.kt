package com.example.psylo.ui.main.admin

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.psylo.R
import com.example.psylo.ui.main.productos.HomeFragment

class UsuariosFragment : Fragment() {

    private val listaFuncionesUsuarios = listOf(
        Funciones_Admin("Pantalla de inicio", R.drawable.inicio),
        Funciones_Admin("Catálogo de productos", R.drawable.products),
        Funciones_Admin("Detalle de producto", R.drawable.detallprod),
        Funciones_Admin("Carrito de compras", R.drawable.carrito),
        Funciones_Admin("Pasarela de pagos", R.drawable.pagos),
        Funciones_Admin("Perfil de usuario", R.drawable.perfill)
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_usuarios, container, false)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recycler_usuarios)

        recyclerView.layoutManager = GridLayoutManager(requireContext(), 2)
        recyclerView.adapter = AdminFuncionesAdapter(listaFuncionesUsuarios) { funcion ->
            if (funcion.nombre == "Catálogo de productos") {
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, HomeFragment())
                    .addToBackStack(null)
                    .commit()
            }
        }

        return view
    }
}
