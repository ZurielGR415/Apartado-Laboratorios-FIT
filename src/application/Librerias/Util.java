package application.Librerias;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.StringConverter;

public final class Util {

    private static final String TUTORIAL =
            "1. Elige el edificio que vas a administrar, o agrega uno nuevo. Cada edificio se puede renombrar (R) o eliminar (Supr) si sus laboratorios no tienen apartados pendientes.\n"
            + "2. En Apartar laboratorio registra el apartado de un docente: laboratorio, fecha y horario. "
            + "El sistema no deja apartar un laboratorio ocupado, en mantenimiento o con más alumnos que su capacidad.\n"
            + "3. En Disponibilidad consulta qué laboratorios están libres cada día; en Apartados busca, cancela, "
            + "anota observaciones o marca cuando el maestro no llegó.\n"
            + "4. En Laboratorios agrega, edita, elimina o pon en mantenimiento cada espacio.\n"
            + "5. En Maestros agrega docentes, edita sus datos o elimina los que ya no se necesiten.\n"
            + "6. En Reportes consulta el uso y los registros semanales de los laboratorios y expórtalos a PDF o archivo de texto.\n\n"
            + "Atajos: las teclas con el número abren el menú (o el edificio, si hay más de nueve se escriben los dos dígitos), ↑ ↓ se mueven, → entra a la vista y Esc regresa al menú.";

    private Util() { }

    public static <T> void columna(TableColumn<T, String> col, Function<T, String> valor) {
        col.setCellValueFactory(c -> new ReadOnlyStringWrapper(valor.apply(c.getValue())));
    }

    public static <T> void columnaChip(TableColumn<T, String> col, Function<T, String> valor) {
        columna(col, valor);
        col.setCellFactory(c -> new TableCell<T, String>() {
            @Override
            protected void updateItem(String texto, boolean vacio) {
                super.updateItem(texto, vacio);
                if (vacio || texto == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label chip = new Label(texto);
                chip.getStyleClass().addAll("chip", claseChip(texto));
                setGraphic(chip);
                setText(null);
            }
        });
    }

    private static String claseChip(String texto) {
        if ("Confirmado".equalsIgnoreCase(texto) || "Disponible".equalsIgnoreCase(texto)) {
            return "chip-confirmado";
        } else if ("Realizado".equalsIgnoreCase(texto)) {
            return "chip-realizado";
        } else if ("Mantenimiento".equalsIgnoreCase(texto)) {
            return "chip-mant";
        } else if ("No asistió".equalsIgnoreCase(texto)) {
            return "chip-noasistio";
        } else {
            return "chip-cancelado";
        }
    }

    private static final DateTimeFormatter FMT_LARGO = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-MX"));

    public static String formato(LocalDate fecha) {
        if (fecha == null) return "";
        return fecha.format(DateTimeFormatter.ofPattern("d 'de' MMMM", Locale.forLanguageTag("es-MX")));
    }

    public static LocalDate parsearFecha(String texto) {
        if (texto == null || texto.trim().isEmpty()) return null;
        String t = texto.trim();
        try {
            return LocalDate.parse(t);
        } catch (Exception e1) {
            try {
                return LocalDate.parse(t, FMT_LARGO);
            } catch (Exception e2) {
                return null;
            }
        }
    }

    public static StringConverter<LocalDate> convertidorFecha() {
        return new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate fecha) {
                return fecha == null ? "" : fecha.format(FMT_LARGO);
            }

            @Override
            public LocalDate fromString(String texto) {
                return parsearFecha(texto);
            }
        };
    }

    public static int hora(String texto) {
        if (texto == null) return -1;
        String t = texto.trim();
        if (t.isEmpty()) return -1;
        try {
            int sep = t.indexOf(':');
            String parteHora = (sep >= 0) ? t.substring(0, sep) : t;
            return Integer.parseInt(parteHora.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static String textoSeguro(String texto) {
        return texto == null ? "" : texto.trim();
    }

    public static int parseIntSeguro(String texto, int porDefecto) {
        Integer v = entero(texto);
        return v == null ? porDefecto : v;
    }

    public static String horaTexto(int hora) {
        return String.format("%02d:00", hora);
    }

    public static void estilizar(Dialog<?> dialogo) {
        dialogo.getDialogPane().getStylesheets().add(Util.class.getResource("/application/vista/estilos.css").toExternalForm());
    }

    public static void mensaje(Alert.AlertType tipo, String titulo, String texto) {
        Alert alerta = new Alert(tipo, texto, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        estilizar(alerta);
        alerta.showAndWait();
    }

    public static boolean confirmar(String titulo, String encabezado, String texto) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, texto, ButtonType.OK, ButtonType.CANCEL);
        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);
        estilizar(alerta);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    public static void tutorialBreve() {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION, TUTORIAL, ButtonType.OK);
        alerta.setTitle("¿Cómo funciona?");
        alerta.setHeaderText("Guía rápida del sistema");
        estilizar(alerta);
        alerta.showAndWait();
    }

    public static void mostrarMensaje(Label etiqueta, String texto, boolean exito) {
        etiqueta.getStyleClass().removeAll("mensaje-ok", "mensaje-error");
        etiqueta.getStyleClass().add(exito ? "mensaje-ok" : "mensaje-error");
        etiqueta.setText(texto);
        etiqueta.setVisible(true);
        etiqueta.setManaged(true);
    }

    public static void ocultarMensaje(Label etiqueta) {
        etiqueta.setText("");
        etiqueta.setVisible(false);
        etiqueta.setManaged(false);
    }

    public static Integer entero(String texto) {
        if (texto == null) return null;
        try {
            return Integer.valueOf(texto.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
