package application.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

import application.CIndicadores;
import application.Librerias.GeneradorPdfSemanal;
import application.Librerias.ListCrud;
import application.Librerias.Util;
import application.modelo.Apartado;
import application.modelo.BaseDatos;
import application.modelo.Conexion_Access;
import application.modelo.Edificio;
import application.modelo.Laboratorio;
import application.modelo.Maestro;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

public class CPrincipal {

    private CVista vista;
    private ListCrud<Edificio> listaedificios;
    private ListCrud<Laboratorio> listalaboratorios;
    private ListCrud<Maestro> listamaestros;
    private ListCrud<Apartado> listaapartados;

    public static Edificio edificioActual;
    private static CPrincipal instancia;

    public CPrincipal(CVista vista2, ListCrud<Edificio> listaedificios, ListCrud<Laboratorio> listalaboratorios,
            ListCrud<Maestro> listamaestros, ListCrud<Apartado> listaapartados) {
        this.vista = vista2;
        this.listaedificios = listaedificios;
        this.listalaboratorios = listalaboratorios;
        this.listamaestros = listamaestros;
        this.listaapartados = listaapartados;
        instancia = this;

        if (edificioActual == null && this.listaedificios.cantidad() > 0) {
            edificioActual = this.listaedificios.obtenerTodos().get(0);
        }

        actualizarCabecera();

        this.vista.getBtnInicio().setOnAction(e -> irAInicio());
        this.vista.getBtnApartar().setOnAction(e -> irAApartar());
        this.vista.getBtnApartados().setOnAction(e -> irAApartados());
        this.vista.getBtnDisponibilidad().setOnAction(e -> irADisponibilidad());
        this.vista.getBtnLaboratorios().setOnAction(e -> irALaboratorios());
        this.vista.getBtnMaestros().setOnAction(e -> irAMaestros());
        this.vista.getBtnReportes().setOnAction(e -> irAReportes());
        this.vista.getBtnAyuda().setOnAction(e -> irAAyuda());
        this.vista.getBtnEdificio().setOnAction(e -> cambiarEdificio());

        irAInicio();
    }

    public void actualizarCabecera() {
        if (edificioActual != null) {
            vista.getLblEdificio().setText("🏛  " + edificioActual.getNombre());
        } else {
            vista.getLblEdificio().setText("🏛  Sin edificio");
        }
        String f = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-MX")));
        vista.getLblFecha().setText(f.substring(0, 1).toUpperCase() + f.substring(1));
    }

    private void cargar(String fxml, String titulo, Button activo) {
        try {
            sincronizarEstados();
            Node nodo = FXMLLoader.load(getClass().getResource("/application/vista/" + fxml));
            this.vista.getPanelContenido().getChildren().setAll(nodo);
            this.vista.getLblTituloBarra().setText(titulo);

            Button[] botones = botonesMenu();
            for (Button b : botones) {
                if (b != null) {
                    b.getStyleClass().remove("nav-btn-activo");
                    if (!b.getStyleClass().contains("nav-btn")) b.getStyleClass().add("nav-btn");
                }
            }
            if (activo != null) {
                activo.getStyleClass().remove("nav-btn");
                activo.getStyleClass().add("nav-btn-activo");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private Button[] botonesMenu() {
        return new Button[]{
            this.vista.getBtnInicio(), this.vista.getBtnApartar(), this.vista.getBtnApartados(),
            this.vista.getBtnDisponibilidad(), this.vista.getBtnLaboratorios(), this.vista.getBtnMaestros(),
            this.vista.getBtnReportes(), this.vista.getBtnAyuda()
        };
    }

    private Button[] todosBotonesSidebar() {
        return new Button[]{
            this.vista.getBtnInicio(), this.vista.getBtnApartar(), this.vista.getBtnApartados(),
            this.vista.getBtnDisponibilidad(), this.vista.getBtnLaboratorios(), this.vista.getBtnMaestros(),
            this.vista.getBtnReportes(), this.vista.getBtnAyuda(), this.vista.getBtnEdificio()
        };
    }

    public void instalarAtajos(Scene scene) {
        if (scene == null) return;
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            Node focus = scene.getFocusOwner();
            boolean enTexto = focus instanceof TextInputControl;
            Button[] sidebar = todosBotonesSidebar();
            int idxSidebar = -1;
            for (int i = 0; i < sidebar.length; i++) {
                if (sidebar[i] == focus) {
                    idxSidebar = i;
                    break;
                }
            }

            if (e.getCode() == KeyCode.ESCAPE) {
                for (Button b : sidebar) {
                    if (b != null && b.getStyleClass().contains("nav-btn-activo")) {
                        b.requestFocus();
                        e.consume();
                        return;
                    }
                }
                if (sidebar[0] != null) sidebar[0].requestFocus();
                e.consume();
                return;
            }

            if (idxSidebar >= 0) {
                if (e.getCode() == KeyCode.DOWN) {
                    Button sig = sidebar[(idxSidebar + 1) % sidebar.length];
                    if (sig != null) sig.requestFocus();
                    e.consume();
                    return;
                } else if (e.getCode() == KeyCode.UP) {
                    Button ant = sidebar[(idxSidebar - 1 + sidebar.length) % sidebar.length];
                    if (ant != null) ant.requestFocus();
                    e.consume();
                    return;
                } else if (e.getCode() == KeyCode.RIGHT) {
                    if (!this.vista.getPanelContenido().getChildren().isEmpty()) {
                        this.vista.getPanelContenido().getChildren().get(0).requestFocus();
                    }
                    e.consume();
                    return;
                } else if (e.getCode() == KeyCode.ENTER) {
                    if (sidebar[idxSidebar] != null) sidebar[idxSidebar].fire();
                    e.consume();
                    return;
                }
            }

            if (enTexto) return;

            switch (e.getCode()) {
                case DIGIT1, NUMPAD1 -> { irAInicio(); e.consume(); }
                case DIGIT2, NUMPAD2 -> { irAApartar(); e.consume(); }
                case DIGIT3, NUMPAD3 -> { irAApartados(); e.consume(); }
                case DIGIT4, NUMPAD4 -> { irADisponibilidad(); e.consume(); }
                case DIGIT5, NUMPAD5 -> { irALaboratorios(); e.consume(); }
                case DIGIT6, NUMPAD6 -> { irAMaestros(); e.consume(); }
                case DIGIT7, NUMPAD7 -> { irAReportes(); e.consume(); }
                case DIGIT8, NUMPAD8 -> { irAAyuda(); e.consume(); }
                case DIGIT9, NUMPAD9 -> { cambiarEdificio(); e.consume(); }
                default -> { }
            }
        });
    }

    public static void sincronizarEstados() {
        LocalDate hoy = LocalDate.now();
        int horaActual = LocalTime.now().getHour();

        List<Laboratorio> labsReabrir = new ArrayList<>();
        for (Laboratorio l : CIndicadores.listalaboratorios.obtenerTodos()) {
            if ("Mantenimiento".equalsIgnoreCase(l.getEstado())) {
                LocalDate reap = Util.parsearFecha(l.getReapertura());
                if (reap != null && !reap.isAfter(hoy)) {
                    labsReabrir.add(l);
                }
            }
        }

        List<Apartado> apartadosRealizados = new ArrayList<>();
        for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
            if ("Confirmado".equalsIgnoreCase(a.getEstado())) {
                LocalDate f = Util.parsearFecha(a.getFecha());
                if (f != null && (f.isBefore(hoy) || (f.equals(hoy) && a.getHoraFin() <= horaActual))) {
                    apartadosRealizados.add(a);
                }
            }
        }

        if (labsReabrir.isEmpty() && apartadosRealizados.isEmpty()) return;

        BaseDatos bd = Conexion_Access.obtenerBaseDatos();
        boolean ok = !bd.estaConectada() || bd.ejecutarEnTransaccion(() -> {
            for (Laboratorio l : labsReabrir) {
                if (!bd.modificarVarios("Laboratorios",
                        new String[]{"Estado", "Motivo", "Reapertura"},
                        new Object[]{"Disponible", "", ""},
                        "Clave", l.getClave())) {
                    return false;
                }
            }
            for (Apartado a : apartadosRealizados) {
                if (!bd.modificarSeguro("Apartados", "Estado", "Realizado", "Folio", a.getFolio())) {
                    return false;
                }
            }
            return true;
        });

        if (ok) {
            for (Laboratorio l : labsReabrir) {
                l.setEstado("Disponible");
                l.setMotivo("");
                l.setReapertura("");
            }
            for (Apartado a : apartadosRealizados) {
                a.setEstado("Realizado");
            }
        }
    }

    public void irAInicio() { cargar("VistaInicio.fxml", "Panel general", this.vista.getBtnInicio()); }
    public void irAApartar() { cargar("VistaApartar.fxml", "Apartar laboratorio", this.vista.getBtnApartar()); }
    public void irAApartados() { cargar("VistaApartados.fxml", "Apartados", this.vista.getBtnApartados()); }
    public void irADisponibilidad() { cargar("VistaDisponibilidad.fxml", "Disponibilidad del día", this.vista.getBtnDisponibilidad()); }
    public void irALaboratorios() { cargar("VistaLaboratorios.fxml", "Laboratorios", this.vista.getBtnLaboratorios()); }
    public void irAMaestros() { cargar("VistaMaestros.fxml", "Maestros", this.vista.getBtnMaestros()); }
    public void irAReportes() { cargar("VistaReportes.fxml", "Reportes de uso", this.vista.getBtnReportes()); }
    public void irAAyuda() { cargar("VistaAyuda.fxml", "¿Cómo funciona?", this.vista.getBtnAyuda()); }
    public void cambiarEdificio() { CIndicadores.mostrarEdificios(); }

    public static void navegarA(String destino) {
        if (instancia == null) return;
        switch (destino) {
            case "apartar" -> instancia.irAApartar();
            case "apartados" -> instancia.irAApartados();
            case "disponibilidad" -> instancia.irADisponibilidad();
            default -> instancia.irAInicio();
        }
    }

