package com.example.app3b

import android.os.Bundle
import android.util.Log
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class TablaActivity : AppCompatActivity() {

    private lateinit var tableLayout: TableLayout
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tabla)

        // 1. Vincular el TableLayout del XML
        tableLayout = findViewById(R.id.tableLayout)

        // 2. Ejecutar la función para consultar Firebase
        consultarYMostrarDatos()
    }

    private fun consultarYMostrarDatos() {
        // Cambia "usuarios" por el nombre de tu colección en Firestore (ej. "mis_casas", "homes", etc.)
        db.collection("usuarios")
            .get()
            .addOnSuccessListener { result ->
                for (document in result) {
                    // Extraer los campos de cada documento (asegúrate de que coincidan con los de tu consola de Firebase)
                    val columna1 = document.getString("nombre") ?: "Sin nombre"
                    val columna2 = document.getString("rol") ?: "Sin rol"

                    // 3. Crear una nueva Fila (TableRow) por cada registro encontrado
                    val row = TableRow(this)
                    row.setPadding(0, 12, 0, 12)

                    // Crear la celda 1 (TextView)
                    constituirCelda(columna1, row)

                    // Crear la celda 2 (TextView)
                    constituirCelda(columna2, row)

                    // 4. Agregar la fila completa al TableLayout principal
                    tableLayout.addView(row)
                }
            }
            .addOnFailureListener { exception ->
                Log.e("FirebaseError", "Error al obtener los datos: ${exception.message}")
            }
    }

    // Función auxiliar para no repetir código al crear celdas de texto
    private fun constituirCelda(texto: String, row: TableRow) {
        val textView = TextView(this)
        textView.text = texto
        textView.textSize = 14sp
                textView.setPadding(4, 4, 4, 4)
        row.addView(textView)
    }
}