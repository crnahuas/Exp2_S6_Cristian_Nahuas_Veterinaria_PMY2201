# Clínica Veterinaria

Aplicación Android para registrar dueños y mascotas, consultar servicios veterinarios y agendar atenciones. El resumen muestra los registros de la sesión y se actualiza al guardar.

## Ejecutar

En Android Studio, abre esta carpeta, selecciona Java 17 o 21 como **Gradle JDK** y espera la sincronización. Instala Android SDK Platform 35 y Build Tools 35.0.0 si el IDE los solicita. Inicia un emulador desde **Tools > Device Manager**, o conecta un teléfono con depuración USB, y ejecuta la configuración **app**.

La aplicación admite Android 5.0 (API 21) o superior. La primera compilación necesita Internet para descargar dependencias; la aplicación funciona sin conexión.

Desde la terminal, dentro de esta carpeta, también puedes generar el APK:

```bash
./gradlew :app:assembleDebug
```

En Windows utiliza `gradlew.bat :app:assembleDebug`. El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

## Navegar por la clínica

El botón de menú de la barra superior abre **Inicio**, **Dueños**, **Mascotas**, **Servicios** y **Consultas**. Seleccionar una opción cierra el menú y abre esa sección. También puedes usar la barra inferior. Tocar fuera del menú o pulsar Atrás lo cierra.

Los cambios de pantalla tienen un desvanecimiento breve. Durante la transición se bloquean los toques para evitar acciones repetidas. Cada sección conserva su posición de desplazamiento al volver a ella.

En los formularios, **Volver** y el botón Atrás del dispositivo descartan los datos que aún no has guardado. Desde una sección principal, Atrás vuelve a Inicio.

## Inicio y resumen

Al abrir la app aparece **Cargando servicios veterinarios…** junto a un indicador circular. El catálogo es local y su carga se simula sin bloquear la interfaz. El indicador desaparece al terminar y se muestra Inicio.

El resumen presenta los dueños registrados, las consultas, el nombre del último dueño y el número de mascotas. Los valores cambian automáticamente al guardar. Cambiar el estado de una consulta mantiene el mismo número de atenciones.

**Actualizar resumen** vuelve a consultar los registros de la sesión. Durante la operación aparece una barra de progreso con **Generando resumen de la clínica…** y el botón queda temporalmente deshabilitado. Los datos siguen visibles. Si la operación falla, puedes volver a intentarlo; los registros existentes se conservan.

## Registrar dueños

Abre **Dueños**, pulsa **Registrar dueño** y completa nombre, teléfono y correo electrónico. Los tres campos son obligatorios.

El teléfono admite de 7 a 15 dígitos y un `+` opcional. Puedes usar separadores: `+56 9 1234 5678` se guarda como `+56912345678`. El correo debe ser válido, por ejemplo `ana@ejemplo.cl`.

El correo identifica al dueño sin distinguir mayúsculas. Repetir exactamente sus datos no crea otro registro. Si el correo ya pertenece a un dueño con otro nombre o teléfono, el campo muestra el conflicto.

## Registrar mascotas

Primero registra al dueño. En **Mascotas**, pulsa **Registrar mascota** y selecciona al responsable. Completa el nombre, la especie y la edad en años, entre 0 y 40. Usa 0 si aún no cumple un año. La raza es opcional.

Cada mascota queda asociada a su dueño. No se permite repetir una ficha con el mismo responsable, nombre y especie.

## Consultar servicios

**Servicios** presenta el catálogo disponible:

| Servicio | Precio final |
| --- | ---: |
| Consulta general | $18.000 |
| Vacunación | $22.000 |
| Control preventivo | $15.000 |

Los precios están expresados en pesos chilenos. Para contratar uno o varios servicios, registra una mascota y pulsa **Agendar consulta**. El catálogo tiene precios predefinidos.

## Agendar consultas

Abre **Consultas** y pulsa **Agendar consulta**, o utiliza el botón de la ficha de una mascota. Elige la mascota y completa la fecha, el motivo y al menos un servicio.

Junto a la fecha, **Elegir** abre el calendario. Selecciona un día y pulsa **Confirmar**. **Cancelar** conserva la fecha anterior. También puedes escribir una fecha existente en formato `DD/MM/AAAA`.

El total se actualiza al marcar los servicios. Consulta general y Vacunación, por ejemplo, suman **$40.000**. **Registrar consulta** guarda la atención con su mascota, dueño, fecha, motivo y total.

Al guardar, los mensajes de validación aparecen debajo de cada campo que debes corregir. Los campos de texto se resaltan en rojo y el mensaje se limpia al editarlos. Los datos incompletos no se registran.

## Seguir las atenciones

**Consultas** muestra primero las atenciones registradas más recientemente.

| Estado | Acción disponible | Resultado |
| --- | --- | --- |
| Programada | Iniciar atención | Cambia a En atención. |
| En atención | Finalizar consulta | Cambia a Finalizada. |
| Finalizada | Sin acciones | La atención está completada. |

Después de registrar datos o actualizar el estado de una atención, un aviso confirma el resultado. Puedes descartarlo con **Cerrar**.

## Datos de la sesión

Los registros se mantienen en memoria mientras vive el proceso de la app. Al rotar el dispositivo se conservan los datos, el resumen y el formulario activo, incluida la selección del calendario. Las operaciones en curso continúan sin iniciarse nuevamente por la rotación.

Si Android finaliza el proceso o fuerzas el cierre, los registros se reinician. La app no utiliza un servidor ni una base de datos persistente.