    public static boolean ocupaHorario(Apartado a) {
        if (a == null) return false;
        String estado = a.getEstado();
        return !"Cancelado".equalsIgnoreCase(estado) && !"No asistió".equalsIgnoreCase(estado);
    }

    public static boolean esPendiente(Apartado a) {
        return a != null && "Confirmado".equalsIgnoreCase(a.getEstado());
    }

    public static boolean estaEnMantenimientoEnFecha(Laboratorio lab, LocalDate fecha) {
        if (lab == null || !"Mantenimiento".equalsIgnoreCase(lab.getEstado())) return false;
        if (fecha == null) return true;
        if (fecha.isBefore(LocalDate.now())) return false;
        LocalDate reapertura = Util.parsearFecha(lab.getReapertura());
        return reapertura == null || fecha.isBefore(reapertura);
    }

    public static boolean perteneceAEdificioActual(Apartado a) {
        if (edificioActual == null || a == null) return true;
        for (Laboratorio l : CIndicadores.listalaboratorios.obtenerTodos()) {
            if (l.getClave() != null && l.getClave().equalsIgnoreCase(a.getClaveLab())) {
                return edificioActual.getPrefijo() != null && edificioActual.getPrefijo().equalsIgnoreCase(l.getPrefijoEdificio());
            }
        }
        return false;
    }

    // --- 1. EDIFICIOS ---
    public static class Edificios {
        @FXML private HBox raiz;
        @FXML private ScrollPane scrollEdificios;
        @FXML private VBox listaEdificios;
        @FXML private Button btnAgregar, btnAyuda;

        private final List<Button> botonesEdificio = new ArrayList<>();
        private final List<Edificio> edificiosRenderizados = new ArrayList<>();
        private String bufferDigitos = "";
        private long ultimoDigitoMs = 0;

        @FXML
        private void initialize() {
            scrollEdificios.prefViewportHeightProperty().bind(Bindings.min(326.0, listaEdificios.heightProperty().add(4)));
            raiz.addEventFilter(KeyEvent.KEY_PRESSED, this::manejarTecla);
            reconstruir();
        }

        private void manejarTecla(KeyEvent e) {
            int focoIdx = -1;
            for (int i = 0; i < botonesEdificio.size(); i++) {
                if (botonesEdificio.get(i).isFocused()) {
                    focoIdx = i;
                    break;
                }
            }

            if (e.getCode() == KeyCode.DOWN && !botonesEdificio.isEmpty()) {
                botonesEdificio.get((focoIdx + 1) % botonesEdificio.size()).requestFocus();
                e.consume();
                return;
            }
            if (e.getCode() == KeyCode.UP && !botonesEdificio.isEmpty()) {
                int prev = (focoIdx <= 0) ? botonesEdificio.size() - 1 : focoIdx - 1;
                botonesEdificio.get(prev).requestFocus();
                e.consume();
                return;
            }
            if (e.getCode() == KeyCode.ENTER && focoIdx >= 0) {
                botonesEdificio.get(focoIdx).fire();
                e.consume();
                return;
            }
            if (e.getCode() == KeyCode.R && focoIdx >= 0) {
                renombrar(edificiosRenderizados.get(focoIdx));
                e.consume();
                return;
            }
            if (e.getCode() == KeyCode.DELETE && focoIdx >= 0) {
                eliminar(edificiosRenderizados.get(focoIdx));
                e.consume();
                return;
            }
            if (e.getCode() == KeyCode.A) {
                agregarEdificio();
                e.consume();
                return;
            }
            if (e.getCode() == KeyCode.H) {
                verAyuda();
                e.consume();
                return;
            }

            String txt = e.getText();
            if (txt != null && txt.length() == 1 && Character.isDigit(txt.charAt(0))) {
                long ahora = System.currentTimeMillis();
                if (ahora - ultimoDigitoMs > 800) bufferDigitos = "";
                ultimoDigitoMs = ahora;
                bufferDigitos += txt;
                Integer num = Util.entero(bufferDigitos);
                if (num != null && num >= 1 && num <= botonesEdificio.size()) {
                    if (botonesEdificio.size() <= 9 || bufferDigitos.length() >= 2) {
                        botonesEdificio.get(num - 1).fire();
                        bufferDigitos = "";
                    } else {
                        botonesEdificio.get(num - 1).requestFocus();
                    }
                    e.consume();
                } else {
                    bufferDigitos = "";
                }
            }
        }

        private boolean existeNombreEdificio(String nombre, String prefijoIgnorar) {
            for (Edificio e : CIndicadores.listaedificios.obtenerTodos()) {
                if (prefijoIgnorar != null && prefijoIgnorar.equalsIgnoreCase(e.getPrefijo())) continue;
                if (e.getNombre() != null && e.getNombre().equalsIgnoreCase(nombre)) return true;
            }
            return false;
        }

        private void renombrar(Edificio ed) {
            pedirTexto("Renombrar", "Nuevo nombre:", ed.getNombre(), txt -> {
                if (txt == null || txt.trim().isEmpty()) return "El nombre no puede estar vacío.";
                String nuevoNombre = txt.trim();
                if (nuevoNombre.length() > 100) return "El nombre no puede superar 100 caracteres.";
                if (existeNombreEdificio(nuevoNombre, ed.getPrefijo())) return "Ya existe un edificio con ese nombre.";
                BaseDatos bd = Conexion_Access.obtenerBaseDatos();
                boolean ok = bd.modificarSeguro("Edificios", "Nombre", nuevoNombre, "Prefijo", ed.getPrefijo());
                if (!ok) return "Error al actualizar el edificio en la base de datos.";
                ed.setNombre(nuevoNombre);
                return null;
            });
        }

        private void reconstruir() {
            listaEdificios.getChildren().clear();
            botonesEdificio.clear();
            edificiosRenderizados.clear();
            ObservableList<Edificio> lista = CIndicadores.listaedificios.obtenerTodos();
            for (int i = 0; i < lista.size(); i++) {
                Edificio ed = lista.get(i);

                Label num = new Label(String.valueOf(i + 1));
                num.getStyleClass().add("badge-num-texto");
                StackPane badge = new StackPane(num);
                badge.getStyleClass().add("badge-num");
                badge.setMinSize(36, 36);

                Label nom = new Label(ed.getNombre());
                nom.getStyleClass().add("edificio-nombre");

                int countLabs = 0;
                for (Laboratorio l : CIndicadores.listalaboratorios.obtenerTodos()) {
                    if (l.getPrefijoEdificio() != null && l.getPrefijoEdificio().equalsIgnoreCase(ed.getPrefijo())) countLabs++;
                }
                Label det = new Label(countLabs == 1 ? "1 laboratorio registrado" : countLabs + " laboratorios registrados");
                det.getStyleClass().add("edificio-detalle");

                Button btn = new Button("", new HBox(14, badge, new VBox(2, nom, det)));
                btn.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                btn.setMaxWidth(Double.MAX_VALUE);
                btn.getStyleClass().add("edificio-btn");
                btn.setOnAction(e -> {
                    CPrincipal.edificioActual = ed;
                    CIndicadores.mostrarPrincipal();
                });

                Button ren = new Button("✎");
                ren.getStyleClass().add("btn-icono");
                ren.setOnAction(e -> renombrar(ed));

                Button elim = new Button("🗑");
                elim.getStyleClass().addAll("btn-icono", "btn-icono-peligro");
                elim.setOnAction(e -> eliminar(ed));

                botonesEdificio.add(btn);
                edificiosRenderizados.add(ed);

                HBox.setHgrow(btn, Priority.ALWAYS);
                listaEdificios.getChildren().add(new HBox(8, btn, ren, elim));
            }
        }

        private void pedirTexto(String tit, String hdr, String def, java.util.function.Function<String, String> accion) {
            TextInputDialog d = new TextInputDialog(def);
            d.setTitle(tit);
            d.setHeaderText(hdr);
            Util.estilizar(d);
            d.showAndWait().ifPresent(txt -> {
                String err = accion.apply(txt);
                if (err != null) Util.mensaje(Alert.AlertType.WARNING, "Aviso", err);
                else reconstruir();
            });
        }

        private String siguientePrefijoEdificio() {
            int max = 0;
            for (Edificio e : CIndicadores.listaedificios.obtenerTodos()) {
                if (e.getPrefijo() != null && e.getPrefijo().toUpperCase().startsWith("ED")) {
                    Integer num = Util.entero(e.getPrefijo().substring(2));
                    if (num != null && num > max) max = num;
                }
            }
            return "ED" + (max + 1);
        }

        @FXML
        private void agregarEdificio() {
            pedirTexto("Agregar edificio", "Nombre:", "", txt -> {
                if (txt == null || txt.trim().isEmpty()) return "Escribe el nombre.";
                String nombre = txt.trim();
                if (nombre.length() > 100) return "El nombre no puede superar 100 caracteres.";
                if (existeNombreEdificio(nombre, null)) return "Ya existe un edificio con ese nombre.";
                String prefijo = siguientePrefijoEdificio();
                BaseDatos bd = Conexion_Access.obtenerBaseDatos();
                boolean ok = bd.insertar("Edificios", "Prefijo, Nombre", new Object[]{prefijo, nombre});
                if (!ok) return "Error al guardar el edificio en la base de datos.";
                CIndicadores.listaedificios.agregar(new Edificio(prefijo, nombre));
                return null;
            });
        }

