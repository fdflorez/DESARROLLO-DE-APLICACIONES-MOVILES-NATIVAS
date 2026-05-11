package com.example.psylo.ui.main.admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.psylo.R

class AdminFuncionesAdapter(
    private val funciones: List<Funciones_Admin>,
    private val onItemClick: (Funciones_Admin) -> Unit = {}
) :
    RecyclerView.Adapter<AdminFuncionesAdapter.AdminViewHolder>() {

    class AdminViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imagen: ImageView = itemView.findViewById(R.id.imagen_funcion)
        val nombre: TextView = itemView.findViewById(R.id.nombre_funcion)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_funcion, parent, false)
        return AdminViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminViewHolder, position: Int) {
        val funcion = funciones[position]
        holder.nombre.text = funcion.nombre
        holder.imagen.setImageResource(funcion.imagenRes)
        holder.itemView.setOnClickListener { onItemClick(funcion) }
    }

    override fun getItemCount(): Int = funciones.size
}
