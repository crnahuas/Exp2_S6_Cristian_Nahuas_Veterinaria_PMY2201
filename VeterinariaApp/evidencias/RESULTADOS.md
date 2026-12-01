# Verificación de Clínica Veterinaria

Pruebas ejecutadas sobre la aplicación 1.1. La compilación `:app:assembleDebug`, las pruebas y Android Lint finalizaron correctamente. Los informes originales XML y de Lint se encuentran en `resultados/`.

## Entornos utilizados

| Emulador | Android | API | Resolución | Densidad | Tamaño lógico aproximado |
| --- | --- | ---: | --- | ---: | --- |
| Veterinaria Pixel 4 | 17 | 37 | 1080 × 2280 px | 440 dpi | 393 × 829 dp |
| Semana6 Compacto, perfil Pixel 2 | 15 | 35 | 1080 × 1920 px | 480 dpi | 360 × 640 dp |

Ambos se probaron en orientación vertical y horizontal mediante el flujo de rotación. La compatibilidad mínima configurada es API 21; esta verificación se realizó en los dos emuladores indicados, sin dispositivo físico.

## Resultados unitarios

| Módulo | Pruebas aprobadas | Fallos |
| --- | ---: | ---: |
| datos | 10 | 0 |
| utilidades | 6 | 0 |
| interfaz | 14 | 0 |

**30 pruebas unitarias aprobadas**, sin errores ni omisiones. Incluyen validación de campos, fechas existentes y años bisiestos, conversión UTC del calendario, duplicados, relaciones entre registros, importes con BigDecimal, carga inicial, operaciones repetidas, actualización del resumen y errores recuperables sin pérdida de datos.

Los errores de carga y actualización se prueban con una espera inyectable en el repositorio. Los reintentos se comprueban con la misma instancia y los mismos registros, sin depender de la red.

## Resultados en los emuladores

| Caso instrumentado | API 37 | API 35 |
| --- | --- | --- |
| Carga inicial y resumen vacío | Aprobado | Aprobado |
| Carga controlada: círculo y barra visibles hasta recibir datos y ocultos al terminar | Aprobado | Aprobado |
| Registro de dueños, mascotas y consultas; estados y rotación | Aprobado | Aprobado |
| Validación de dueños sin crear registros incompletos | Aprobado | Aprobado |
| Cancelación de consulta sin incrementar el resumen | Aprobado | Aprobado |
| Calendario: confirmar, cancelar y conservar selección al recrear | Aprobado | Aprobado |
| Errores de mascota y consulta junto a los campos; recreación | Aprobado | Aprobado |
| Menú superior: cinco destinos, cierre y selección repetida | Aprobado | Aprobado |
| Progreso del resumen: inicio, bloqueo del botón, fin y recreación | Aprobado | Aprobado |
| Transición: salida completa, entrada y bloqueo de otro toque | Aprobado | Aprobado |

**10 casos instrumentados por emulador: 20 ejecuciones aprobadas**, sin fallos ni omisiones.

Los nueve casos de `ClinicaFlujoTest` y el caso de `ProgresoCargaTest` se ejecutaron juntos en ambos emuladores. La prueba de carga controlada mantiene pendientes las respuestas del catálogo y del resumen mediante `CompletableDeferred`. Detiene el reloj de Compose y avanza a fotogramas intermedios para capturar el arco circular y el segmento lineal. Después libera cada respuesta y verifica que desaparece el indicador, se habilita el menú o el botón de actualización y se conservan los datos. No modifica el tiempo de carga de la aplicación.

Las pruebas de animación controlan el reloj de Compose para comprobar la pantalla saliente durante el desvanecimiento y la entrada posterior del destino. Verifican además que otro toque durante la salida no cambie el destino. Se capturan cuatro momentos de la transición. No se presenta una medición de FPS ni un resultado de rendimiento en dispositivos físicos.

## Evidencias visuales

Las carpetas `pixel4_api37/` y `compacto_api35/` contienen capturas obtenidas mediante `UiAutomation.takeScreenshot()` durante las pruebas.

