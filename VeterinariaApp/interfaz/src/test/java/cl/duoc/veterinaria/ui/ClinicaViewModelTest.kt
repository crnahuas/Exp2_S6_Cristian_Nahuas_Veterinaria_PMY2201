package cl.duoc.veterinaria.ui

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import cl.duoc.veterinaria.modelo.Especie
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ClinicaViewModelTest {
    @get:Rule val tareas = InstantTaskExecutorRule()
    private val dispatcher = StandardTestDispatcher()
    private lateinit var vm: ClinicaViewModel
    private val estado get() = requireNotNull(vm.estado.value)

    @Before fun preparar() {
        Dispatchers.setMain(dispatcher)
        vm = ClinicaViewModel()
        dispatcher.scheduler.advanceUntilIdle()
    }

    @After fun terminar() { Dispatchers.resetMain() }

    @Test fun duenoInvalidoMuestraTodosLosCamposSinGuardar() {
        assertFalse(vm.registrarCliente("", "123", "ana@"))
        assertEquals(setOf("nombre_dueno", "telefono", "correo"), estado.erroresCampos.keys)
        assertEquals(0, estado.resumen.totalClientes)
        vm.limpiarErrorCampo("telefono")
        assertEquals(setOf("nombre_dueno", "correo"), estado.erroresCampos.keys)
        assertTrue(vm.registrarCliente("Ana", "+56 9 1234 5678", "ana@ejemplo.cl"))
        assertTrue(estado.erroresCampos.isEmpty())
        assertEquals(1, estado.resumen.totalClientes)
    }

    @Test fun correoDuplicadoSeAsociaAlCampoYNoCambiaResumen() {
        dueno()
        assertFalse(vm.registrarCliente("Otra persona", "+56912345678", "ANA@ejemplo.cl"))
        assertEquals(setOf("correo"), estado.erroresCampos.keys)
        assertNull(estado.error)
        assertEquals(1, estado.resumen.totalClientes)
        assertEquals("Ana", estado.resumen.ultimoCliente)
    }

    @Test fun mascotaInvalidaIdentificaNombreRazaYEdad() {
        dueno()
        assertFalse(vm.registrarMascota(1, "", Especie.GATO, "a".repeat(81), "41"))
        assertEquals(setOf("nombre_mascota", "raza", "edad"), estado.erroresCampos.keys)
        assertEquals(0, estado.resumen.totalMascotas)
    }

    @Test fun mascotaDuplicadaIdentificaElNombreSinCrearOtraFicha() {
        dueno()
        mascota()
        assertFalse(vm.registrarMascota(1, " luna ", Especie.GATO, "", "3"))
        assertEquals(setOf("nombre_mascota"), estado.erroresCampos.keys)
        assertEquals(1, estado.resumen.totalMascotas)
    }

    @Test fun consultaInvalidaIdentificaFechaMotivoYServicios() {
        dueno()
        mascota()
        assertFalse(vm.registrarConsulta(1, "29/02/2026", "", emptyList()))
        assertEquals(setOf("fecha", "motivo", "servicios"), estado.erroresCampos.keys)
        assertEquals(0, estado.resumen.totalPedidos)
        assertTrue(vm.registrarConsulta(1, "29/02/2028", "Control", listOf(1, 2)))
        assertTrue(estado.erroresCampos.isEmpty())
        assertEquals(1, estado.resumen.totalPedidos)
        assertEquals("40000.00", estado.consultas.single().total.toPlainString())
        assertEquals("29/02/2028", estado.consultas.single().fecha)
    }

    @Test fun referenciasInexistentesSeIndicanEnLosSelectores() {
        assertFalse(vm.registrarMascota(99, "Luna", Especie.GATO, "", "3"))
        assertEquals(setOf("dueno_selector"), estado.erroresCampos.keys)
        assertFalse(vm.registrarConsulta(99, "30/11/2026", "Control", listOf(1)))
        assertEquals(setOf("mascota_selector"), estado.erroresCampos.keys)
    }

    private fun dueno() { assertTrue(vm.registrarCliente("Ana", "+56912345678", "ana@ejemplo.cl")) }
    private fun mascota() { assertTrue(vm.registrarMascota(1, "Luna", Especie.GATO, "", "3")) }
}