        private void eliminar(Edificio ed) {
            List<Laboratorio> labsEdificio = new ArrayList<>();
            for (Laboratorio l : CIndicadores.listalaboratorios.obtenerTodos()) {
                if (l.getPrefijoEdificio() != null && l.getPrefijoEdificio().equalsIgnoreCase(ed.getPrefijo())) {
                    labsEdificio.add(l);
                }
            }
            for (Laboratorio l : labsEdificio) {
                for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
                    if (a.getClaveLab() != null && a.getClaveLab().equalsIgnoreCase(l.getClave()) && CPrincipal.esPendiente(a)) {
                        Util.mensaje(Alert.AlertType.WARNING, "Aviso",
                                "No se puede eliminar: el laboratorio «" + l.getNombre() + "» tiene apartados confirmados pendientes.");
                        return;
                    }
                }
            }
            String detalle = labsEdificio.isEmpty()
                    ? "Se borrará el edificio."
                    : "Se borrarán el edificio, sus " + labsEdificio.size() + " laboratorio(s), notas e historial.";
            if (Util.confirmar("Eliminar", "¿Eliminar «" + ed.getNombre() + "»?", detalle)) {
                BaseDatos bd = Conexion_Access.obtenerBaseDatos();
                bd.asegurarTablaNotas();
                boolean ok = bd.ejecutarEnTransaccion(() -> {
                    for (Laboratorio l : labsEdificio) {
                        if (!bd.eliminarSiExisten("NotasLaboratorio", "ClaveLab", l.getClave())) return false;
                        if (!bd.eliminarSiExisten("Apartados", "ClaveLab", l.getClave())) return false;
                        if (!bd.eliminarSiExisten("Laboratorios", "Clave", l.getClave())) return false;
                    }
                    return bd.eliminar("Edificios", "Prefijo", ed.getPrefijo());
                });
                if (!ok) {
                    Util.mensaje(Alert.AlertType.ERROR, "Error", "No se pudo eliminar el edificio en la base de datos.");
                    return;
                }
                for (Laboratorio l : labsEdificio) {
                    String claveLab = l.getClave();
                    CIndicadores.listaapartados.obtenerTodos().removeIf(
                            a -> a.getClaveLab() != null && a.getClaveLab().equalsIgnoreCase(claveLab));
                    CIndicadores.listalaboratorios.eliminar(l);
                }
                CIndicadores.listaedificios.eliminar(ed);
                if (CPrincipal.edificioActual != null && CPrincipal.edificioActual.equals(ed)) {
                    CPrincipal.edificioActual = CIndicadores.listaedificios.cantidad() > 0
                            ? CIndicadores.listaedificios.obtenerTodos().get(0) : null;
                }
                reconstruir();
            }
        }

