package cl.duoc.veterinaria.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ClinicaApp(vm: ClinicaViewModel = viewModel()) {
    val estado by vm.estado.observeAsState(EstadoClinica())
    var ruta by rememberSaveable { mutableStateOf("Inicio") }
    var mascotaElegida by rememberSaveable { mutableIntStateOf(0) }
    val avisos = remember { SnackbarHostState() }
    val etiquetaNavegacion = if (LocalConfiguration.current.screenWidthDp < 380)
        MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium
    fun navegar(destino: String) {
        avisos.currentSnackbarData?.dismiss()
        vm.limpiarError()
        ruta = destino
    }
    fun agendar(id: Int = 0) { mascotaElegida = id; navegar("Nueva consulta") }
    LaunchedEffect(vm) { vm.avisos.collectLatest { avisos.showSnackbar(it) } }
    val destino = when {
        estado.cargando -> "Carga"
        estado.errorCarga -> "Error"
        else -> ruta
    }
    TransicionPantalla(destino) { mostrada ->
        val formulario = esFormulario(mostrada)
        val disponible = mostrada != "Carga" && mostrada != "Error"
        fun volver() {
            navegar(when (mostrada) {
                "Nuevo dueño" -> "Dueños"
                "Nueva mascota" -> "Mascotas"
                "Nueva consulta" -> "Consultas"
                else -> "Inicio"
            })
        }
        BackHandler(enabled = disponible && mostrada != "Inicio") { volver() }
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = { Cabecera(formulario, ::volver, if (disponible) ::navegar else null) },
            snackbarHost = {
                SnackbarHost(avisos) { aviso ->
                    Snackbar(action = {
                        TextButton(onClick = { aviso.dismiss() }, modifier = Modifier.testTag("cerrar_aviso"),
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.inversePrimary)) {
                            Text("Cerrar")
                        }
                    }) { Text(aviso.visuals.message) }
                }
            },
            bottomBar = {
                if (!formulario && disponible) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                        destinosPrincipales.forEach { (nombre, icono) ->
                            NavigationBarItem(
                                modifier = Modifier.testTag("nav_$nombre"), selected = mostrada == nombre,
                                onClick = { navegar(nombre) },
                                icon = { Icon(painterResource(icono), null, Modifier.size(24.dp)) },
                                label = { Text(nombre, style = etiquetaNavegacion, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                        }
                    }
                }
            }
        ) { padding ->
            val contenido = Modifier.fillMaxSize().padding(padding)
            when (mostrada) {
                "Carga" -> PantallaCarga(estado.mensajeProgreso ?: "Cargando servicios veterinarios…", contenido)
                "Error" -> Column(contenido.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(estado.error.orEmpty(), Modifier.testTag("error_carga"))
                    Button(onClick = vm::cargar) { Text("Reintentar") }
                }
                "Inicio" -> Inicio(estado, contenido, { navegar("Nuevo dueño") }, { agendar() }, vm::actualizarResumen)
                "Dueños" -> Duenos(estado, contenido) { navegar("Nuevo dueño") }
                "Mascotas" -> Mascotas(estado, contenido, { navegar("Nueva mascota") }, ::agendar)
                "Servicios" -> Servicios(estado, contenido) { agendar() }
                "Consultas" -> Consultas(estado, contenido, { agendar() }, vm::avanzarConsulta)
                "Nuevo dueño" -> FormularioDueno(estado, contenido.imePadding(), vm::limpiarErrorCampo) { nombre, telefono, correo ->
                    if (vm.registrarCliente(nombre, telefono, correo)) navegar("Dueños")
                }
                "Nueva mascota" -> FormularioMascota(estado, contenido.imePadding(), vm::limpiarErrorCampo) { dueno, nombre, especie, raza, edad ->
                    if (vm.registrarMascota(dueno, nombre, especie, raza, edad)) navegar("Mascotas")
                }
                "Nueva consulta" -> FormularioConsulta(estado, contenido.imePadding(), mascotaElegida, vm, vm::limpiarErrorCampo) { mascota, fecha, motivo, servicios ->
                    if (vm.registrarConsulta(mascota, fecha, motivo, servicios)) navegar("Consultas")
                }
            }
        }
    }
}
