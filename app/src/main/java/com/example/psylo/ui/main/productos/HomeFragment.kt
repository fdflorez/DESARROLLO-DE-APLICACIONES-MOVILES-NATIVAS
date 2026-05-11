package com.example.psylo.ui.main.productos

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.psylo.R
class HomeFragment : Fragment() {
    private val listaProductos = listOf(
        ProductosyOfertas( "Meditacion Guiada Online",  50000.0,  R.drawable.meditacion),
        ProductosyOfertas( "Emergencia y Prevencion Emociónal",  50000.0,  R.drawable.emergencia_emocional),
        ProductosyOfertas( "Material de Apoyo Emocinal",  100000.0,  R.drawable.material)
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recycler_productos)
        recyclerView.layoutManager = GridLayoutManager(requireContext(), 2)
        recyclerView.adapter = ProductoAdapter(listaProductos)
        return view


    }


}
