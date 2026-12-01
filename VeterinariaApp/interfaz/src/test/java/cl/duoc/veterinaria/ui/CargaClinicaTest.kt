package cl.duoc.veterinaria.ui

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import cl.duoc.veterinaria.datos.RepositorioClinica
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CargaClinicaTest {
    @get:Rule val tareas = InstantTaskExecutorRule()
    private val dispatcher = StandardTestDispatcher()
    @Before fun preparar() { Dispatchers.setMain(dispatcher) }
    @After fun terminar() { Dispatchers.resetMain() }
    private fun completar() { dispatcher.scheduler.advanceUntilIdle() }
    private fun estado(vm: ClinicaViewModel) = requireNotNull(vm.estado.value)

    @Test fun progresoInicialTerminaSoloCuandoLleganLosServicios() {
        val vm = ClinicaViewModel()
        assertTrue(estado(vm).cargando)
        assertEquals("Cargando servicios veterinarios…", estado(vm).mensajeProgreso)
        dispatcher.scheduler.advanceTimeBy(1_199)
        assertTrue(estado(vm).cargando)
        completar()
        assertFalse(estado(vm).cargando)
        assertNull(estado(vm).mensajeProgreso)
        assertEquals(3, estado(vm).catalogo.size)
    }

    @Test fun cargarDosVecesNoDuplicaLaOperacionEnCurso() {
        var cargas = 0
        val vm = ClinicaViewModel(RepositorioClinica { cargas++; delay(1_200) })
        vm.cargar()
        vm.cargar()
        completar()
        assertEquals(1, cargas)
        assertFalse(estado(vm).cargando)
    }

    @Test fun falloDeCargaOcultaElProgresoYPermiteReintentar() {
        var falla = true
        val vm = ClinicaViewModel(RepositorioClinica {
            delay(100)
            if (falla) throw IllegalStateException("Fallo de prueba")
        })
        completar()
        assertFalse(estado(vm).cargando)
        assertTrue(estado(vm).errorCarga)
        assertNull(estado(vm).mensajeProgreso)
        falla = false
        vm.cargar()
        assertTrue(estado(vm).cargando)
        completar()
        assertFalse(estado(vm).errorCarga)
        assertEquals(3, estado(vm).catalogo.size)
    }

    @Test fun actualizarMantieneLosRegistrosDuranteElProgreso() {
        val vm = ClinicaViewModel()
        completar()
        vm.registrarCliente("Ana", "+56912345678", "ana@ejemplo.cl")
        val anterior = estado(vm).resumen
        vm.actualizarResumen()
        assertTrue(estado(vm).actualizando)
        assertEquals("Generando resumen de la clínica…", estado(vm).mensajeProgreso)
        assertEquals(anterior, estado(vm).resumen)
        assertEquals(1, estado(vm).clientes.size)
        completar()
        assertFalse(estado(vm).actualizando)
        assertNull(estado(vm).mensajeProgreso)
        assertEquals(anterior, estado(vm).resumen)
    }

    @Test fun actualizarRepetidamenteIniciaUnaSolaOperacion() {
        var llamadas = 0
        val vm = ClinicaViewModel(RepositorioClinica { llamadas++; delay(100) })
        completar()
        vm.actualizarResumen()
        vm.actualizarResumen()
        vm.actualizarResumen()
        completar()
        assertEquals(2, llamadas) // Una carga del catálogo y una actualización.
        assertFalse(estado(vm).actualizando)
    }

    @Test fun falloAlActualizarConservaDatosYOcultaProgreso() {
        var falla = false
        val vm = ClinicaViewModel(RepositorioClinica {
            delay(100)
            if (falla) throw IllegalStateException("Fallo de prueba")
        })
        completar()
        vm.registrarCliente("Ana", "+56912345678", "ana@ejemplo.cl")
        falla = true
        vm.actualizarResumen()
        completar()
        assertFalse(estado(vm).actualizando)
        assertNull(estado(vm).mensajeProgreso)
        assertEquals(1, estado(vm).resumen.totalClientes)
        assertEquals("Ana", estado(vm).clientes.single().nombre)
        assertNotNull(estado(vm).error)
        falla = false
        vm.actualizarResumen()
        completar()
        assertNull(estado(vm).error)
        assertEquals(1, estado(vm).resumen.totalClientes)
    }

    @Test fun actualizarDuranteElInicioNoIniciaOtraCarga() {
        var llamadas = 0
        val vm = ClinicaViewModel(RepositorioClinica { llamadas++; delay(100) })
        vm.actualizarResumen()
        completar()
        assertEquals(1, llamadas)
        assertFalse(estado(vm).actualizando)
    }
}
