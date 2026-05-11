package com.example.psylo.ui.main.admin

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.psylo.R

class AdminFragment : Fragment() {
    
    private val listaFunciones = listOf(
        Funciones_Admin("Usuarios", R.drawable.usuarios),
        Funciones_Admin("Profesionales", R.drawable.profesionales),
        Funciones_Admin("Citas", R.drawable.citas),
        Funciones_Admin("Perfil", R.drawable.perfill)
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_admin, container, false)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recycler_productos)
        
        recyclerView.layoutManager = GridLayoutManager(requireContext(), 2)
        recyclerView.adapter = AdminFuncionesAdapter(listaFunciones)

        return view
    }
}
