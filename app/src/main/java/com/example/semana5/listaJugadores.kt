package com.example.semana5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.semana5.ui.theme.Semana5Theme
import com.google.firebase.database.database

// Modelo de datos
data class Futbolista(
    val nombre: String = "",
    val nacionalidad: String = "",
    val equipo: String = ""
)

class listaJugadores : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Semana5Theme {
                PantallaJugadores()
            }
        }
    }
}

@Composable
fun PantallaJugadores() {
    val listaJugadores = remember { mutableStateListOf<Futbolista>() }
    var mostrarFormulario by remember { mutableStateOf(false) }

    var nombre by remember { mutableStateOf(TextFieldValue("")) }
    var nacionalidad by remember { mutableStateOf(TextFieldValue("")) }
    var equipo by remember { mutableStateOf(TextFieldValue("")) }

    // Firebase
    val database = com.google.firebase.Firebase.database
    val jugadoresRef = database.getReference("jugadores")

    // Función para guardar en Firebase
    fun guardarEnFirebase() {
        jugadoresRef.setValue(listaJugadores.toList())
    }

    Scaffold(
        floatingActionButton = {
            if (!mostrarFormulario) {
                ExtendedFloatingActionButton(
                    onClick = { mostrarFormulario = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = "Agregar") },
                    text = { Text("Agregar Jugador") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            if (mostrarFormulario) {
                // FORMULARIO
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Agregar Futbolista", style = MaterialTheme.typography.headlineSmall)

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = nacionalidad,
                        onValueChange = { nacionalidad = it },
                        label = { Text("Nacionalidad") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = equipo,
                        onValueChange = { equipo = it },
                        label = { Text("Equipo") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(onClick = {
                            mostrarFormulario = false
                        }) {
                            Text("Cancelar")
                        }

                        Button(onClick = {
                            if (nombre.text.isNotBlank() &&
                                nacionalidad.text.isNotBlank() &&
                                equipo.text.isNotBlank()
                            ) {
                                val nuevoJugador = Futbolista(
                                    nombre = nombre.text,
                                    nacionalidad = nacionalidad.text,
                                    equipo = equipo.text
                                )

                                listaJugadores.add(0, nuevoJugador) // Insertar al principio
                                guardarEnFirebase()

                                // Limpiar y volver
                                nombre = TextFieldValue("")
                                nacionalidad = TextFieldValue("")
                                equipo = TextFieldValue("")
                                mostrarFormulario = false
                            }
                        }) {
                            Text("Guardar")
                        }
                    }
                }
            } else {
                // LISTA
                Column(modifier = Modifier.fillMaxSize()) {
                    Text("Lista de Futbolistas", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn {
                        items(listaJugadores) { jugador ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                elevation = CardDefaults.cardElevation(4.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Nombre: ${jugador.nombre}")
                                    Text("Nacionalidad: ${jugador.nacionalidad}")
                                    Text("Equipo: ${jugador.equipo}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
