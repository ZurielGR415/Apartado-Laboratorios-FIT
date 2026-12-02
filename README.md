# Sistema de Apartado de Laboratorios – Facultad de Ingeniería Tampico (UAT)

Aplicación de escritorio en JavaFX con persistencia en Microsoft Access (`ApartadosLabFIT.accdb`) mediante UCanAccess. No requiere inicio de sesión: está pensada para el personal que administra los laboratorios.

## Requisitos
- JDK 21 o superior (configurado con JDK 24 en Eclipse).
- JavaFX SDK (agregado como User Library `JavaFX` en Eclipse).
- Dependencias incluidas en `lib/`: UCanAccess (`ucanaccess-5.0.1.jar`, `jackcess-3.0.1.jar`, `hsqldb-2.5.0.jar`, `commons-lang3-3.8.1.jar`, `commons-logging-1.2.jar`, `slf4j-api-2.0.6.jar`) y OpenPDF (`openpdf-2.0.3.jar`, en Modulepath).

## Ejecutar en Eclipse
1. `File > Import > Existing Projects into Workspace` y selecciona la carpeta `ApartadosLabFIT`.
2. Asegúrate de tener configurada la User Library `JavaFX` con los `.jar` de `javafx-sdk/lib`.
3. En `Run Configurations > Arguments > VM arguments`:
   `--module-path "RUTA/javafx-sdk/lib" --add-modules javafx.controls,javafx.fxml`
   *(Opcional)* Para indicar otra ruta del archivo `.accdb`, agrega `-Dapartadoslab.bd="C:/ruta/ApartadosLabFIT.accdb"`.
4. Ejecuta `application.Main`.

## Base de datos
La aplicación busca automáticamente `ApartadosLabFIT.accdb` en el directorio de trabajo o en los directorios padre de `bin/`, y mantiene una conexión compartida durante la sesión (se cierra al salir).

Tablas principales (ver `sql/esquema.sql`):
- `Edificios` (`Prefijo`, `Nombre`)
- `Laboratorios` (`Clave`, `PrefijoEdificio`, `Nombre`, `Planta`, `Capacidad`, `Equipos`, `Responsable`, `Software`, `Caracteristicas`, `Estado`, `Motivo`, `Reapertura`)
- `Maestros` (`Id`, `Nombre`, `Correo`, `Departamento`)
- `Apartados` (`Folio`, `ClaveLab`, `IdMaestro`, `NombreMaestro`, `NombreLab`, `Fecha`, `HoraInicio`, `HoraFin`, `Materia`, `Grupo`, `Alumnos`, `Estado`, `Motivo`, `Anotacion`)
- `NotasLaboratorio` (`ClaveLab`, `Texto`)

## Funcionalidades
- **Selección de edificios**: al abrir se elige el edificio a administrar; se pueden agregar (`A`), renombrar (`R`) o eliminar (`Supr`) si ninguno de sus laboratorios tiene apartados confirmados pendientes.
- **Apartar laboratorio**: valida fechas pasadas, mantenimiento según fecha de reapertura, horario (07:00–21:00), capacidad y traslapes por laboratorio o docente.
- **Apartados**: búsqueda, filtro por estado, cancelación, anotaciones y marcado de «El maestro no llegó» (después de la hora de inicio). Los apartados confirmados cuyo horario ya terminó pasan automáticamente a «Realizado».
- **Disponibilidad**: cuadrícula por hora del día seleccionado considerando apartados activos y mantenimiento vigente en esa fecha.
- **Laboratorios**: alta, edición, eliminación (si no tiene apartados confirmados pendientes), mantenimiento con cancelación transaccional de apartados afectados y notas.
- **Maestros**: alta, edición (actualizando su nombre en apartados) y eliminación (si no tiene apartados confirmados pendientes).
- **Reportes**: vista semanal (semana actual, semana anterior o rango personalizado), resumen por laboratorio con gráfica y exportación a **PDF de registros semanales** (OpenPDF) o `.txt`.

## Estructura del código (`src/`)
| Paquete | Contenido |
|---------|-----------|
| `application` | `Main` (punto de entrada único) y `CIndicadores` (carga de datos y navegación de escenas) |
| `application.controller` | `CPrincipal` (controladores de módulos) y `CVista` (shell principal) |
| `application.modelo` | `Edificio`, `Laboratorio`, `Maestro`, `Apartado`, `ConexionBD`, `Conexion_Access`, `BaseDatos` |
| `application.Librerias` | `ListCrud`, `Util` |
| `application.vista` | Archivos `.fxml` y `estilos.css` |

## Navegación con teclado
- `1`–`8`: abre cada módulo del menú lateral; `9`: cambiar de edificio.
- `↑` `↓`: mover foco; `→`: entrar a la vista; `Esc`: volver al menú; `Enter`: abrir opción enfocada.
