package com.example.app3b

import android.os.Bundle
import android.util.Log
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class TablaActivity : AppCompatActivity() {

    private lateinit var tableLayout: TableLayout
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tabla)

        tableLayout = findViewById(R.id.tableLayout)
        consultarYMostrarDatos()
    }

    private fun consultarYMostrarDatos() {
        if (auth.currentUser == null) {
            Toast.makeText(this, "Debes iniciar sesión para consultar los datos", Toast.LENGTH_LONG).show()
            return
        }

        val collectionsToSearch = listOf("users", "usuarios")

        for (collectionName in collectionsToSearch) {
            db.collection(collectionName)
                .get()
                .addOnSuccessListener { result ->
                    for (document in result) {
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

                        val row = TableRow(this)
                        row.setPadding(0, 12, 0, 12)

                        constituirCelda(nombre, row)
                        constituirCelda(detalle, row)

                        tableLayout.addView(row)
                    }
                }
                .addOnFailureListener { exception ->
                    Log.e("FirebaseError", "Error al obtener datos de $collectionName: ${exception.message}")
                    Toast.makeText(this, "Error Firebase: ${exception.message}", Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun constituirCelda(texto: String, row: TableRow) {
        val textView = TextView(this)
        textView.text = texto
        textView.textSize = 14f
        textView.setPadding(4, 4, 4, 4)
        row.addView(textView)
    }
}
