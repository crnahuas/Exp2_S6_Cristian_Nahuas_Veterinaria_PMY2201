package cl.duoc.veterinaria.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import cl.duoc.veterinaria.utilidades.precio

@Composable
internal fun Servicios(estado: EstadoClinica, modifier: Modifier, agendar: () -> Unit) {
    LazyColumn(modifier.testTag("lista_servicios"), contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Titulo("Servicios", "Consulta el catálogo y los precios de atención.") }
        items(estado.catalogo, key = { it.id }) { servicio ->
            Tarjeta(Modifier.testTag("catalogo_${servicio.id}")) {
                Text(servicio.nombre, style = MaterialTheme.typography.titleLarge)
                Text(servicio.descripcion, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(precio(servicio.precio), style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary)
            }
        }
        item {
            Button(onClick = agendar, enabled = estado.mascotas.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().testTag("agendar_desde_servicios")) {
                Text("Agendar consulta")
            }
            if (estado.mascotas.isEmpty()) Text("Registra una mascota para seleccionar sus servicios al agendar.",
                style = MaterialTheme.typography.bodySmall)
        }
    }
}
