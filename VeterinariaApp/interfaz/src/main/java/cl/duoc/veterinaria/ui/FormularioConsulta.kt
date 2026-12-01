package cl.duoc.veterinaria.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import cl.duoc.veterinaria.utilidades.fechaActual
import cl.duoc.veterinaria.utilidades.formatearFecha
import cl.duoc.veterinaria.utilidades.precio

@Composable internal fun FormularioConsulta(estado: EstadoClinica, modifier: Modifier, preseleccion: Int, vm: ClinicaViewModel,
    limpiarError: (String) -> Unit,
    guardar: (Int, String, String, List<Int>) -> Unit) {
    var mascota by rememberSaveable { mutableIntStateOf(preseleccion.takeIf { id -> estado.mascotas.any { it.id == id } } ?: estado.mascotas.firstOrNull()?.id ?: 0) }
    var fecha by rememberSaveable { mutableStateOf(formatearFecha(fechaActual())) }
    var motivo by rememberSaveable { mutableStateOf("") }
    var servicios by rememberSaveable { mutableStateOf(listOf(1)) }
    val total = vm.cotizar(servicios)
    Formulario(modifier) {
        Titulo("Nueva consulta", "Elige una mascota, la fecha y los servicios de su atención.")
        Selector("Mascota y dueño", "mascota_selector", estado.mascotas.map { it.id to "${it.nombre} · ${it.dueno}" }, mascota, error = estado.erroresCampos["mascota_selector"]) { mascota = it; limpiarError("mascota_selector") }
        CampoFecha(fecha, estado.erroresCampos["fecha"]) { fecha = it; limpiarError("fecha") }
        Campo("Motivo de la consulta", "motivo", motivo, { motivo = it; limpiarError("motivo") }, error = estado.erroresCampos["motivo"])
        Text("Servicios", style = MaterialTheme.typography.titleMedium)
        estado.catalogo.forEach { servicio ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Checkbox(checked = servicio.id in servicios, onCheckedChange = { marcado ->
                        servicios = if (marcado) servicios + servicio.id else servicios - servicio.id
                        limpiarError("servicios")
                    }, modifier = Modifier.testTag("servicio_${servicio.id}"))
                    Column(Modifier.weight(1f)) {
                        Text(servicio.nombre, style = MaterialTheme.typography.bodyLarge)
                        Text(precio(servicio.precio), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        ErrorCampoTexto("servicios", estado.erroresCampos["servicios"])
        Text("Total: ${precio(total)}", Modifier.testTag("total_consulta"), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        Text("Valores finales en pesos chilenos.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        ErrorFormulario(estado.error)
        Button(onClick = { guardar(mascota, fecha, motivo, servicios) }, modifier = Modifier.fillMaxWidth().testTag("guardar_consulta")) { Text("Registrar consulta") }
    }
}
