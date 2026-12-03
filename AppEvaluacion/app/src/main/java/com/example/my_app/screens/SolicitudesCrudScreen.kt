package com.example.my_app.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.my_app.viewmodel.CimUcViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolicitudesCrudScreen(
    onBack: () -> Unit,
    vm: CimUcViewModel = viewModel()
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var proyecto by remember { mutableStateOf("Torre Peñuelas I+D") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestión Solicitudes (API)") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Indicador UF desde API Externa (Mindicador.cl)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Valor UF Hoy (API Externa):", fontWeight = FontWeight.Bold)
                    Text(vm.valorUF, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                }
            }

            // 2. Formulario CREATE (POST al Microservicio Spring Boot)
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre o Empresa") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo electrónico") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = proyecto,
                onValueChange = { proyecto = it },
                label = { Text("Proyecto I+D de interés") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    vm.crearSolicitud(nombre, correo, proyecto) {
                        nombre = ""
                        correo = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Crear Solicitud en Servidor (POST)")
            }

            vm.mensajeEstado?.let {
                Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
            }

            HorizontalDivider()

            // 3. Listado READ / UPDATE / DELETE
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Solicitudes en BD (${vm.solicitudes.size})", fontWeight = FontWeight.Bold)
                TextButton(onClick = { vm.cargarDatosIniciales() }) {
                    Text("Recargar")
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(vm.solicitudes) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(item.nombreSolicitante, fontWeight = FontWeight.Bold)
                            Text("Proyecto: ${item.proyectoInteres}", style = MaterialTheme.typography.bodySmall)
                            Text("Correo: ${item.correo} | Estado: ${item.estado}", style = MaterialTheme.typography.labelSmall)
                            Row(
                                modifier = Modifier.padding(top = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (item.estado != "Aprobada") {
                                    OutlinedButton(onClick = { vm.aprobarSolicitud(item) }) {
                                        Text("Aprobar (PUT)")
                                    }
                                }
                                Button(
                                    onClick = { item.id?.let { vm.eliminarSolicitud(it) } },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                                ) {
                                    Text("Eliminar (DELETE)")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}