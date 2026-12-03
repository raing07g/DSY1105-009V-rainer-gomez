package com.example.my_app

import com.example.my_app.network.ExternaApiService
import com.example.my_app.network.IndicadorDetalle
import com.example.my_app.network.MindicadorResponse
import com.example.my_app.network.SolicitudDto
import com.example.my_app.network.SolicitudesApiService
import com.example.my_app.viewmodel.CimUcViewModel
import com.example.my_app.viewmodel.SolicitudesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class CimUcViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private var simularError = false

    private val fakeSolicitudesApi = object : SolicitudesApiService {
        private val lista = mutableListOf(
            SolicitudDto(1L, "Constructora Arauco", "innovacion@arauco.cl", "Torre Peñuelas I+D", "Aprobada")
        )

        override suspend fun obtenerSolicitudes(): List<SolicitudDto> {
            if (simularError) throw RuntimeException("Error de red simulado")
            return lista.toList()
        }

        override suspend fun crearSolicitud(solicitud: SolicitudDto): SolicitudDto {
            val nueva = solicitud.copy(id = (lista.size + 1).toLong())
            lista.add(nueva)
            return nueva
        }

        override suspend fun actualizarSolicitud(id: Long, solicitud: SolicitudDto): SolicitudDto {
            val idx = lista.indexOfFirst { it.id == id }
            if (idx >= 0) lista[idx] = solicitud
            return solicitud
        }

        override suspend fun eliminarSolicitud(id: Long): Response<Unit> {
            lista.removeAll { it.id == id }
            return Response.success(Unit)
        }
    }

    private val fakeExternaApi = object : ExternaApiService {
        override suspend fun obtenerIndicadores(): MindicadorResponse {
            if (simularError) throw RuntimeException("Error API externa simulado")
            return MindicadorResponse(uf = IndicadorDetalle(valor = 41460.56, fecha = "2026-12-03"))
        }
    }

    private lateinit var viewModel: CimUcViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        simularError = false
        val repository = SolicitudesRepository(fakeSolicitudesApi, fakeExternaApi)
        viewModel = CimUcViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun cargaInicialObtieneSolicitudesYValorUF() = runTest {
        assertEquals(1, viewModel.solicitudes.size)
        assertEquals("Constructora Arauco", viewModel.solicitudes[0].nombreSolicitante)
        assertEquals("$41460.56 CLP", viewModel.valorUF)
    }

    @Test
    fun validarFormularioDetectaCamposInvalidos() {
        assertEquals("El nombre es obligatorio", viewModel.validarFormulario("", "a@b.cl", "Torre"))
        assertEquals("Ingresa un correo válido", viewModel.validarFormulario("Juan", "correo_sin_arroba", "Torre"))
        assertEquals("Selecciona o escribe un proyecto", viewModel.validarFormulario("Juan", "a@b.cl", ""))
        assertNull(viewModel.validarFormulario("Juan", "a@b.cl", "Torre Peñuelas"))
    }

    @Test
    fun crearSolicitudLlamaRepositoryYActualizaLista() = runTest {
        var callbackEjecutado = false

        viewModel.crearSolicitud("Empresa Test", "test@duoc.cl", "Ensayos") {
            callbackEjecutado = true
        }

        assertEquals(2, viewModel.solicitudes.size)
        assertEquals(true, callbackEjecutado)
        assertEquals("Solicitud registrada en servidor", viewModel.mensajeEstado)
    }

    @Test
    fun aprobarSolicitudLlamaPutYActualizaMensaje() = runTest {
        val item = viewModel.solicitudes[0]

        viewModel.aprobarSolicitud(item)

        assertEquals("Solicitud aprobada (PUT)", viewModel.mensajeEstado)
    }

    @Test
    fun eliminarSolicitudLlamaDeleteYActualizaMensaje() = runTest {
        viewModel.eliminarSolicitud(1L)

        assertEquals(0, viewModel.solicitudes.size)
        assertEquals("Solicitud eliminada (DELETE)", viewModel.mensajeEstado)
    }

    @Test
    fun manejoDeErroresDeRedActualizaMensajeEstado() = runTest {
        simularError = true

        viewModel.cargarDatosIniciales()

        assertNotNull(viewModel.mensajeEstado)
        assertEquals("No disponible", viewModel.valorUF)
    }
}