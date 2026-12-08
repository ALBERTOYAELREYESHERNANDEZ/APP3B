package com.example.app3b.ui.theme.fragments

import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.app3b.R
import com.google.firebase.firestore.FirebaseFirestore

class TablaFragment : Fragment() {

    private lateinit var tableLayout: TableLayout
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_tabla, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tableLayout = view.findViewById(R.id.tableLayout)
        cargarUsuariosConFoto()
    }

    private fun cargarUsuariosConFoto() {
        db.collection("usuarios")
            .get()
            .addOnSuccessListener { result ->
                if (!isAdded) return@addOnSuccessListener

                // Mantener solo el encabezado (índice 0) y eliminar filas anteriores si existen
                if (tableLayout.childCount > 1) {
                    tableLayout.removeViews(1, tableLayout.childCount - 1)
                }
                for (document in result) {
                    val nombre = document.getString("nombre")
                        ?: document.getString("name")
                        ?: "Sin nombre"
                    val rol = document.getString("rol")
                        ?: document.getString("role")
                        ?: "Sin rol"
                    val rawUrlFoto = document.getString("foto")
                        ?: document.getString("urlFoto")
                        ?: document.getString("photoUrl")
                        ?: ""

                    val urlFoto = formatearUrlImagen(rawUrlFoto.trim())

                    val row = TableRow(requireContext()).apply {
                        setPadding(0, 12, 0, 12)
                    }

                    // Columna 1: Nombre del usuario
                    val tvNombre = TextView(requireContext()).apply {
                        text = nombre
                        textSize = 15f
                        setPadding(8, 8, 8, 8)
                    }
                    row.addView(tvNombre)

                    // Columna 2: Rol del usuario
                    val tvRol = TextView(requireContext()).apply {
                        text = rol
                        textSize = 15f
                        setPadding(8, 8, 8, 8)
                    }
                    row.addView(tvRol)

                    // Columna 3: Foto individual del usuario
                    val imgFoto = ImageView(requireContext()).apply {
                        layoutParams = TableRow.LayoutParams(150, 150)
                        scaleType = ImageView.ScaleType.CENTER_CROP
                        setPadding(8, 8, 8, 8)
                    }

                    if (urlFoto.isNotEmpty()) {
                        Glide.with(this)
                            .load(urlFoto)
                            .placeholder(android.R.drawable.ic_menu_gallery)
                            .error(android.R.drawable.ic_dialog_alert)
                            .listener(object : RequestListener<Drawable> {
                                override fun onLoadFailed(
                                    e: GlideException?,
                                    model: Any?,
                                    target: Target<Drawable>,
                                    isFirstResource: Boolean
                                ): Boolean {
                                    Log.e("TablaFragment", "Error al cargar imagen Glide para $nombre desde $urlFoto: ${e?.message}")
                                    return false
                                }

                                override fun onResourceReady(
                                    resource: Drawable,
                                    model: Any,
                                    target: Target<Drawable>?,
                                    dataSource: DataSource,
                                    isFirstResource: Boolean
                                ): Boolean {
                                    return false
                                }
                            })
                            .into(imgFoto)
                    } else {
                        imgFoto.setImageResource(android.R.drawable.ic_menu_camera)
                    }

                    row.addView(imgFoto)
                    tableLayout.addView(row)
                }
            }
            .addOnFailureListener { exception ->
                Log.e("FirestoreTabla", "Error al cargar usuarios: ${exception.message}")
            }
    }

    /**
     * Convierte enlaces de vista previa de Google Drive (ej. drive.google.com/file/d/ID/view)
     * a enlaces directos de imagen compatibles con Glide.
     */
    private fun formatearUrlImagen(url: String): String {
        if (url.contains("drive.google.com")) {
            val regex = Regex("""(?:file/d/|id=)([\w-]+)""")
            val match = regex.find(url)
            if (match != null) {
                val fileId = match.groupValues[1]
                return "https://lh3.googleusercontent.com/d/$fileId"
            }
        }
        return url
    }
}
