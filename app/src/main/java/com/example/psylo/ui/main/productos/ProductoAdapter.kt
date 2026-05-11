package com.example.psylo.ui.main.productos

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.psylo.R
import java.text.NumberFormat
import java.util.Locale

class ProductoAdapter(private val productos: List<ProductosyOfertas>) :
    RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder>() {

    class ProductoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imagen: ImageView = itemView.findViewById(R.id.imagen_producto)
        val nombre: TextView = itemView.findViewById(R.id.Paquete_nombre)
        val precio: TextView = itemView.findViewById(R.id.Paquete_precio)
        val btnAgregar: Button = itemView.findViewById(R.id.btn_agregar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto, parent, false)
        return ProductoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
        val producto = productos[position]
        holder.nombre.text = producto.nombre

        // Formatear el precio con puntos (formato Colombia)
        val formato = NumberFormat.getInstance(Locale("es", "CO"))
        holder.precio.text = "$ ${formato.format(producto.precio)}"

        holder.imagen.setImageResource(producto.imagenRes)

        holder.btnAgregar.setOnClickListener {
            // Acción para el botón si se requiere
        }
    }

    override fun getItemCount(): Int = productos.size
}
