package cl.duoc.veterinaria.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType

@Composable internal fun FormularioDueno(estado: EstadoClinica, modifier: Modifier, limpiarError: (String) -> Unit, guardar: (String, String, String) -> Unit) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    Formulario(modifier) {
        Titulo("Nuevo dueño", "Estos datos permiten identificar al responsable de la mascota.")
        Campo("Nombre del dueño", "nombre_dueno", nombre, { nombre = it; limpiarError("nombre_dueno") }, error = estado.erroresCampos["nombre_dueno"])
        Campo("Teléfono", "telefono", telefono, { telefono = it; limpiarError("telefono") }, KeyboardType.Phone, "+56 9 1234 5678", error = estado.erroresCampos["telefono"])
        Campo("Correo electrónico", "correo", correo, { correo = it; limpiarError("correo") }, KeyboardType.Email, error = estado.erroresCampos["correo"])
        ErrorFormulario(estado.error)
        Button(onClick = { guardar(nombre, telefono, correo) }, modifier = Modifier.fillMaxWidth().testTag("guardar_dueno")) { Text("Guardar dueño") }
    }
}