| Archivo en cada carpeta | Qué permite comprobar |
| --- | --- |
| `s6_00_carga_controlada.png` | Indicador circular y mensaje mientras está pendiente la respuesta del repositorio. |
| `s6_00_inicio_tras_carga.png` | Inicio y menú disponibles después de completar la carga. |
| `s6_01_menu_principal.png` | Menú desplegable con íconos y acceso a las cinco secciones. |
| `s6_02_servicios.png` | Catálogo y precios de servicios. |
| `s6_03_progreso_resumen.png` | Estado de actualización del resumen durante el flujo real con registros. |
| `s6_03_progreso_resumen_controlado.png` | Segmento del indicador lineal visible con la respuesta del resumen pendiente. |
| `s6_04_resumen_controlado_completado.png` | Indicador retirado y botón habilitado al completar esa respuesta. |
| `s6_04_resumen_completado.png` | Resumen al terminar, con los registros conservados. |
| `s6_05_antes_fade.png` | Pantalla de origen visible antes del cambio. |
| `s6_06_fade_out.png` | Pantalla de origen durante su salida. |
| `s6_07_fade_in.png` | Pantalla de destino durante su entrada. |
| `s6_08_despues_fade.png` | Destino visible al completar la transición. |
| `09_antes_rotacion.png` y `10_despues_rotacion.png` | Resumen conservado antes y después de girar. |
| `12_validaciones_dueno.png` y `14_validaciones_consulta.png` | Mensajes debajo de los campos inválidos. |
| `13_selector_fecha.png` | Fecha seleccionada conservada al recrear la actividad. |

Las demás capturas muestran las fichas, el registro de consultas, los totales y la atención finalizada.

## Integración comprobada

`TransicionPantalla.kt` usa `AnimatedVisibility` con entrada de 220 ms y salida de 160 ms. La sustitución espera el final de la salida mediante el estado de la transición. No hay un temporizador que sustituya la pantalla antes de terminar. Las secciones conservan su desplazamiento y los formularios activos mantienen los datos al rotar.

`MenuPrincipal.kt` utiliza `DropdownMenu`, con íconos y texto para Inicio, Dueños, Mascotas, Servicios y Consultas. El menú se cierra al seleccionar o pulsar Atrás.

`ClinicaViewModel` expone el progreso mediante LiveData y ejecuta las cargas con corrutinas. El catálogo y el resumen se solicitan al módulo `datos`. La carga local se simula sin bloquear el hilo de interfaz. El resumen sigue visible durante su actualización y los reintentos conservan los registros.

Los avisos de confirmación incluyen **Cerrar**; las listas reservan espacio al final para desplazar sus acciones por encima del aviso. La acción de cierre utiliza el color inverso del tema para mantener el contraste. El flujo instrumentado inicia y finaliza una atención utilizando los botones visibles.

## Reproducir las comprobaciones

Desde la carpeta `VeterinariaApp`, con Java 17 o 21 y Android SDK 35:

```bash
./gradlew :app:assembleDebug :datos:test :utilidades:test :interfaz:testDebugUnitTest
./gradlew :app:lintDebug :interfaz:lintDebug
./gradlew :app:connectedDebugAndroidTest
```

El último comando requiere los emuladores iniciados o dispositivos conectados. En esta ejecución se utilizó además la propiedad opcional `-Pveterinaria.buildRoot=/Volumes/MacMini_M.2/DesarrolloAndroid/builds/VeterinariaSemana6` para guardar las salidas de compilación en el disco externo. No es necesaria para abrir ni compilar el ZIP en otro equipo.

Los resultados normales de Gradle quedan en `datos/build/reports/tests/test`, `utilidades/build/reports/tests/test`, `interfaz/build/reports/tests/testDebugUnitTest` y `app/build/reports/androidTests/connected/debug`. Las capturas quedan en el dispositivo, en `/sdcard/Download/VeterinariaSemana6`.

Android Lint terminó sin errores en ambos módulos Android. Los informes adjuntos detallan las advertencias sobre versiones disponibles de herramientas y dependencias y sobre la configuración existente de copias de seguridad de Android 12.
