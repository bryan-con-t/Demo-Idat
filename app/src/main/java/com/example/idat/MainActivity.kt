package com.example.idat

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    private lateinit var etNombre : EditText
    private lateinit var etCurso : EditText
    private lateinit var etNota : EditText
    private lateinit var listView : ListView
    private lateinit var btnAgregar : Button
    private lateinit var btnEditar : Button
    private lateinit var btnEliminar : Button

    private val alumnosList = mutableListOf<Alumno>()
    private lateinit var adapter : ArrayAdapter<String>
    private var alumnoSeleccionado : Alumno? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        etNombre = findViewById(R.id.etNombre)
        etCurso = findViewById(R.id.etCurso)
        etNota = findViewById(R.id.etNota)
        listView = findViewById(R.id.listViewAlumnos)
        btnAgregar = findViewById(R.id.btnAgregar)
        btnEditar = findViewById(R.id.btnActualizar)
        btnEliminar = findViewById(R.id.btnEliminar)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1)
        listView.adapter = adapter

        escucharAlumnos();

        btnAgregar.setOnClickListener { agregarAlumno() }
        btnEditar.setOnClickListener { actualizarAlumno() }
        btnEliminar.setOnClickListener { eliminarAlumno() }

        listView.setOnItemClickListener { _, _, position, _ ->
            alumnoSeleccionado = alumnosList[position]
            etNombre.setText(alumnoSeleccionado!!.nombre)
            etCurso.setText(alumnoSeleccionado!!.curso)
            etNota.setText(alumnoSeleccionado!!.nota.toString())
        }
    }

    private fun agregarAlumno() {
        val alumno = hashMapOf(
            "nombre" to etNombre.text.toString(),
            "curso" to etCurso.text.toString(),
            "nota" to etNota.text.toString().toInt()
        )

        FirestoreUtil.db.collection("alumnos")
            .add(alumno)
    }

    private fun actualizarAlumno() {
        val id = alumnoSeleccionado?.id ?: return

        FirestoreUtil.db.collection("alumnos")
            .document(id)
            .update(
                "nombre", etNombre.text.toString(),
                "curso", etCurso.text.toString(),
                "nota", etNota.text.toString().toInt()
            )
    }

    private fun eliminarAlumno() {
        val id = alumnoSeleccionado?.id ?: return

        FirestoreUtil.db.collection("alumnos")
            .document(id)
            .delete()
    }

    private fun escucharAlumnos() {
        FirestoreUtil.db.collection("alumnos")
            .addSnapshotListener { snapshots, _ ->
                alumnosList.clear()
                adapter.clear()

                for (doc in snapshots!!) {
                    val alumno = Alumno(
                        id = doc.id,
                        nombre = doc.getString("nombre") ?: "",
                        curso = doc.getString("curso") ?: "",
                        nota = doc.get("nota").toString().toInt()
                    )
                    alumnosList.add(alumno)
                    adapter.add("${alumno.nombre} - ${alumno.curso} - Nota: ${alumno.nota}")
                }
            }
    }
}