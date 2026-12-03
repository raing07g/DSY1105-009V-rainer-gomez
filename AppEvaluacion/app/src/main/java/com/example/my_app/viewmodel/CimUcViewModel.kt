package com.example.my_app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.my_app.network.SolicitudDto
import kotlinx.coroutines.launch

class CimUcViewModel(
    private val repository: SolicitudesRepository = SolicitudesRepository()
) : ViewModel() {

    var solicitudes by mutableStateOf<List<SolicitudDto>>(emptyList())
        private set

    var valorUF by mutableStateOf("Cargando UF...")
        private set

    var mensajeEstado by mutableStateOf<String?>(null)
        private set

    init {
        cargarDatosIniciales()
    }

    fun cargarDatosIniciales() {
        viewModelScope.launch {
            try {
                solicitudes = repository.listarSolicitudes()
            } catch (e: Exception) {
                mensajeEstado = "Sin conexión al microservicio: ${e.localizedMessage}"
            }

            try {
                val uf = repository.obtenerValorUF()
                valorUF = "$$uf CLP"
            } catch (e: Exception) {
                valorUF = "No disponible"
            }
        }
    }

    fun validarFormulario(nombre: String, correo: String, proyecto: String): String? {
        if (nombre.isBlank()) return "El nombre es obligatorio"
        if (correo.isBlank() || !correo.contains("@")) return "Ingresa un correo válido"
        if (proyecto.isBlank()) return "Selecciona o escribe un proyecto"
        return null
    }

    fun crearSolicitud(nombre: String, correo: String, proyecto: String, onSuccess: () -> Unit = {}) {
        val error = validarFormulario(nombre, correo, proyecto)
        if (error != null) {
            mensajeEstado = error
            return
        }

        viewModelScope.launch {
            try {
                repository.enviarSolicitud(
                    SolicitudDto(
                        nombreSolicitante = nombre.trim(),
                        correo = correo.trim(),
                        proyectoInteres = proyecto.trim()
                    )
                )
                solicitudes = repository.listarSolicitudes()
                mensajeEstado = "Solicitud registrada en servidor"
                onSuccess()
            } catch (e: Exception) {
                mensajeEstado = "Error al guardar: ${e.localizedMessage}"
            }
        }
    }

    fun aprobarSolicitud(solicitud: SolicitudDto) {
        viewModelScope.launch {
            try {
                repository.aprobarSolicitud(solicitud)
                solicitudes = repository.listarSolicitudes()
                mensajeEstado = "Solicitud aprobada (PUT)"
            } catch (e: Exception) {
                mensajeEstado = "Error al actualizar: ${e.localizedMessage}"
            }
        }
    }

    fun eliminarSolicitud(id: Long) {
        viewModelScope.launch {
            try {
                if (repository.borrarSolicitud(id)) {
                    solicitudes = repository.listarSolicitudes()
                    mensajeEstado = "Solicitud eliminada (DELETE)"
                }
            } catch (e: Exception) {
                mensajeEstado = "Error al eliminar: ${e.localizedMessage}"
            }
        }
    }
}