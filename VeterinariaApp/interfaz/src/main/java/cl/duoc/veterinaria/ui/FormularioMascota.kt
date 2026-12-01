package cl.duoc.veterinaria.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.duoc.veterinaria.modelo.Especie

@Composable internal fun FormularioMascota(estado: EstadoClinica, modifier: Modifier, limpiarError: (String) -> Unit, guardar: (Int, String, Especie, String, String) -> Unit) {
    var dueno by rememberSaveable { mutableIntStateOf(estado.clientes.firstOrNull()?.id ?: 0) }
    var nombre by rememberSaveable { mutableStateOf("") }
    var especie by rememberSaveable { mutableStateOf(Especie.PERRO.name) }
    var raza by rememberSaveable { mutableStateOf("") }
    var edad by rememberSaveable { mutableStateOf("") }
    Formulario(modifier) {
        Titulo("Nueva mascota", "Asocia la ficha al dueño responsable de su atención.")
        Selector("Dueño", "dueno_selector", estado.clientes.map { it.id to it.nombre }, dueno, error = estado.erroresCampos["dueno_selector"]) { dueno = it; limpiarError("dueno_selector"); limpiarError("nombre_mascota") }
        Campo("Nombre de la mascota", "nombre_mascota", nombre, { nombre = it; limpiarError("nombre_mascota") }, error = estado.erroresCampos["nombre_mascota"])
        Text("Especie", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Especie.entries.forEach { opcion ->
                FilterChip(selected = especie == opcion.name, onClick = { especie = opcion.name; limpiarError("nombre_mascota") }, label = { Text(opcion.descripcion) })
            }
        }
        Campo("Raza (opcional)", "raza", raza, { raza = it; limpiarError("raza") }, error = estado.erroresCampos["raza"])
        Campo("Edad en años", "edad", edad, { edad = it; limpiarError("edad") }, KeyboardType.Number, "Usa 0 si aún no cumple un año.", error = estado.erroresCampos["edad"])
        ErrorFormulario(estado.error)
        Button(onClick = { guardar(dueno, nombre, Especie.valueOf(especie), raza, edad) }, modifier = Modifier.fillMaxWidth().testTag("guardar_mascota")) { Text("Guardar mascota") }
    }
}
