package com.example.psylo.ui.main.admin

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.psylo.R

class ProfesionalesFragment : Fragment() {

    private val listaFuncionesProfesionales = listOf(
        Funciones_Admin("Panel de Servicios", R.drawable.servicios),
        Funciones_Admin("Historial de Servicios", R.drawable.histserv),
        Funciones_Admin("Perfil del profesional", R.drawable.perfill)
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profesionales, container, false)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recycler_profesionales)

        recyclerView.layoutManager = GridLayoutManager(requireContext(), 2)
        recyclerView.adapter = AdminFuncionesAdapter(listaFuncionesProfesionales)

        return view
    }
}
