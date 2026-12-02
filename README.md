# Sistema de Apartado de Laboratorios – Facultad de Ingeniería Tampico (UAT)

Prototipo en JavaFX con los datos guardados en Excel y en un archivo de notas. No hay perfiles ni inicio de sesión: la aplicación la usa directamente quien administra los laboratorios (secretaría o administración).
Todo lo que se agrega, edita o elimina (edificios, laboratorios, maestros, apartados, anotaciones) se guarda automáticamente en la carpeta `datos/` y se conserva al cerrar la aplicación. El proyecto trae la carpeta `datos/` ya creada y en blanco (sin edificios, laboratorios, maestros ni apartados); se captura todo desde la aplicación.

## Requisitos
- JDK 24 (es el que usa el proyecto en Eclipse: Project > Properties > Java Compiler). Si usas otro JDK 21 o superior, ajusta ahí el nivel de cumplimiento.
- No se necesitan librerías extra para Excel ni PDF (se generan con Java estándar).
- JavaFX SDK 21 (https://gluonhq.com/products/javafx/)

## Ejecutar en Eclipse
1. File > Import > Existing Projects into Workspace > selecciona la carpeta `ApartadosLabFIT`.
2. Agrega JavaFX a la ruta de módulos (Build Path > Libraries > Modulepath > Add External JARs: todos los `.jar` de `javafx-sdk-21/lib`).
3. Run Configurations > Arguments > VM arguments:
   `--module-path "RUTA/javafx-sdk-21/lib" --add-modules javafx.controls,javafx.fxml`
4. Ejecuta `application.Main`.

## Flujo
1. Al abrir se elige el edificio (Nave de Industrial, Nave de Civil o los que se agreguen con **Agregar edificio**).
2. Si maximizas la ventana, se mantiene maximizada al cambiar entre la selección de edificio y el menú principal.
3. Todas las vistas muestran los laboratorios y apartados del edificio elegido; se puede cambiar con la opción 9.

## Qué se puede hacer
- **Apartar laboratorio**: elegir docente, laboratorio, fecha, horario, materia, grupo y alumnos. El sistema rechaza fechas pasadas, horarios fuera de 07:00–21:00, más alumnos que la capacidad, laboratorios en mantenimiento, traslapes con otro apartado del laboratorio y docentes con otro apartado a la misma hora.
- **Apartados**: buscar (folio, laboratorio, materia, grupo, docente), filtrar por estado, cancelar, guardar una anotación y marcar «el maestro no llegó» (solo después de la hora de inicio). Un apartado cancelado o con «no llegó» libera el horario. Los confirmados cuyo horario ya terminó se muestran como «Realizado» (y ya no se pueden cancelar, solo marcar que el maestro no llegó).
- **Disponibilidad**: cuadrícula hora por hora del día elegido, calculada con los apartados reales y el mantenimiento. Al pasar el cursor sobre una celda ocupada se ve quién la apartó.
- **Laboratorios**: agregar, editar, eliminar (si no tiene apartados pendientes), poner en mantenimiento con motivo y fecha de reapertura, y guardar anotaciones. Si hay apartados confirmados dentro del mantenimiento se avisa y se cancelan. Al llegar la fecha de reapertura el laboratorio vuelve a quedar disponible solo.
- **Maestros**: agregar, editar y eliminar docentes (no se puede eliminar a uno con apartados confirmados pendientes). Un maestro es solo un dato para elegirlo al apartar, no un usuario del sistema.
- **Reportes**: apartados, horas, alumnos, inasistencias y cancelaciones por laboratorio en el periodo elegido, con gráfica, y exportación a Excel, PDF o `.txt`.
- **Edificios**: agregar, renombrar y eliminar desde la pantalla de selección (✎ y 🗑, o las teclas R y Supr con el edificio enfocado). Un edificio solo se elimina si sus laboratorios no tienen apartados confirmados pendientes; al eliminarlo se borran sus laboratorios y su historial. Al renombrarlo, las claves de sus laboratorios (por ejemplo NI-01) no cambian.

## Dónde se guardan los datos
La carpeta `datos/` se crea junto al proyecto (en Eclipse, dentro de `ApartadosLabFIT`). Para usar otra ruta agrega al VM arguments `-Dapartadoslab.datos="C:/ruta/datos"`.

| Archivo | Qué guarda |
|---------|------------|
| `ApartadosLabFIT.xlsx` | Datos estructurados, una hoja por tabla: `Edificios`, `Laboratorios`, `Maestros` y `Apartados`. Se puede abrir y editar en Excel con la aplicación cerrada; no cambies los nombres de las hojas ni de las columnas de la fila 1. |
| `notas.txt` | Datos libres: notas de cada laboratorio y anotación de cada apartado. Se edita con el Bloc de notas (cada bloque es `[LABORATORIO clave]` o `[APARTADO folio]` y cada nota una línea que empieza con `- `). |
| `*.bak` | Copia del archivo como estaba al abrir la aplicación (se renueva en cada sesión). |
| `*.danado-fecha` | Si un archivo no se puede leer, se aparta con este nombre y la aplicación arranca en blanco sin borrar nada. |

Si Excel o el Bloc de notas tienen abierto el archivo, Windows puede impedir que la aplicación guarde; se muestra un aviso y el guardado se reintenta con el siguiente cambio. Si un renglón editado a mano es inválido (clave repetida, edificio inexistente, fecha ilegible) se omite y se avisa al abrir.

## Exportar
En **Reportes**, el botón de exportar permite elegir Excel (`.xlsx`), PDF (`.pdf`) o texto (`.txt`).

## Preparado para SQL
- `Almacen` es la interfaz de almacenamiento (`cargar`, `guardar`, `apartarDatosDanados`). Hoy la implementa `AlmacenArchivos` (Excel + txt). `Catalogo` es el único que la usa.
- Para pasar a SQL: crea `AlmacenSql implements Almacen` (JDBC) y cámbiala en la línea `ALMACEN` de `Catalogo`. Los controladores no se tocan.
- `sql/esquema.sql` ya trae las tablas con las mismas columnas que las hojas de Excel (más `nota_laboratorio` y `anotacion_apartado` para lo que hoy está en `notas.txt`), con llaves primarias y foráneas. Los identificadores (prefijo, clave, id de maestro, folio) ya son estables y únicos.

## Estructura del código (`src/`)
| Paquete | Contenido |
|---------|-----------|
| `application` | `Main`: arranque y cambio de pantalla |
| `Vista` | Archivos FXML y `estilos.css` |
| `Vistacontrolador` | Controladores, modelo (`Edificio`, `Laboratorio`, `Maestro`, `Apartado`), `Catalogo` (datos y reglas), `Almacen`/`AlmacenArchivos` (guardado), `Xlsx`, `Pdf`, `Exportador` y `Util` |

Los controladores solo consultan a `Catalogo`.

## Navegación con teclado
| Tecla | Opción |
|-------|--------|
| 1 | Inicio |
| 2 | Apartar laboratorio |
| 3 | Apartados |
| 4 | Disponibilidad |
| 5 | Laboratorios |
| 6 | Maestros |
| 7 | Reportes |
| 8 | ¿Cómo funciona? |
| 9 | Cambiar de edificio |

↑ ↓ mueven el foco, → entra a la vista, Esc regresa al menú y Enter abre la opción enfocada.
En la pantalla de edificios, el número elige el edificio (con más de nueve se escriben los dos dígitos, por ejemplo 1 y 2 para el 12), ↑ ↓ y Enter también sirven, R renombra el enfocado, Supr lo elimina, A agrega uno nuevo y H abre la ayuda.
