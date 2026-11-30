package com.example.app3b.ui.theme.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.app3b.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class TablaFragment : Fragment() {

    private lateinit var tableLayout: TableLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmptyMessage: TextView
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_tabla, container, false)
        tableLayout = view.findViewById(R.id.tableLayout)
        progressBar = view.findViewById(R.id.progressBarTabla)
        tvEmptyMessage = view.findViewById(R.id.tvEmptyMessage)
        
        consultarYMostrarDatos()
        return view
    }

    private fun consultarYMostrarDatos() {
        progressBar.visibility = View.VISIBLE
        tvEmptyMessage.visibility = View.GONE

        // Verificar si hay una sesión activa de Firebase Auth
        val currentUser = auth.currentUser
        if (currentUser == null) {
            progressBar.visibility = View.GONE
            tvEmptyMessage.text = "Inicia sesión para ver los datos de la tabla"
            tvEmptyMessage.visibility = View.VISIBLE
            Toast.makeText(requireContext(), "Debes iniciar sesión en la app para acceder a los datos", Toast.LENGTH_LONG).show()
            return
        }

        // Buscar tanto en la colección "users" (usada al registrar usuario) como en "usuarios"
        val collectionsToSearch = listOf("users", "usuarios")
        var loadedCount = 0
        var collectionsProcessed = 0

        for (collectionName in collectionsToSearch) {
            db.collection(collectionName)
                .get()
                .addOnSuccessListener { result ->
                    if (!isAdded) return@addOnSuccessListener
                    collectionsProcessed++

                    for (document in result) {
                        loadedCount++
                        val nombre = document.getString("nombre")
                            ?: document.getString("name")
                            ?: "Sin nombre"
                        val correo = document.getString("correo")
                            ?: document.getString("email")
                            ?: ""
                        val rol = document.getString("rol")
                            ?: document.getString("role")
                            ?: "Sin rol"

                        val detalle = if (correo.isNotEmpty()) "$correo ($rol)" else rol

                        val row = TableRow(requireContext())
                        row.setPadding(0, 12, 0, 12)

                        constituirCelda(nombre, row)
                        constituirCelda(detalle, row)

                        tableLayout.addView(row)
                    }

                    if (collectionsProcessed == collectionsToSearch.size) {
                        progressBar.visibility = View.GONE
                        if (loadedCount == 0) {
                            tvEmptyMessage.text = "No hay registros en Firebase"
                            tvEmptyMessage.visibility = View.VISIBLE
                        }
                    }
                }
                .addOnFailureListener { exception ->
                    if (!isAdded) return@addOnFailureListener
                    collectionsProcessed++
                    if (collectionsProcessed == collectionsToSearch.size) {
                        progressBar.visibility = View.GONE
                    }
                    Log.e("FirebaseError", "Error al obtener datos de $collectionName: ${exception.message}")
                    if (exception.message?.contains("PERMISSION_DENIED") == true) {
                        tvEmptyMessage.text = "Permiso denegado en reglas de Firestore"
                        tvEmptyMessage.visibility = View.VISIBLE
                        Toast.makeText(requireContext(), "Firestore: Permisos insuficientes. Configura las reglas en la consola de Firebase.", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(requireContext(), "Error Firebase ($collectionName): ${exception.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }
    }

    private fun constituirCelda(texto: String, row: TableRow) {
        val textView = TextView(requireContext())
        textView.text = texto
        textView.textSize = 14f
        textView.setPadding(4, 4, 4, 4)
        row.addView(textView)
    }
}
