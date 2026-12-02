package application.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import application.CIndicadores;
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
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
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
            Node nodo = FXMLLoader.load(getClass().getResource("/application/vista/" + fxml));
            this.vista.getPanelContenido().getChildren().setAll(nodo);
            this.vista.getLblTituloBarra().setText(titulo);

            Button[] botones = {
                this.vista.getBtnInicio(), this.vista.getBtnApartar(), this.vista.getBtnApartados(),
                this.vista.getBtnDisponibilidad(), this.vista.getBtnLaboratorios(), this.vista.getBtnMaestros(),
                this.vista.getBtnReportes(), this.vista.getBtnAyuda()
            };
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

    public static boolean perteneceAEdificioActual(Apartado a) {
        if (edificioActual == null || a == null) return true;
        for (Laboratorio l : CIndicadores.listalaboratorios.obtenerTodos()) {
            if (l.getClave() != null && l.getClave().equalsIgnoreCase(a.getClaveLab())) {
                return edificioActual.getPrefijo().equalsIgnoreCase(l.getPrefijoEdificio());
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

        @FXML
        private void initialize() {
            scrollEdificios.prefViewportHeightProperty().bind(Bindings.min(326.0, listaEdificios.heightProperty().add(4)));
            reconstruir();
        }

        private void reconstruir() {
            listaEdificios.getChildren().clear();
            ObservableList<Edificio> lista = CIndicadores.listaedificios.obtenerTodos();
            for (int i = 0; i < lista.size(); i++) {
                final int idx = i;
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
                    if (l.getPrefijoEdificio().equalsIgnoreCase(ed.getPrefijo())) countLabs++;
                }
                Label det = new Label(countLabs + " laboratorios registrados");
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
                ren.setOnAction(e -> pedirTexto("Renombrar", "Nuevo nombre:", ed.getNombre(), txt -> {
                    if (txt == null || txt.trim().isEmpty()) return "El nombre no puede estar vacío.";
                    String nuevoNombre = txt.trim();
                    Conexion_Access con = new Conexion_Access("", "ApartadosLabFIT.accdb", "", "");
                    BaseDatos bd = new BaseDatos(con.getConexion());
                    boolean ok = bd.modificarSeguro("Edificios", "Nombre", nuevoNombre, "Prefijo", ed.getPrefijo());
                    con.cerrarConexion();
                    if (!ok) return "Error al actualizar el edificio en la base de datos.";
                    ed.setNombre(nuevoNombre);
                    return null;
                }));

                Button elim = new Button("🗑");
                elim.getStyleClass().addAll("btn-icono", "btn-icono-peligro");
                elim.setOnAction(e -> eliminar(ed));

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
                String prefijo = siguientePrefijoEdificio();
                Conexion_Access con = new Conexion_Access("", "ApartadosLabFIT.accdb", "", "");
                BaseDatos bd = new BaseDatos(con.getConexion());
                boolean ok = bd.insertar("Edificios", "Prefijo, Nombre", new String[]{prefijo, nombre});
                con.cerrarConexion();
                if (!ok) return "Error al guardar el edificio en la base de datos.";
                CIndicadores.listaedificios.agregar(new Edificio(prefijo, nombre));
                return null;
            });
        }

        private void eliminar(Edificio ed) {
            for (Laboratorio l : CIndicadores.listalaboratorios.obtenerTodos()) {
                if (l.getPrefijoEdificio().equalsIgnoreCase(ed.getPrefijo())) {
                    Util.mensaje(Alert.AlertType.WARNING, "Aviso", "No se puede eliminar: tiene laboratorios registrados.");
                    return;
                }
            }
            if (Util.confirmar("Eliminar", "¿Eliminar «" + ed.getNombre() + "»?", "Se borrarán sus datos.")) {
                Conexion_Access con = new Conexion_Access("", "ApartadosLabFIT.accdb", "", "");
                BaseDatos bd = new BaseDatos(con.getConexion());
                boolean ok = bd.eliminar("Edificios", "Prefijo", ed.getPrefijo());
                con.cerrarConexion();
                if (!ok) {
                    Util.mensaje(Alert.AlertType.ERROR, "Error", "No se pudo eliminar el edificio en la base de datos.");
                    return;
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
                if (CPrincipal.edificioActual == null || l.getPrefijoEdificio().equalsIgnoreCase(CPrincipal.edificioActual.getPrefijo())) {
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
            colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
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

            dpFecha.setValue(LocalDate.now().plusDays(1));
            dpFecha.valueProperty().addListener((o, a, n) -> refrescarLabs());
            cmbLab.valueProperty().addListener((o, a, n) -> mostrarLab());
            refrescarLabs();
        }

        private void refrescarLabs() {
            LocalDate dia = dpFecha.getValue();
            lblTituloOcupacion.setText(dia == null ? "Ocupación" : "Ocupación: " + dia);

            ObservableList<Laboratorio> libres = FXCollections.observableArrayList();
            for (Laboratorio l : CIndicadores.listalaboratorios.obtenerTodos()) {
                if (CPrincipal.edificioActual == null || l.getPrefijoEdificio().equalsIgnoreCase(CPrincipal.edificioActual.getPrefijo())) {
                    if (!"Mantenimiento".equalsIgnoreCase(l.getEstado())) {
                        libres.add(l);
                    }
                }
            }
            cmbLab.setItems(libres);
            cmbLab.setDisable(libres.isEmpty());
            if (!libres.isEmpty()) cmbLab.setValue(libres.get(0));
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
                for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
                    if (a.getClaveLab().equalsIgnoreCase(l.getClave()) && dStr.equals(a.getFecha()) && CPrincipal.ocupaHorario(a)) {
                        oc.add(a.getHorario() + " - " + a.getMateria() + " (" + a.getGrupo() + ") · " + a.getNombreMaestro());
                    }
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
            if (fecha.isBefore(LocalDate.now())) {
                Util.mostrarMensaje(lblMensaje, "No se pueden registrar apartados en fechas pasadas.", false);
                return;
            }
            if (materia.isEmpty() || grupo.isEmpty()) {
                Util.mostrarMensaje(lblMensaje, "Escribe la materia y el grupo.", false);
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
            if (hIni >= hFin) {
                Util.mostrarMensaje(lblMensaje, "La hora de inicio debe ser menor a la hora de fin.", false);
                return;
            }

            for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
                if (!fecha.toString().equals(a.getFecha()) || !CPrincipal.ocupaHorario(a)) continue;
                boolean traslapa = !(hFin <= a.getHoraInicio() || hIni >= a.getHoraFin());
                if (!traslapa) continue;

                if (a.getClaveLab().equalsIgnoreCase(lab.getClave())) {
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
            String motivo = txtMotivo.getText() == null ? "" : txtMotivo.getText().trim();

            Conexion_Access con = new Conexion_Access("", "ApartadosLabFIT.accdb", "", "");
            BaseDatos bd = new BaseDatos(con.getConexion());
            boolean ok = bd.insertar("Apartados", "Folio, ClaveLab, IdMaestro, NombreMaestro, NombreLab, Fecha, HoraInicio, HoraFin, Materia, Grupo, Alumnos, Estado, Motivo, Anotacion",
                    new String[]{folio, lab.getClave(), String.valueOf(docente.getId()), docente.getNombre(), lab.getNombre(), fecha.toString(),
                            String.valueOf(hIni), String.valueOf(hFin), materia, grupo, String.valueOf(alum), "Confirmado", motivo, ""});
            con.cerrarConexion();

            if (!ok) {
                Util.mostrarMensaje(lblMensaje, "Error al registrar el apartado en la base de datos.", false);
                return;
            }

            Apartado nodo = new Apartado(folio, lab.getClave(), docente.getId(), docente.getNombre(), lab.getNombre(),
                    fecha.toString(), hIni, hFin, materia, grupo, alum, "Confirmado", motivo, "");
            CIndicadores.listaapartados.agregar(nodo);

            limpiar();
            mostrarLab();
            Util.mostrarMensaje(lblMensaje, "Apartado " + folio + " registrado con éxito.", true);
        }

        @FXML
        private void limpiar() {
            txtMateria.clear();
            txtGrupo.clear();
            txtAlumnos.clear();
            txtMotivo.clear();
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
            colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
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
                Conexion_Access con = new Conexion_Access("", "ApartadosLabFIT.accdb", "", "");
                BaseDatos bd = new BaseDatos(con.getConexion());
                boolean ok = bd.modificarSeguro("Apartados", "Estado", "Cancelado", "Folio", a.getFolio());
                con.cerrarConexion();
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
            Conexion_Access con = new Conexion_Access("", "ApartadosLabFIT.accdb", "", "");
            BaseDatos bd = new BaseDatos(con.getConexion());
            boolean ok = bd.modificarSeguro("Apartados", "Estado", "No asistió", "Folio", a.getFolio());
            con.cerrarConexion();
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
            Conexion_Access con = new Conexion_Access("", "ApartadosLabFIT.accdb", "", "");
            BaseDatos bd = new BaseDatos(con.getConexion());
            boolean ok = bd.modificarSeguro("Apartados", "Anotacion", anotacion, "Folio", a.getFolio());
            con.cerrarConexion();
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
                if (CPrincipal.edificioActual == null || l.getPrefijoEdificio().equalsIgnoreCase(CPrincipal.edificioActual.getPrefijo())) {
                    labs.add(l);
                }
            }

            for (int i = 0; i < labs.size(); i++) {
                Laboratorio lab = labs.get(i);
                Label nom = celda(lab.getNombre(), "celda-lab");
                nom.setAlignment(Pos.CENTER_LEFT);
                cuadricula.add(nom, 0, i + 1);

                boolean mant = "Mantenimiento".equalsIgnoreCase(lab.getEstado());
                for (int h = 7; h < 21; h++) {
                    final int hora = h;
                    Apartado oc = null;
                    for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
                        if (a.getClaveLab().equalsIgnoreCase(lab.getClave()) && dia.toString().equals(a.getFecha()) && CPrincipal.ocupaHorario(a)) {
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
        @FXML private TableColumn<Laboratorio, String> colId, colNombre, colUbicacion, colCapacidad, colEquipos, colResponsable, colEstado;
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
            colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
            Util.columnaChip(colEstado, Laboratorio::getEstado);

            for (Edificio e : CIndicadores.listaedificios.obtenerTodos()) {
                cmbEdificio.getItems().add(e.getPrefijo());
            }
            cmbPlanta.getItems().addAll("Planta Baja", "Planta Alta");
            cmbEstado.getItems().addAll("Disponible", "Mantenimiento");

            ObservableList<Laboratorio> labsEd = FXCollections.observableArrayList();
            for (Laboratorio l : CIndicadores.listalaboratorios.obtenerTodos()) {
                if (CPrincipal.edificioActual == null || l.getPrefijoEdificio().equalsIgnoreCase(CPrincipal.edificioActual.getPrefijo())) {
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

        @FXML
        private void guardarLaboratorio() {
            String nom = txtNombre.getText().trim();
            Integer cap = Util.entero(txtCapacidad.getText());
            Integer eq = Util.entero(txtEquipos.getText());
            String resp = txtResponsable.getText().trim();
            String prefijoEd = cmbEdificio.getValue();

            if (nom.isEmpty() || cap == null || eq == null || resp.isEmpty() || prefijoEd == null) {
                Util.mostrarMensaje(lblMensaje, "Completa todos los campos obligatorios.", false);
                return;
            }
            if (cap <= 0 || eq < 0) {
                Util.mostrarMensaje(lblMensaje, "La capacidad debe ser mayor a 0 y los equipos 0 o más.", false);
                return;
            }

            if (sel != null) {
                String planta = cmbPlanta.getValue();
                String software = txtSoftware.getText().trim();
                String caracteristicas = txtCaracteristicas.getText().trim();
                String estado = cmbEstado.getValue();

                Conexion_Access con = new Conexion_Access("", "ApartadosLabFIT.accdb", "", "");
                BaseDatos bd = new BaseDatos(con.getConexion());
                boolean ok = bd.modificarVarios(
                        "Laboratorios",
                        new String[]{"Nombre", "Planta", "Capacidad", "Equipos", "Responsable", "Software", "Caracteristicas", "Estado"},
                        new String[]{nom, planta, String.valueOf(cap), String.valueOf(eq), resp, software, caracteristicas, estado},
                        "Clave",
                        sel.getClave()
                );
                con.cerrarConexion();

                if (!ok) {
                    Util.mostrarMensaje(lblMensaje, "Error al guardar los cambios en la base de datos.", false);
                    return;
                }

                sel.setNombre(nom);
                sel.setPlanta(planta);
                sel.setCapacidad(cap);
                sel.setEquipos(eq);
                sel.setResponsable(resp);
                sel.setSoftware(software);
                sel.setCaracteristicas(caracteristicas);
                sel.setEstado(estado);

                tabla.refresh();
                Util.mostrarMensaje(lblMensaje, "Cambios guardados.", true);
            } else {
                String clv = txtClave.getText().trim().isEmpty() ? siguienteClaveLab() : txtClave.getText().trim();
                if (existeClaveLab(clv)) {
                    Util.mostrarMensaje(lblMensaje, "Ya existe un laboratorio con la clave «" + clv + "».", false);
                    return;
                }

                String planta = cmbPlanta.getValue();
                String software = txtSoftware.getText().trim();
                String caracteristicas = txtCaracteristicas.getText().trim();

                Conexion_Access con = new Conexion_Access("", "ApartadosLabFIT.accdb", "", "");
                BaseDatos bd = new BaseDatos(con.getConexion());
                boolean ok = bd.insertar("Laboratorios", "Clave, PrefijoEdificio, Nombre, Planta, Capacidad, Equipos, Responsable, Software, Caracteristicas, Estado, Motivo, Reapertura",
                        new String[]{clv, prefijoEd, nom, planta, String.valueOf(cap), String.valueOf(eq), resp, software, caracteristicas, "Disponible", "", ""});
                con.cerrarConexion();

                if (!ok) {
                    Util.mostrarMensaje(lblMensaje, "Error al registrar el laboratorio en la base de datos.", false);
                    return;
                }

                Laboratorio nodo = new Laboratorio(clv, prefijoEd, nom, planta, cap, eq, resp,
                        software, caracteristicas, "Disponible", "", "");
                CIndicadores.listalaboratorios.agregar(nodo);

                if (CPrincipal.edificioActual == null || prefijoEd.equalsIgnoreCase(CPrincipal.edificioActual.getPrefijo())) {
                    tabla.getItems().add(nodo);
                }

                prepararNuevo();
                Util.mostrarMensaje(lblMensaje, "Laboratorio agregado.", true);
            }
        }

        @FXML
        private void eliminarLaboratorio() {
            if (sel == null) return;
            for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
                if (a.getClaveLab().equalsIgnoreCase(sel.getClave()) && CPrincipal.ocupaHorario(a)) {
                    Util.mensaje(Alert.AlertType.WARNING, "Aviso", "No se puede eliminar: tiene apartados activos.");
                    return;
                }
            }
            if (Util.confirmar("Eliminar", "¿Eliminar «" + sel.getNombre() + "»?", "Se borrarán sus datos.")) {
                Conexion_Access con = new Conexion_Access("", "ApartadosLabFIT.accdb", "", "");
                BaseDatos bd = new BaseDatos(con.getConexion());
                bd.asegurarTablaNotas();
                boolean ok = bd.eliminar("Laboratorios", "Clave", sel.getClave());
                if (ok) {
                    bd.eliminar("NotasLaboratorio", "ClaveLab", sel.getClave());
                }
                con.cerrarConexion();

                if (!ok) {
                    Util.mostrarMensaje(lblMensaje, "Error al eliminar el laboratorio en la base de datos.", false);
                    return;
                }

                CIndicadores.listalaboratorios.eliminar(sel);
                tabla.getItems().remove(sel);

                prepararNuevo();
                Util.mostrarMensaje(lblMensaje, "Laboratorio eliminado.", true);
            }
        }

        private void aplicarEstado(String nuevoEstado, String motivo, String reapertura) {
            Conexion_Access con = new Conexion_Access("", "ApartadosLabFIT.accdb", "", "");
            BaseDatos bd = new BaseDatos(con.getConexion());
            boolean ok = bd.modificarVarios(
                    "Laboratorios",
                    new String[]{"Estado", "Motivo", "Reapertura"},
                    new String[]{nuevoEstado, motivo, reapertura},
                    "Clave",
                    sel.getClave()
            );
            con.cerrarConexion();

            if (!ok) {
                Util.mostrarMensaje(lblMensajeEstado, "Error al guardar el estado en la base de datos.", false);
                return;
            }

            sel.setEstado(nuevoEstado);
            sel.setMotivo(motivo);
            sel.setReapertura(reapertura);
            cmbEstado.setValue(nuevoEstado);
            txtMotivo.setText(motivo);
            dpReapertura.setValue(Util.parsearFecha(reapertura));
            tabla.refresh();
            Util.mostrarMensaje(lblMensajeEstado, "Estado guardado: " + nuevoEstado, true);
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

            Conexion_Access con = new Conexion_Access("", "ApartadosLabFIT.accdb", "", "");
            BaseDatos bd = new BaseDatos(con.getConexion());
            boolean ok = bd.asegurarTablaNotas() && bd.insertar("NotasLaboratorio", "ClaveLab, Texto", new String[]{sel.getClave(), texto});
            con.cerrarConexion();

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
            if (editando != null) {
                Conexion_Access con = new Conexion_Access("", "ApartadosLabFIT.accdb", "", "");
                BaseDatos bd = new BaseDatos(con.getConexion());
                boolean ok = bd.modificarVarios(
                        "Maestros",
                        new String[]{"Nombre", "Correo", "Departamento"},
                        new String[]{nom, correo, depto},
                        "Id",
                        editando.getId()
                );
                con.cerrarConexion();

                if (!ok) {
                    Util.mostrarMensaje(lblMensaje, "Error al guardar los cambios en la base de datos.", false);
                    return;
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
                int nextId = maxId + 1;

                Conexion_Access con = new Conexion_Access("", "ApartadosLabFIT.accdb", "", "");
                BaseDatos bd = new BaseDatos(con.getConexion());
                boolean ok = bd.insertar("Maestros", "Id, Nombre, Correo, Departamento",
                        new String[]{String.valueOf(nextId), nom, correo, depto});
                con.cerrarConexion();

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
                if (a.getIdMaestro() == m.getId() && CPrincipal.ocupaHorario(a)) {
                    Util.mensaje(Alert.AlertType.WARNING, "Aviso", "No se puede eliminar: tiene apartados activos.");
                    return;
                }
            }
            if (Util.confirmar("Eliminar", "¿Eliminar a " + m.getNombre() + "?", "Ya no se podrá seleccionar.")) {
                Conexion_Access con = new Conexion_Access("", "ApartadosLabFIT.accdb", "", "");
                BaseDatos bd = new BaseDatos(con.getConexion());
                boolean ok = bd.eliminar("Maestros", "Id", String.valueOf(m.getId()));
                con.cerrarConexion();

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
        @FXML private TableColumn<FilaReporte, String> colLab, colApartados, colHoras, colAlumnos, colNoAsistio, colCancelados;
        @FXML private BarChart<String, Number> grafica;

        private final ObservableList<FilaReporte> filas = FXCollections.observableArrayList();

        @FXML
        private void initialize() {
            dpDesde.setValue(LocalDate.now().minusDays(30));
            dpHasta.setValue(LocalDate.now().plusDays(30));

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
            generar();
        }

        @FXML
        private void generar() {
            LocalDate d = dpDesde.getValue(), h = dpHasta.getValue();
            if (d == null || h == null || d.isAfter(h)) {
                Util.mostrarMensaje(lblMensaje, "Fechas incorrectas.", false);
                return;
            }
            filas.clear();

            for (Laboratorio l : CIndicadores.listalaboratorios.obtenerTodos()) {
                if (CPrincipal.edificioActual != null && !l.getPrefijoEdificio().equalsIgnoreCase(CPrincipal.edificioActual.getPrefijo())) {
                    continue;
                }
                FilaReporte r = new FilaReporte(l.getNombre());
                for (Apartado a : CIndicadores.listaapartados.obtenerTodos()) {
                    if (a.getClaveLab().equalsIgnoreCase(l.getClave())) {
                        LocalDate f = Util.parsearFecha(a.getFecha());
                        if (f != null && !f.isBefore(d) && !f.isAfter(h)) {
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
            lblSubtitulo.setText("Reporte: " + d + " al " + h);
            grafica.getData().clear();

            XYChart.Series<String, Number> s = new XYChart.Series<>();
            filas.forEach(f -> s.getData().add(new XYChart.Data<>(f.getNombre(), f.getHoras())));
            grafica.getData().add(s);
        }

        @FXML
        private void exportar() {
            if (filas.isEmpty()) return;
            FileChooser fc = new FileChooser();
            fc.setTitle("Exportar TXT");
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