        @FXML
        private void verAyuda() { Util.tutorialBreve(); }
    }

    // --- 2. INICIO ---
    public static class Inicio {
        @FXML private Label lblBienvenida, lblApartadosHoy, lblMaestros, lblLabsDisponibles, lblAlumnosHoy;
        @FXML private TableView<Apartado> tablaProximos;
        @FXML private TableColumn<Apartado, String> colFecha, colHorario, colLab, colMateria, colEstado;

        @FXML
        private void initialize() {
            String nomEdificio = (CPrincipal.edificioActual != null) ? CPrincipal.edificioActual.getNombre() : "la FIT";
            lblBienvenida.setText("Hoy en " + nomEdificio + ".");

            LocalDate hoyFecha = LocalDate.now();
            String hoy = hoyFecha.toString();
            int countHoy = 0, alumnosHoy = 0;
            ObservableList<Apartado> proximos = FXCollections.observableArrayList();

            for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
                if (!CPrincipal.perteneceAEdificioActual(a)) continue;
                if (!CPrincipal.ocupaHorario(a)) continue;

                if (hoy.equals(a.getFecha())) {
                    countHoy++;
                    alumnosHoy += a.getAlumnos();
                }
                LocalDate f = Util.parsearFecha(a.getFecha());
                if (f != null && !f.isBefore(hoyFecha)) {
                    proximos.add(a);
                }
            }
            proximos.sort(Comparator.comparing(Apartado::getFecha, Comparator.nullsLast(String::compareTo))
                    .thenComparingInt(Apartado::getHoraInicio));

            int totalLabs = 0, dispLabs = 0;
            for (Laboratorio l : CIndicadores.listalaboratorios.obtenerTodos()) {
                if (CPrincipal.edificioActual == null
                        || (l.getPrefijoEdificio() != null && l.getPrefijoEdificio().equalsIgnoreCase(CPrincipal.edificioActual.getPrefijo()))) {
                    totalLabs++;
                    if ("Disponible".equalsIgnoreCase(l.getEstado())) dispLabs++;
                }
            }

            lblApartadosHoy.setText(String.valueOf(countHoy));
            lblMaestros.setText(String.valueOf(CIndicadores.listamaestros.cantidad()));
            lblLabsDisponibles.setText(dispLabs + " / " + totalLabs);
            lblAlumnosHoy.setText(String.valueOf(alumnosHoy));

            colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
            colHorario.setCellValueFactory(new PropertyValueFactory<>("horario"));
            colLab.setCellValueFactory(new PropertyValueFactory<>("nombreLab"));
            colMateria.setCellValueFactory(new PropertyValueFactory<>("materia"));
            Util.columnaChip(colEstado, Apartado::getEstado);

            tablaProximos.setPlaceholder(new Label("No hay apartados próximos."));
            tablaProximos.setItems(proximos);
        }

        @FXML private void nuevoApartado() { CPrincipal.navegarA("apartar"); }
        @FXML private void verApartados() { CPrincipal.navegarA("apartados"); }
    }

    // --- 3. APARTAR ---
    public static class Apartar {
        @FXML private Label lblSolicitante, lblMensaje, lblInfoLab, lblTituloOcupacion;
        @FXML private ComboBox<Maestro> cmbDocente;
        @FXML private ComboBox<Laboratorio> cmbLab;
        @FXML private DatePicker dpFecha;
        @FXML private ComboBox<String> cmbInicio, cmbFin;
        @FXML private TextField txtMateria, txtGrupo, txtAlumnos;
        @FXML private TextArea txtMotivo;
        @FXML private ListView<String> listaOcupacion;

        @FXML
        private void initialize() {
            String nomEdificio = (CPrincipal.edificioActual != null) ? CPrincipal.edificioActual.getNombre() : "FIT";
            lblSolicitante.setText(nomEdificio + " · Administración");

            cmbDocente.setItems(CIndicadores.listamaestros.obtenerTodos());
            if (!cmbDocente.getItems().isEmpty()) cmbDocente.getSelectionModel().selectFirst();

            for (int h = 7; h < 21; h++) cmbInicio.getItems().add(Util.horaTexto(h));
            cmbInicio.valueProperty().addListener((o, a, n) -> {
                if (n == null) return;
                int h = Util.hora(n);
                ObservableList<String> opc = FXCollections.observableArrayList();
                for (int i = h + 1; i <= 21; i++) opc.add(Util.horaTexto(i));
                cmbFin.setItems(opc);
                if (!opc.isEmpty()) cmbFin.setValue(opc.get(0));
            });
            cmbInicio.setValue("12:00");
            cmbFin.setValue("14:00");

            dpFecha.setConverter(Util.convertidorFecha());
            dpFecha.setValue(LocalDate.now().plusDays(1));
            dpFecha.valueProperty().addListener((o, a, n) -> refrescarLabs());
            cmbLab.valueProperty().addListener((o, a, n) -> mostrarLab());
            refrescarLabs();
        }

        private void refrescarLabs() {
            LocalDate dia = dpFecha.getValue();
            lblTituloOcupacion.setText(dia == null ? "Ocupación" : "Ocupación · " + Util.formato(dia));

            Laboratorio previo = cmbLab.getValue();
            ObservableList<Laboratorio> libres = FXCollections.observableArrayList();
            for (Laboratorio l : CIndicadores.listalaboratorios.obtenerTodos()) {
                if (CPrincipal.edificioActual == null
                        || (l.getPrefijoEdificio() != null && l.getPrefijoEdificio().equalsIgnoreCase(CPrincipal.edificioActual.getPrefijo()))) {
                    if (!CPrincipal.estaEnMantenimientoEnFecha(l, dia)) {
                        libres.add(l);
                    }
                }
            }
            cmbLab.setItems(libres);
            cmbLab.setDisable(libres.isEmpty());
            if (!libres.isEmpty()) {
                if (previo != null && libres.contains(previo)) {
                    cmbLab.setValue(previo);
                } else {
                    cmbLab.setValue(libres.get(0));
                }
            } else {
                cmbLab.setValue(null);
            }
            mostrarLab();
        }

        private void mostrarLab() {
            Laboratorio l = cmbLab.getValue();
            if (l == null) {
                lblInfoLab.setText("Sin laboratorios disponibles.");
                listaOcupacion.getItems().clear();
                return;
            }
            lblInfoLab.setText("Capacidad: " + l.getCapacidad() + " alumnos | Equipos: " + l.getEquipos() + " | Ubicación: " + l.getUbicacion());
            ObservableList<String> oc = FXCollections.observableArrayList();
            LocalDate dia = dpFecha.getValue();
            if (dia != null) {
                String dStr = dia.toString();
                List<Apartado> delDia = new ArrayList<>();
                for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
                    if (a.getClaveLab() != null && a.getClaveLab().equalsIgnoreCase(l.getClave())
                            && dStr.equals(a.getFecha()) && CPrincipal.ocupaHorario(a)) {
                        delDia.add(a);
                    }
                }
                delDia.sort(Comparator.comparingInt(Apartado::getHoraInicio));
                for (Apartado a : delDia) {
                    oc.add(a.getHorario() + " - " + a.getMateria() + " (" + a.getGrupo() + ") · " + a.getNombreMaestro());
                }
            }
            listaOcupacion.setItems(oc);
        }

        @FXML
        private void registrar() {
            Maestro docente = cmbDocente.getValue();
            Laboratorio lab = cmbLab.getValue();
            LocalDate fecha = dpFecha.getValue();
            String iniStr = cmbInicio.getValue(), finStr = cmbFin.getValue();
            String materia = txtMateria.getText().trim();
            String grupo = txtGrupo.getText().trim();
            Integer alum = Util.entero(txtAlumnos.getText());

            if (docente == null || lab == null || fecha == null || iniStr == null || finStr == null) {
                Util.mostrarMensaje(lblMensaje, "Completa todos los campos obligatorios.", false);
                return;
            }
            LocalDate hoy = LocalDate.now();
            if (fecha.isBefore(hoy)) {
                Util.mostrarMensaje(lblMensaje, "No se pueden registrar apartados en fechas pasadas.", false);
                return;
            }
            if (CPrincipal.estaEnMantenimientoEnFecha(lab, fecha)) {
                Util.mostrarMensaje(lblMensaje, "El laboratorio se encuentra en mantenimiento en esa fecha.", false);
                return;
            }
            if (materia.isEmpty() || grupo.isEmpty()) {
                Util.mostrarMensaje(lblMensaje, "Escribe la materia y el grupo.", false);
                return;
            }
            if (materia.length() > 100) {
                Util.mostrarMensaje(lblMensaje, "La materia no puede superar 100 caracteres.", false);
                return;
            }
            if (grupo.length() > 20) {
                Util.mostrarMensaje(lblMensaje, "El grupo no puede superar 20 caracteres.", false);
                return;
            }
            if (alum == null || alum <= 0) {
                Util.mostrarMensaje(lblMensaje, "Ingresa un número válido de alumnos.", false);
                return;
            }
            if (alum > lab.getCapacidad()) {
                Util.mostrarMensaje(lblMensaje, "El número de alumnos supera la capacidad de " + lab.getCapacidad() + ".", false);
                return;
            }

            int hIni = Util.hora(iniStr), hFin = Util.hora(finStr);
            if (hIni < 7 || hFin > 21 || hIni >= hFin) {
                Util.mostrarMensaje(lblMensaje, "La hora de inicio debe ser menor a la hora de fin (07:00 a 21:00).", false);
                return;
            }
            if (fecha.equals(hoy) && hIni <= LocalTime.now().getHour()) {
                Util.mostrarMensaje(lblMensaje, "No se puede apartar en una hora que ya comenzó o pasó hoy.", false);
                return;
            }

            String motivo = txtMotivo.getText() == null ? "" : txtMotivo.getText().trim();
            if (motivo.length() > 255) {
                Util.mostrarMensaje(lblMensaje, "El motivo no puede superar 255 caracteres.", false);
                return;
            }

            for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
                if (!fecha.toString().equals(a.getFecha()) || !CPrincipal.ocupaHorario(a)) continue;
                boolean traslapa = !(hFin <= a.getHoraInicio() || hIni >= a.getHoraFin());
                if (!traslapa) continue;

                if (a.getClaveLab() != null && a.getClaveLab().equalsIgnoreCase(lab.getClave())) {
                    Util.mostrarMensaje(lblMensaje, "El laboratorio ya está ocupado en ese horario por " + a.getNombreMaestro() + ".", false);
                    return;
                }
                if (a.getIdMaestro() == docente.getId()) {
                    Util.mostrarMensaje(lblMensaje, "El docente " + docente.getNombre() + " ya tiene otro apartado en ese horario (" + a.getNombreLab() + ").", false);
                    return;
                }
            }

            int maxFolio = 0;
            for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
                if (a.getFolio() != null && a.getFolio().toUpperCase().startsWith("AP-")) {
                    Integer num = Util.entero(a.getFolio().substring(3));
                    if (num != null && num > maxFolio) maxFolio = num;
                }
            }
            String folio = "AP-" + String.format("%04d", maxFolio + 1);

            BaseDatos bd = Conexion_Access.obtenerBaseDatos();
            boolean ok = bd.insertar("Apartados", "Folio, ClaveLab, IdMaestro, NombreMaestro, NombreLab, Fecha, HoraInicio, HoraFin, Materia, Grupo, Alumnos, Estado, Motivo, Anotacion",
                    new Object[]{folio, lab.getClave(), docente.getId(), docente.getNombre(), lab.getNombre(), fecha.toString(),
                            hIni, hFin, materia, grupo, alum, "Confirmado", motivo, ""});

            if (!ok) {
                Util.mostrarMensaje(lblMensaje, "Error al registrar el apartado en la base de datos.", false);
                return;
            }

            Apartado nodo = new Apartado(folio, lab.getClave(), docente.getId(), docente.getNombre(), lab.getNombre(),
                    fecha.toString(), hIni, hFin, materia, grupo, alum, "Confirmado", motivo, "");
            CIndicadores.listaapartados.agregar(nodo);

            limpiarCampos();
            mostrarLab();
            Util.mostrarMensaje(lblMensaje, "Apartado " + folio + " registrado con éxito.", true);
        }

        private void limpiarCampos() {
            txtMateria.clear();
            txtGrupo.clear();
            txtAlumnos.clear();
            txtMotivo.clear();
        }

        @FXML
        private void limpiar() {
            limpiarCampos();
            Util.ocultarMensaje(lblMensaje);
        }
    }

    // --- 4. APARTADOS ---
    public static class Apartados {
        @FXML private Label lblAlcance, lblMensaje;
        @FXML private TextField txtBuscar, txtAnotacion;
        @FXML private ComboBox<String> cmbEstado;
        @FXML private TableView<Apartado> tabla;
        @FXML private TableColumn<Apartado, String> colFolio, colLab, colFecha, colHorario, colMateria, colGrupo, colSolicitante, colEstado;
        @FXML private Button btnCancelar, btnAnotar, btnNoLlego;

        private FilteredList<Apartado> filtrados;

        @FXML
        private void initialize() {
            colFolio.setCellValueFactory(new PropertyValueFactory<>("folio"));
            colLab.setCellValueFactory(new PropertyValueFactory<>("nombreLab"));
            colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
            colHorario.setCellValueFactory(new PropertyValueFactory<>("horario"));
            colMateria.setCellValueFactory(new PropertyValueFactory<>("materia"));
            colGrupo.setCellValueFactory(new PropertyValueFactory<>("grupo"));
            colSolicitante.setCellValueFactory(new PropertyValueFactory<>("nombreMaestro"));
            Util.columnaChip(colEstado, Apartado::getEstado);

            cmbEstado.getItems().addAll("Todos", "Confirmado", "Realizado", "No asistió", "Cancelado");
            cmbEstado.setValue("Todos");

            filtrados = new FilteredList<>(CIndicadores.listaapartados.obtenerTodos(), CPrincipal::perteneceAEdificioActual);
            SortedList<Apartado> ordenados = new SortedList<>(filtrados);
            ordenados.comparatorProperty().bind(tabla.comparatorProperty());
            tabla.setItems(ordenados);

            txtBuscar.textProperty().addListener((o, a, t) -> filtrar());
            cmbEstado.valueProperty().addListener((o, a, e) -> filtrar());

            btnCancelar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
            btnAnotar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
            btnNoLlego.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());

            tabla.getSelectionModel().selectedItemProperty().addListener((o, a, f) -> txtAnotacion.setText(f == null ? "" : f.getAnotacion()));
            filtrar();
            actualizarAlcance();
        }

        private void actualizarAlcance() {
            int totalEd = 0;
            for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
                if (CPrincipal.perteneceAEdificioActual(a)) totalEd++;
            }
            String nomEd = (CPrincipal.edificioActual != null) ? CPrincipal.edificioActual.getNombre() : "todos los edificios";
            lblAlcance.setText("Apartados en " + nomEd + " (" + totalEd + " registrados)");
        }

        private void filtrar() {
            String q = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
            String st = cmbEstado.getValue();
            filtrados.setPredicate(a -> {
                if (!CPrincipal.perteneceAEdificioActual(a)) return false;
                boolean coincideEstado = ("Todos".equals(st) || (a.getEstado() != null && a.getEstado().equalsIgnoreCase(st)));
                if (!coincideEstado) return false;
                if (q.isEmpty()) return true;
                return (a.getFolio() != null && a.getFolio().toLowerCase().contains(q))
                        || (a.getNombreLab() != null && a.getNombreLab().toLowerCase().contains(q))
                        || (a.getMateria() != null && a.getMateria().toLowerCase().contains(q))
                        || (a.getGrupo() != null && a.getGrupo().toLowerCase().contains(q))
                        || (a.getNombreMaestro() != null && a.getNombreMaestro().toLowerCase().contains(q));
            });
        }

        @FXML
        private void cancelarApartado() {
            Apartado a = tabla.getSelectionModel().getSelectedItem();
            if (a == null) return;
            if ("Cancelado".equalsIgnoreCase(a.getEstado()) || "No asistió".equalsIgnoreCase(a.getEstado()) || "Realizado".equalsIgnoreCase(a.getEstado())) {
                Util.mostrarMensaje(lblMensaje, "No se puede cancelar un apartado en estado «" + a.getEstado() + "».", false);
                return;
            }
            if (Util.confirmar("Cancelar", "¿Cancelar " + a.getFolio() + "?", "El laboratorio quedará libre.")) {
                BaseDatos bd = Conexion_Access.obtenerBaseDatos();
                boolean ok = bd.modificarSeguro("Apartados", "Estado", "Cancelado", "Folio", a.getFolio());
                if (!ok) {
                    Util.mostrarMensaje(lblMensaje, "Error al cancelar en la base de datos.", false);
                    return;
                }
                a.setEstado("Cancelado");
                tabla.refresh();
                filtrar();
                Util.mostrarMensaje(lblMensaje, "Apartado cancelado.", true);
            }
        }

        @FXML
        private void maestroNoLlego() {
            Apartado a = tabla.getSelectionModel().getSelectedItem();
            if (a == null) return;
            if ("Cancelado".equalsIgnoreCase(a.getEstado()) || "No asistió".equalsIgnoreCase(a.getEstado())) {
                Util.mostrarMensaje(lblMensaje, "El apartado ya está marcado como «" + a.getEstado() + "».", false);
                return;
            }
            LocalDate fechaAp = Util.parsearFecha(a.getFecha());
            LocalDate hoy = LocalDate.now();
            if (fechaAp != null && (fechaAp.isAfter(hoy) || (fechaAp.equals(hoy) && a.getHoraInicio() > LocalTime.now().getHour()))) {
                Util.mostrarMensaje(lblMensaje, "Solo se puede marcar «No asistió» después de la hora de inicio del apartado.", false);
                return;
            }
            BaseDatos bd = Conexion_Access.obtenerBaseDatos();
            boolean ok = bd.modificarSeguro("Apartados", "Estado", "No asistió", "Folio", a.getFolio());
            if (!ok) {
                Util.mostrarMensaje(lblMensaje, "Error al actualizar el estado en la base de datos.", false);
                return;
            }
            a.setEstado("No asistió");
            tabla.refresh();
            filtrar();
            Util.mostrarMensaje(lblMensaje, "Marcado como no asistió.", true);
        }

        @FXML
        private void guardarAnotacion() {
            Apartado a = tabla.getSelectionModel().getSelectedItem();
            if (a == null) return;
            String anotacion = txtAnotacion.getText() == null ? "" : txtAnotacion.getText().trim();
            if (anotacion.length() > 255) {
                Util.mostrarMensaje(lblMensaje, "La anotación no puede superar 255 caracteres.", false);
                return;
            }
            BaseDatos bd = Conexion_Access.obtenerBaseDatos();
            boolean ok = bd.modificarSeguro("Apartados", "Anotacion", anotacion, "Folio", a.getFolio());
            if (!ok) {
                Util.mostrarMensaje(lblMensaje, "Error al guardar la anotación en la base de datos.", false);
                return;
            }
            a.setAnotacion(anotacion);
            Util.mostrarMensaje(lblMensaje, "Anotación guardada.", true);
        }
    }

    // --- 5. DISPONIBILIDAD ---
    public static class Disponibilidad {
        @FXML private Label lblSubtitulo;
        @FXML private DatePicker dpDia;
        @FXML private GridPane cuadricula;

        @FXML
        private void initialize() {
            String nomEd = (CPrincipal.edificioActual != null) ? CPrincipal.edificioActual.getNombre() : "Edificio";
            lblSubtitulo.setText("Laboratorios de " + nomEd + " por hora del día.");
            dpDia.setConverter(Util.convertidorFecha());
            dpDia.setValue(LocalDate.now());
            dpDia.valueProperty().addListener((o, a, n) -> construir());
            construir();
        }

        private Label celda(String txt, String... css) {
            Label l = new Label(txt);
            l.getStyleClass().addAll(css);
            l.setAlignment(Pos.CENTER);
            return l;
        }

        private void construir() {
            cuadricula.getChildren().clear();
            LocalDate dia = dpDia.getValue() == null ? LocalDate.now() : dpDia.getValue();
            cuadricula.add(celda("Laboratorio", "celda-encabezado", "celda-lab"), 0, 0);
            for (int h = 7; h < 21; h++) {
                cuadricula.add(celda(Util.horaTexto(h), "celda-encabezado"), h - 7 + 1, 0);
            }

            List<Laboratorio> labs = new ArrayList<>();
            for (Laboratorio l : CIndicadores.listalaboratorios.obtenerTodos()) {
                if (CPrincipal.edificioActual == null
                        || (l.getPrefijoEdificio() != null && l.getPrefijoEdificio().equalsIgnoreCase(CPrincipal.edificioActual.getPrefijo()))) {
                    labs.add(l);
                }
            }

            for (int i = 0; i < labs.size(); i++) {
                Laboratorio lab = labs.get(i);
                Label nom = celda(lab.getNombre(), "celda-lab");
                nom.setAlignment(Pos.CENTER_LEFT);
                cuadricula.add(nom, 0, i + 1);

                boolean mant = CPrincipal.estaEnMantenimientoEnFecha(lab, dia);
                for (int h = 7; h < 21; h++) {
                    final int hora = h;
                    Apartado oc = null;
                    for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
                        if (a.getClaveLab() != null && a.getClaveLab().equalsIgnoreCase(lab.getClave())
                                && dia.toString().equals(a.getFecha()) && CPrincipal.ocupaHorario(a)) {
                            if (hora >= a.getHoraInicio() && hora < a.getHoraFin()) {
                                oc = a;
                                break;
                            }
                        }
                    }
                    Label c = mant ? celda("Mant.", "celda", "celda-mant")
                            : (oc != null ? celda("Ocupado", "celda", "celda-ocupada") : celda("Libre", "celda", "celda-libre"));
                    if (oc != null) {
                        Tooltip.install(c, new Tooltip(oc.getMateria() + "\n" + oc.getNombreMaestro()));
                    }
                    cuadricula.add(c, h - 7 + 1, i + 1);
                }
            }
        }
    }

    // --- 6. LABORATORIOS ---
    public static class Laboratorios {
        @FXML private Label lblEdificio, lblTituloDatos, lblSubtituloDatos, lblMensaje, lblMensajeEstado;
        @FXML private TableView<Laboratorio> tabla;
        @FXML private TableColumn<Laboratorio, String> colId, colNombre, colUbicacion, colResponsable, colEstado;
        @FXML private TableColumn<Laboratorio, Integer> colCapacidad, colEquipos;
        @FXML private TextField txtClave, txtNombre, txtCapacidad, txtEquipos, txtSoftware, txtResponsable, txtMotivo;
        @FXML private ComboBox<String> cmbEdificio, cmbPlanta, cmbEstado;
        @FXML private TextArea txtCaracteristicas, txtNota;
        @FXML private DatePicker dpReapertura;
        @FXML private ListView<String> listaNotas;

        private Laboratorio sel;

        @FXML
        private void initialize() {
            String nomEd = (CPrincipal.edificioActual != null) ? CPrincipal.edificioActual.getNombre() : "Edificio";
            lblEdificio.setText(nomEd);

            colId.setCellValueFactory(new PropertyValueFactory<>("clave"));
            colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
            colUbicacion.setCellValueFactory(new PropertyValueFactory<>("ubicacion"));
            colCapacidad.setCellValueFactory(new PropertyValueFactory<>("capacidad"));
            colEquipos.setCellValueFactory(new PropertyValueFactory<>("equipos"));
            colResponsable.setCellValueFactory(new PropertyValueFactory<>("responsable"));
            Util.columnaChip(colEstado, Laboratorio::getEstado);

            for (Edificio e : CIndicadores.listaedificios.obtenerTodos()) {
                cmbEdificio.getItems().add(e.getPrefijo());
            }
            cmbPlanta.getItems().addAll("Planta Baja", "Planta Alta");
            cmbEstado.getItems().addAll("Disponible", "Mantenimiento");
            dpReapertura.setConverter(Util.convertidorFecha());

            ObservableList<Laboratorio> labsEd = FXCollections.observableArrayList();
            for (Laboratorio l : CIndicadores.listalaboratorios.obtenerTodos()) {
                if (CPrincipal.edificioActual == null
                        || (l.getPrefijoEdificio() != null && l.getPrefijoEdificio().equalsIgnoreCase(CPrincipal.edificioActual.getPrefijo()))) {
                    labsEd.add(l);
                }
            }
            tabla.setItems(labsEd);
            tabla.getSelectionModel().selectedItemProperty().addListener((o, a, l) -> { if (l != null) cargarForm(l); });
            prepararNuevo();
        }

        private void cargarForm(Laboratorio l) {
            sel = l;
            lblTituloDatos.setText("Editar laboratorio");
            txtClave.setText(l.getClave());
            txtClave.setDisable(true);
            txtNombre.setText(l.getNombre());
            cmbEdificio.setValue(l.getPrefijoEdificio());
            cmbEdificio.setDisable(true);
            cmbPlanta.setValue(l.getPlanta());
            txtCapacidad.setText(String.valueOf(l.getCapacidad()));
            txtEquipos.setText(String.valueOf(l.getEquipos()));
            txtResponsable.setText(l.getResponsable());
            txtSoftware.setText(l.getSoftware());
            txtCaracteristicas.setText(l.getCaracteristicas());
            cmbEstado.setValue(l.getEstado());
            txtMotivo.setText(l.getMotivo() == null ? "" : l.getMotivo());
            dpReapertura.setValue(Util.parsearFecha(l.getReapertura()));
            listaNotas.setItems(FXCollections.observableArrayList(l.getNotas()));
        }

        private void prepararNuevo() {
            sel = null;
            tabla.getSelectionModel().clearSelection();
            lblTituloDatos.setText("Nuevo laboratorio");
            txtClave.clear();
            txtClave.setDisable(false);
            txtNombre.clear();
            if (CPrincipal.edificioActual != null) cmbEdificio.setValue(CPrincipal.edificioActual.getPrefijo());
            cmbEdificio.setDisable(false);
            cmbPlanta.setValue("Planta Baja");
            txtCapacidad.clear();
            txtEquipos.clear();
            txtResponsable.clear();
            txtSoftware.clear();
            txtCaracteristicas.clear();
            cmbEstado.setValue("Disponible");
            txtMotivo.clear();
            dpReapertura.setValue(null);
            txtNota.clear();
            listaNotas.getItems().clear();
        }

        @FXML private void nuevoLaboratorio() { prepararNuevo(); txtNombre.requestFocus(); }
        @FXML private void limpiar() { prepararNuevo(); }
        @FXML private void editarSeleccionado() { if (sel != null) txtNombre.requestFocus(); }

        private String siguienteClaveLab() {
            int max = 100;
            for (Laboratorio l : CIndicadores.listalaboratorios.obtenerTodos()) {
                if (l.getClave() != null && l.getClave().toUpperCase().startsWith("L")) {
                    Integer num = Util.entero(l.getClave().substring(1));
                    if (num != null && num > max) max = num;
                }
            }
            return "L" + (max + 1);
        }

        private boolean existeClaveLab(String clave) {
            for (Laboratorio l : CIndicadores.listalaboratorios.obtenerTodos()) {
                if (l.getClave() != null && l.getClave().equalsIgnoreCase(clave)) {
                    return true;
                }
            }
            return false;
        }

        private boolean existeNombreLabEnEdificio(String nombre, String prefijoEdificio, String claveIgnorar) {
            for (Laboratorio l : CIndicadores.listalaboratorios.obtenerTodos()) {
                if (claveIgnorar != null && claveIgnorar.equalsIgnoreCase(l.getClave())) continue;
                if (l.getPrefijoEdificio() != null && l.getPrefijoEdificio().equalsIgnoreCase(prefijoEdificio)
                        && l.getNombre() != null && l.getNombre().equalsIgnoreCase(nombre)) {
                    return true;
                }
            }
            return false;
        }

        private List<Apartado> apartadosAfectadosMantenimiento(Laboratorio lab, String reapertura) {
            LocalDate hoy = LocalDate.now();
            LocalDate fin = Util.parsearFecha(reapertura);
            List<Apartado> afectados = new ArrayList<>();
            for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
                if (a.getClaveLab() != null && a.getClaveLab().equalsIgnoreCase(lab.getClave())
                        && "Confirmado".equalsIgnoreCase(a.getEstado())) {
                    LocalDate f = Util.parsearFecha(a.getFecha());
                    if (f != null && !f.isBefore(hoy) && (fin == null || f.isBefore(fin))) {
                        afectados.add(a);
                    }
                }
            }
            return afectados;
        }

        private boolean cancelarAfectadosEnBD(BaseDatos bd, List<Apartado> afectados) {
            if (afectados.isEmpty()) return true;
            for (Apartado a : afectados) {
                if (!bd.modificarSeguro("Apartados", "Estado", "Cancelado", "Folio", a.getFolio())) {
                    return false;
                }
            }
            return true;
        }

        private void marcarAfectadosCanceladosEnMemoria(List<Apartado> afectados) {
            for (Apartado a : afectados) {
                a.setEstado("Cancelado");
            }
        }

        @FXML
        private void guardarLaboratorio() {
            String nom = txtNombre.getText().trim();
            Integer cap = Util.entero(txtCapacidad.getText());
            Integer eq = Util.entero(txtEquipos.getText());
            String resp = txtResponsable.getText().trim();
            String prefijoEd = cmbEdificio.getValue();
            String software = txtSoftware.getText().trim();
            String caracteristicas = txtCaracteristicas.getText().trim();

            if (nom.isEmpty() || cap == null || eq == null || resp.isEmpty() || prefijoEd == null) {
                Util.mostrarMensaje(lblMensaje, "Completa todos los campos obligatorios.", false);
                return;
            }
            if (cap <= 0 || eq < 0) {
                Util.mostrarMensaje(lblMensaje, "La capacidad debe ser mayor a 0 y los equipos 0 o más.", false);
                return;
            }
            if (nom.length() > 100 || resp.length() > 100) {
                Util.mostrarMensaje(lblMensaje, "El nombre y el responsable no pueden superar 100 caracteres.", false);
                return;
            }
            if (software.length() > 255 || caracteristicas.length() > 255) {
                Util.mostrarMensaje(lblMensaje, "El software y las características no pueden superar 255 caracteres.", false);
                return;
            }
            if (existeNombreLabEnEdificio(nom, prefijoEd, sel == null ? null : sel.getClave())) {
                Util.mostrarMensaje(lblMensaje, "Ya existe un laboratorio con ese nombre en el mismo edificio.", false);
                return;
            }

            if (sel != null) {
                String planta = cmbPlanta.getValue() == null ? "Planta Baja" : cmbPlanta.getValue();
                String estado = cmbEstado.getValue() == null ? "Disponible" : cmbEstado.getValue();
                boolean mant = "Mantenimiento".equalsIgnoreCase(estado);
                String motivo = mant && txtMotivo.getText() != null ? txtMotivo.getText().trim() : "";
                LocalDate fechaReap = mant ? dpReapertura.getValue() : null;
                if (mant && fechaReap != null && !fechaReap.isAfter(LocalDate.now())) {
                    Util.mostrarMensaje(lblMensaje, "La fecha de reapertura debe ser posterior a hoy.", false);
                    return;
                }
                String reapertura = (fechaReap != null) ? fechaReap.toString() : "";

                if (motivo.length() > 255) {
                    Util.mostrarMensaje(lblMensaje, "El motivo no puede superar 255 caracteres.", false);
                    return;
                }

                List<Apartado> afectados = mant ? apartadosAfectadosMantenimiento(sel, reapertura) : Collections.emptyList();
                if (!afectados.isEmpty() && !Util.confirmar("Mantenimiento",
                        "Se cancelarán " + afectados.size() + " apartado(s) confirmado(s).",
                        "Al poner el laboratorio en mantenimiento, esos apartados quedarán cancelados. ¿Continuar?")) {
                    return;
                }

                String nombreAnterior = sel.getNombre();
                BaseDatos bd = Conexion_Access.obtenerBaseDatos();
                boolean ok = bd.ejecutarEnTransaccion(() -> {
                    boolean updLab = bd.modificarVarios(
                            "Laboratorios",
                            new String[]{"Nombre", "Planta", "Capacidad", "Equipos", "Responsable", "Software", "Caracteristicas", "Estado", "Motivo", "Reapertura"},
                            new Object[]{nom, planta, cap, eq, resp, software, caracteristicas, estado, motivo, reapertura},
                            "Clave",
                            sel.getClave()
                    );
                    if (!updLab) return false;
                    if (!nom.equals(nombreAnterior)
                            && !bd.modificarSeguroSiExisten("Apartados", "NombreLab", nom, "ClaveLab", sel.getClave())) {
                        return false;
                    }
                    return cancelarAfectadosEnBD(bd, afectados);
                });

                if (!ok) {
                    Util.mostrarMensaje(lblMensaje, "Error al guardar los cambios en la base de datos.", false);
                    return;
                }

                marcarAfectadosCanceladosEnMemoria(afectados);
                if (!nom.equals(nombreAnterior)) {
                    for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
                        if (a.getClaveLab() != null && a.getClaveLab().equalsIgnoreCase(sel.getClave())) {
                            a.setNombreLab(nom);
                        }
                    }
                }

                sel.setNombre(nom);
                sel.setPlanta(planta);
                sel.setCapacidad(cap);
                sel.setEquipos(eq);
                sel.setResponsable(resp);
                sel.setSoftware(software);
                sel.setCaracteristicas(caracteristicas);
                sel.setEstado(estado);
                sel.setMotivo(motivo);
                sel.setReapertura(reapertura);
                txtMotivo.setText(motivo);
                dpReapertura.setValue(Util.parsearFecha(reapertura));

                tabla.refresh();
                Util.mostrarMensaje(lblMensaje, "Cambios guardados.", true);
            } else {
                String clv = txtClave.getText().trim().isEmpty() ? siguienteClaveLab() : txtClave.getText().trim();
                if (clv.length() > 10) {
                    Util.mostrarMensaje(lblMensaje, "La clave del laboratorio no puede superar 10 caracteres.", false);
                    return;
                }
                if (existeClaveLab(clv)) {
                    Util.mostrarMensaje(lblMensaje, "Ya existe un laboratorio con la clave «" + clv + "».", false);
                    return;
                }

                String planta = cmbPlanta.getValue() == null ? "Planta Baja" : cmbPlanta.getValue();

                BaseDatos bd = Conexion_Access.obtenerBaseDatos();
                boolean ok = bd.insertar("Laboratorios", "Clave, PrefijoEdificio, Nombre, Planta, Capacidad, Equipos, Responsable, Software, Caracteristicas, Estado, Motivo, Reapertura",
                        new Object[]{clv, prefijoEd, nom, planta, cap, eq, resp, software, caracteristicas, "Disponible", "", ""});

                if (!ok) {
                    Util.mostrarMensaje(lblMensaje, "Error al registrar el laboratorio en la base de datos.", false);
                    return;
                }

                Laboratorio nodo = new Laboratorio(clv, prefijoEd, nom, planta, cap, eq, resp,
                        software, caracteristicas, "Disponible", "", "");
                CIndicadores.listalaboratorios.agregar(nodo);

                boolean mismoEdificio = CPrincipal.edificioActual == null
                        || prefijoEd.equalsIgnoreCase(CPrincipal.edificioActual.getPrefijo());
                if (mismoEdificio) {
                    tabla.getItems().add(nodo);
                }

                prepararNuevo();
                Util.mostrarMensaje(lblMensaje,
                        mismoEdificio ? "Laboratorio agregado." : "Laboratorio agregado al edificio " + prefijoEd + ".",
                        true);
            }
        }

        @FXML
        private void eliminarLaboratorio() {
            if (sel == null) {
                Util.mostrarMensaje(lblMensaje, "Selecciona un laboratorio primero.", false);
                return;
            }
            for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
                if (a.getClaveLab() != null && a.getClaveLab().equalsIgnoreCase(sel.getClave()) && CPrincipal.esPendiente(a)) {
                    Util.mensaje(Alert.AlertType.WARNING, "Aviso", "No se puede eliminar: tiene apartados confirmados pendientes.");
                    return;
                }
            }
            if (Util.confirmar("Eliminar", "¿Eliminar «" + sel.getNombre() + "»?", "Se borrarán sus datos, notas e historial de apartados.")) {
                BaseDatos bd = Conexion_Access.obtenerBaseDatos();
                bd.asegurarTablaNotas();
                boolean ok = bd.ejecutarEnTransaccion(() ->
                        bd.eliminarSiExisten("NotasLaboratorio", "ClaveLab", sel.getClave())
                                && bd.eliminarSiExisten("Apartados", "ClaveLab", sel.getClave())
                                && bd.eliminar("Laboratorios", "Clave", sel.getClave())
                );

                if (!ok) {
                    Util.mostrarMensaje(lblMensaje, "Error al eliminar el laboratorio en la base de datos.", false);
                    return;
                }

                String claveEliminada = sel.getClave();
                CIndicadores.listaapartados.obtenerTodos().removeIf(
                        a -> a.getClaveLab() != null && a.getClaveLab().equalsIgnoreCase(claveEliminada));
                CIndicadores.listalaboratorios.eliminar(sel);
                tabla.getItems().remove(sel);

                prepararNuevo();
                Util.mostrarMensaje(lblMensaje, "Laboratorio eliminado.", true);
            }
        }

        private void aplicarEstado(String nuevoEstado, String motivo, String reapertura) {
            if (motivo != null && motivo.length() > 255) {
                Util.mostrarMensaje(lblMensajeEstado, "El motivo no puede superar 255 caracteres.", false);
                return;
            }
            boolean mant = "Mantenimiento".equalsIgnoreCase(nuevoEstado);
            if (mant && reapertura != null && !reapertura.isEmpty()) {
                LocalDate fechaReap = Util.parsearFecha(reapertura);
                if (fechaReap != null && !fechaReap.isAfter(LocalDate.now())) {
                    Util.mostrarMensaje(lblMensajeEstado, "La fecha de reapertura debe ser posterior a hoy.", false);
                    return;
                }
            }
            List<Apartado> afectados = mant ? apartadosAfectadosMantenimiento(sel, reapertura) : Collections.emptyList();
            if (!afectados.isEmpty() && !Util.confirmar("Mantenimiento",
                    "Se cancelarán " + afectados.size() + " apartado(s) confirmado(s).",
                    "Al poner el laboratorio en mantenimiento, esos apartados quedarán cancelados. ¿Continuar?")) {
                return;
            }

            BaseDatos bd = Conexion_Access.obtenerBaseDatos();
            boolean ok = bd.ejecutarEnTransaccion(() -> {
                boolean updLab = bd.modificarVarios(
                        "Laboratorios",
                        new String[]{"Estado", "Motivo", "Reapertura"},
                        new Object[]{nuevoEstado, motivo, reapertura},
                        "Clave",
                        sel.getClave()
                );
                if (!updLab) return false;
                return cancelarAfectadosEnBD(bd, afectados);
            });

            if (!ok) {
                Util.mostrarMensaje(lblMensajeEstado, "Error al guardar el estado en la base de datos.", false);
                return;
            }

            marcarAfectadosCanceladosEnMemoria(afectados);

            sel.setEstado(nuevoEstado);
            sel.setMotivo(motivo);
            sel.setReapertura(reapertura);
            cmbEstado.setValue(nuevoEstado);
            txtMotivo.setText(motivo);
            dpReapertura.setValue(Util.parsearFecha(reapertura));
            tabla.refresh();
            String extra = afectados.isEmpty() ? "" : " (" + afectados.size() + " apartado(s) cancelado(s))";
            Util.mostrarMensaje(lblMensajeEstado, "Estado guardado: " + nuevoEstado + extra, true);
        }

        @FXML
        private void cambiarEstado() {
            if (sel == null) {
                Util.mostrarMensaje(lblMensajeEstado, "Selecciona un laboratorio primero.", false);
                return;
            }
            boolean mant = !"Mantenimiento".equalsIgnoreCase(sel.getEstado());
            String nuevoEstado = mant ? "Mantenimiento" : "Disponible";
            String motivo = mant ? (txtMotivo.getText() == null ? "" : txtMotivo.getText().trim()) : "";
            String reapertura = (mant && dpReapertura.getValue() != null) ? dpReapertura.getValue().toString() : "";
            aplicarEstado(nuevoEstado, motivo, reapertura);
        }

        @FXML
        private void guardarEstado() {
            if (sel == null) {
                Util.mostrarMensaje(lblMensajeEstado, "Selecciona un laboratorio primero.", false);
                return;
            }
            String nuevoEstado = cmbEstado.getValue() == null ? "Disponible" : cmbEstado.getValue();
            boolean mant = "Mantenimiento".equalsIgnoreCase(nuevoEstado);
            String motivo = mant && txtMotivo.getText() != null ? txtMotivo.getText().trim() : "";
            String reapertura = (mant && dpReapertura.getValue() != null) ? dpReapertura.getValue().toString() : "";
            aplicarEstado(nuevoEstado, motivo, reapertura);
        }

        @FXML
        private void anotar() {
            if (sel == null) {
                Util.mostrarMensaje(lblMensajeEstado, "Selecciona un laboratorio primero.", false);
                return;
            }
            String texto = txtNota.getText() == null ? "" : txtNota.getText().trim();
            if (texto.isEmpty()) return;
            if (texto.length() > 255) {
                Util.mostrarMensaje(lblMensajeEstado, "La nota no puede superar 255 caracteres.", false);
                return;
            }

            BaseDatos bd = Conexion_Access.obtenerBaseDatos();
            boolean ok = bd.asegurarTablaNotas() && bd.insertar("NotasLaboratorio", "ClaveLab, Texto", new Object[]{sel.getClave(), texto});

            if (!ok) {
                Util.mostrarMensaje(lblMensajeEstado, "Error al guardar la nota en la base de datos.", false);
                return;
            }

            sel.agregarNota(texto);
            listaNotas.setItems(FXCollections.observableArrayList(sel.getNotas()));
            txtNota.clear();
            Util.mostrarMensaje(lblMensajeEstado, "Nota guardada.", true);
        }
    }

    // --- 7. MAESTROS ---
    public static class Maestros {
        @FXML private Label lblResumen, lblTituloForm, lblMensaje;
        @FXML private TextField txtBuscar, txtNombre, txtCorreo, txtDepartamento;
        @FXML private TableView<Maestro> tabla;
        @FXML private TableColumn<Maestro, String> colNombre, colCorreo, colDepartamento;
        @FXML private Button btnEliminar, btnGuardar;

        private Maestro editando;
        private FilteredList<Maestro> filtrados;

        @FXML
        private void initialize() {
            colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
            colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
            colDepartamento.setCellValueFactory(new PropertyValueFactory<>("departamento"));

            filtrados = new FilteredList<>(CIndicadores.listamaestros.obtenerTodos(), m -> true);
            txtBuscar.textProperty().addListener((o, a, txt) -> {
                String q = txt == null ? "" : txt.trim().toLowerCase();
                filtrados.setPredicate(m -> q.isEmpty()
                        || (m.getNombre() != null && m.getNombre().toLowerCase().contains(q))
                        || (m.getCorreo() != null && m.getCorreo().toLowerCase().contains(q)));
            });
            tabla.setItems(filtrados);

            btnEliminar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
            tabla.getSelectionModel().selectedItemProperty().addListener((o, a, m) -> {
                if (m != null) {
                    editando = m;
                    lblTituloForm.setText("Editar maestro");
                    btnGuardar.setText("Guardar cambios");
                    txtNombre.setText(m.getNombre());
                    txtCorreo.setText(m.getCorreo());
                    txtDepartamento.setText(m.getDepartamento());
                }
            });
            recargar();
        }

        private void recargar() {
            lblResumen.setText(CIndicadores.listamaestros.cantidad() + " maestros registrados");
        }

        @FXML
        private void guardarMaestro() {
            String nom = txtNombre.getText().trim();
            String correo = txtCorreo.getText().trim();
            String depto = txtDepartamento.getText().trim();
            if (nom.isEmpty()) {
                Util.mostrarMensaje(lblMensaje, "Escribe el nombre del maestro.", false);
                return;
            }
            if (correo.isEmpty() || !correo.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                Util.mostrarMensaje(lblMensaje, "Escribe un correo institucional válido.", false);
                return;
            }
            if (nom.length() > 100 || correo.length() > 100 || depto.length() > 100) {
                Util.mostrarMensaje(lblMensaje, "Nombre, correo y departamento no pueden superar 100 caracteres.", false);
                return;
            }
            for (Maestro m : CIndicadores.listamaestros.obtenerTodos()) {
                if (editando != null && m.getId() == editando.getId()) continue;
                if (m.getNombre() != null && m.getNombre().equalsIgnoreCase(nom)) {
                    Util.mostrarMensaje(lblMensaje, "Ya existe un maestro registrado con ese nombre.", false);
                    return;
                }
                if (m.getCorreo() != null && m.getCorreo().equalsIgnoreCase(correo)) {
                    Util.mostrarMensaje(lblMensaje, "Ya existe un maestro registrado con ese correo.", false);
                    return;
                }
            }

            if (editando != null) {
                String nombreAnterior = editando.getNombre();
                BaseDatos bd = Conexion_Access.obtenerBaseDatos();
                boolean ok = bd.ejecutarEnTransaccion(() -> {
                    boolean upd = bd.modificarVarios(
                            "Maestros",
                            new String[]{"Nombre", "Correo", "Departamento"},
                            new Object[]{nom, correo, depto},
                            "Id",
                            editando.getId()
                    );
                    if (!upd) return false;
                    if (!nom.equals(nombreAnterior)) {
                        return bd.modificarSeguroSiExisten("Apartados", "NombreMaestro", nom, "IdMaestro", editando.getId());
                    }
                    return true;
                });

                if (!ok) {
                    Util.mostrarMensaje(lblMensaje, "Error al guardar los cambios en la base de datos.", false);
                    return;
                }

                if (!nom.equals(nombreAnterior)) {
                    for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
                        if (a.getIdMaestro() == editando.getId()) {
                            a.setNombreMaestro(nom);
                        }
                    }
                }

                editando.setNombre(nom);
                editando.setCorreo(correo);
                editando.setDepartamento(depto);

                tabla.refresh();
                Util.mostrarMensaje(lblMensaje, "Cambios guardados.", true);
            } else {
                int maxId = 0;
                for (Maestro m : CIndicadores.listamaestros.obtenerTodos()) {
                    if (m.getId() > maxId) maxId = m.getId();
                }
                for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
                    if (a.getIdMaestro() > maxId) maxId = a.getIdMaestro();
                }
                int nextId = maxId + 1;

                BaseDatos bd = Conexion_Access.obtenerBaseDatos();
                boolean ok = bd.insertar("Maestros", "Id, Nombre, Correo, Departamento",
                        new Object[]{nextId, nom, correo, depto});

                if (!ok) {
                    Util.mostrarMensaje(lblMensaje, "Error al agregar el maestro en la base de datos.", false);
                    return;
                }

                Maestro nodo = new Maestro(nextId, nom, correo, depto);
                CIndicadores.listamaestros.agregar(nodo);

                Util.mostrarMensaje(lblMensaje, "Maestro agregado.", true);
            }
            recargar();
            limpiar();
        }

        @FXML
        private void limpiar() {
            editando = null;
            tabla.getSelectionModel().clearSelection();
            lblTituloForm.setText("Agregar maestro");
            btnGuardar.setText("Agregar maestro");
            txtNombre.clear();
            txtCorreo.clear();
            txtDepartamento.clear();
        }

        @FXML
        private void eliminarMaestro() {
            Maestro m = tabla.getSelectionModel().getSelectedItem();
            if (m == null) return;
            for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
                if (a.getIdMaestro() == m.getId() && CPrincipal.esPendiente(a)) {
                    Util.mensaje(Alert.AlertType.WARNING, "Aviso", "No se puede eliminar: tiene apartados confirmados pendientes.");
                    return;
                }
            }
            if (Util.confirmar("Eliminar", "¿Eliminar a " + m.getNombre() + "?", "Ya no se podrá seleccionar.")) {
                BaseDatos bd = Conexion_Access.obtenerBaseDatos();
                boolean ok = bd.eliminar("Maestros", "Id", m.getId());

                if (!ok) {
                    Util.mostrarMensaje(lblMensaje, "Error al eliminar el maestro en la base de datos.", false);
                    return;
                }

                CIndicadores.listamaestros.eliminar(m);

                recargar();
                limpiar();
                Util.mostrarMensaje(lblMensaje, "Maestro eliminado.", true);
            }
        }
    }

    // --- 8. REPORTES ---
    public static class Reportes {
        public static class FilaReporte {
            private String nombre;
            private int apartados, horas, alumnos, noAsistio, cancelados;

            public FilaReporte(String nombre) { this.nombre = nombre; }
            public String getNombre() { return nombre; }
            public int getApartados() { return apartados; }
            public int getHoras() { return horas; }
            public int getAlumnos() { return alumnos; }
            public int getNoAsistio() { return noAsistio; }
            public int getCancelados() { return cancelados; }
            public void sumarApartado(int h, int al) { this.apartados++; this.horas += h; this.alumnos += al; }
            public void sumarNoAsistio() { this.noAsistio++; }
            public void sumarCancelado() { this.cancelados++; }
        }

        @FXML private Label lblSubtitulo, lblMensaje;
        @FXML private DatePicker dpDesde, dpHasta;
        @FXML private TableView<FilaReporte> tabla;
        @FXML private TableColumn<FilaReporte, String> colLab;
        @FXML private TableColumn<FilaReporte, Integer> colApartados, colHoras, colAlumnos, colNoAsistio, colCancelados;
        @FXML private BarChart<String, Number> grafica;

        private final ObservableList<FilaReporte> filas = FXCollections.observableArrayList();
        private final List<Apartado> apartadosPeriodo = new ArrayList<>();

        @FXML
        private void initialize() {
            dpDesde.setConverter(Util.convertidorFecha());
            dpHasta.setConverter(Util.convertidorFecha());

            colLab.setCellValueFactory(new PropertyValueFactory<>("nombre"));
            colApartados.setCellValueFactory(new PropertyValueFactory<>("apartados"));
            colHoras.setCellValueFactory(new PropertyValueFactory<>("horas"));
            colAlumnos.setCellValueFactory(new PropertyValueFactory<>("alumnos"));
            colNoAsistio.setCellValueFactory(new PropertyValueFactory<>("noAsistio"));
            colCancelados.setCellValueFactory(new PropertyValueFactory<>("cancelados"));

            grafica.setAnimated(false);
            grafica.setLegendVisible(false);
            if (grafica.getXAxis() instanceof CategoryAxis) {
                ((CategoryAxis) grafica.getXAxis()).setTickLabelRotation(20);
            }
            semanaActual();
        }

        @FXML
        private void semanaActual() {
            LocalDate hoy = LocalDate.now();
            dpDesde.setValue(hoy.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)));
            dpHasta.setValue(hoy.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)));
            generar();
        }

        @FXML
        private void semanaAnterior() {
            LocalDate base = dpDesde.getValue() != null ? dpDesde.getValue().minusWeeks(1) : LocalDate.now().minusWeeks(1);
            dpDesde.setValue(base.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)));
            dpHasta.setValue(base.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)));
            generar();
        }

        @FXML
        private void generar() {
            LocalDate d = dpDesde.getValue(), h = dpHasta.getValue();
            if (d == null || h == null || d.isAfter(h)) {
                Util.mostrarMensaje(lblMensaje, "Fechas incorrectas.", false);
                return;
            }
            Util.ocultarMensaje(lblMensaje);
            filas.clear();
            apartadosPeriodo.clear();

            for (Laboratorio l : CIndicadores.listalaboratorios.obtenerTodos()) {
                if (CPrincipal.edificioActual != null
                        && (l.getPrefijoEdificio() == null || !l.getPrefijoEdificio().equalsIgnoreCase(CPrincipal.edificioActual.getPrefijo()))) {
                    continue;
                }
                FilaReporte r = new FilaReporte(l.getNombre());
                for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
                    if (a.getClaveLab() != null && a.getClaveLab().equalsIgnoreCase(l.getClave())) {
                        LocalDate f = Util.parsearFecha(a.getFecha());
                        if (f != null && !f.isBefore(d) && !f.isAfter(h)) {
                            apartadosPeriodo.add(a);
                            if ("Confirmado".equalsIgnoreCase(a.getEstado()) || "Realizado".equalsIgnoreCase(a.getEstado())) {
                                int hrs = Math.max(1, a.getHoraFin() - a.getHoraInicio());
                                r.sumarApartado(hrs, a.getAlumnos());
                            } else if ("No asistió".equalsIgnoreCase(a.getEstado())) {
                                r.sumarNoAsistio();
                            } else if ("Cancelado".equalsIgnoreCase(a.getEstado())) {
                                r.sumarCancelado();
                            }
                        }
                    }
                }
                filas.add(r);
            }

            tabla.setItems(filas);
            lblSubtitulo.setText("Periodo: " + d + " al " + h + " · " + apartadosPeriodo.size() + " registro(s)");
            grafica.getData().clear();

            int maxHoras = 0;
            for (FilaReporte f : filas) {
                if (f.getHoras() > maxHoras) maxHoras = f.getHoras();
            }
            if (grafica.getYAxis() instanceof NumberAxis yAxis) {
                yAxis.setAutoRanging(false);
                yAxis.setLowerBound(0);
                int tope = Math.max(4, ((maxHoras + 3) / 4) * 4);
                int paso = Math.max(1, tope / 4);
                yAxis.setUpperBound(tope);
                yAxis.setTickUnit(paso);
                yAxis.setMinorTickVisible(false);
            }

            XYChart.Series<String, Number> s = new XYChart.Series<>();
            filas.forEach(f -> s.getData().add(new XYChart.Data<>(f.getNombre(), f.getHoras())));
            grafica.getData().add(s);
        }

        @FXML
        private void exportarPdf() {
            LocalDate d = dpDesde.getValue(), h = dpHasta.getValue();
            if (d == null || h == null || d.isAfter(h)) {
                Util.mostrarMensaje(lblMensaje, "Selecciona un rango de fechas válido antes de exportar.", false);
                return;
            }
            generar();
            FileChooser fc = new FileChooser();
            fc.setTitle("Exportar reporte semanal en PDF");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Documento PDF (*.pdf)", "*.pdf"));
            String nomEdDisplay = (CPrincipal.edificioActual != null) ? CPrincipal.edificioActual.getNombre() : "General";
            String nomEdArchivo = nomEdDisplay.replaceAll("[^A-Za-z0-9_-]", "_");
            fc.setInitialFileName("reporte-semanal-" + nomEdArchivo + "-" + d + "_a_" + h + ".pdf");
            java.io.File arc = fc.showSaveDialog(tabla.getScene().getWindow());
            if (arc == null) return;
            if (!arc.getName().toLowerCase().endsWith(".pdf")) {
                arc = new java.io.File(arc.getParentFile(), arc.getName() + ".pdf");
            }

            try {
                GeneradorPdfSemanal.generar(arc, nomEdDisplay, d, h, apartadosPeriodo, filas);
                Util.mostrarMensaje(lblMensaje, "PDF semanal exportado a " + arc.getName(), true);
            } catch (IOException e) {
                Util.mensaje(Alert.AlertType.ERROR, "Error al generar PDF", e.getMessage());
            }
        }

        @FXML
        private void exportar() {
            if (filas.isEmpty()) {
                Util.mostrarMensaje(lblMensaje, "No hay datos para exportar en el periodo seleccionado.", false);
                return;
            }
            FileChooser fc = new FileChooser();
            fc.setTitle("Exportar TXT");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivo de texto (*.txt)", "*.txt"));
            String nomEd = (CPrincipal.edificioActual != null) ? CPrincipal.edificioActual.getNombre().replace(' ', '_') : "General";
            fc.setInitialFileName("reporte-" + nomEd + ".txt");
            java.io.File arc = fc.showSaveDialog(tabla.getScene().getWindow());
            if (arc == null) return;

            StringBuilder sb = new StringBuilder("REPORTE DE USO - " + nomEd + "\n\n");
            filas.forEach(f -> sb.append(String.format("%-25s %4d ap | %3d h | %4d alum | %2d noAsist | %2d canc\n",
                    f.getNombre(), f.getApartados(), f.getHoras(), f.getAlumnos(), f.getNoAsistio(), f.getCancelados())));
            try {
                Files.writeString(arc.toPath(), sb.toString());
                Util.mostrarMensaje(lblMensaje, "Exportado a " + arc.getName(), true);
            } catch (IOException e) {
                Util.mensaje(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        }
    }
}
