package application;

import java.util.ArrayList;

import application.controller.CPrincipal;
import application.controller.CVista;
import application.Librerias.ListCrud;
import application.Librerias.Util;
import application.modelo.Apartado;
import application.modelo.BaseDatos;
import application.modelo.Conexion_Access;
import application.modelo.Edificio;
import application.modelo.Laboratorio;
import application.modelo.Maestro;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class CIndicadores extends Application {

    public static ListCrud<Edificio> listaedificios = new ListCrud<>();
    public static ListCrud<Laboratorio> listalaboratorios = new ListCrud<>();
    public static ListCrud<Maestro> listamaestros = new ListCrud<>();
    public static ListCrud<Apartado> listaapartados = new ListCrud<>();

    private static Stage primaryStage;
    private static boolean bdConectada = false;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        stage.setTitle("Apartado de Laboratorios - Facultad de Ingeniería Tampico, UAT");
        mostrarEdificios();
        if (!bdConectada) {
            String detalle = Conexion_Access.getUltimoErrorCompartido();
            Util.mensaje(Alert.AlertType.WARNING, "Base de datos no conectada",
                    "No se pudo conectar con ApartadosLabFIT.accdb.\n"
                            + "Los cambios no se guardarán hasta que la base de datos esté disponible."
                            + (detalle != null && !detalle.isEmpty() ? "\n\nDetalle: " + detalle : ""));
        }
    }

    @Override
    public void stop() {
        Conexion_Access.cerrarConexionCompartida();
    }

    public static void mostrarPrincipal() {
        try {
            boolean maximizada = primaryStage.isMaximized();
            FXMLLoader loader = new FXMLLoader(CIndicadores.class.getResource("/application/vista/PantallaPrincipal.fxml"));
            Parent root = loader.load();

            CVista vista = loader.getController();
            CPrincipal controlador = new CPrincipal(vista, listaedificios, listalaboratorios, listamaestros, listaapartados);

            Scene scene = new Scene(root, 1280, 720);
            scene.getStylesheets().add(CIndicadores.class.getResource("/application/vista/estilos.css").toExternalForm());
            controlador.instalarAtajos(scene);
            primaryStage.setScene(scene);
            primaryStage.setMaximized(maximizada || !primaryStage.isShowing());
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void mostrarEdificios() {
        try {
            boolean maximizada = primaryStage.isMaximized();
            FXMLLoader loader = new FXMLLoader(CIndicadores.class.getResource("/application/vista/Edificios.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 1000, 600);
            scene.getStylesheets().add(CIndicadores.class.getResource("/application/vista/estilos.css").toExternalForm());
            primaryStage.setScene(scene);
            primaryStage.setMaximized(maximizada || !primaryStage.isShowing());
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void cargadedatos() {
        listaedificios = new ListCrud<>();
        listalaboratorios = new ListCrud<>();
        listamaestros = new ListCrud<>();
        listaapartados = new ListCrud<>();

        BaseDatos bd = Conexion_Access.obtenerBaseDatos();
        bdConectada = bd.estaConectada();
        if (bdConectada) {
            bd.asegurarTablaNotas();
        }

        ArrayList<String[]> datosEdificios = bd.consultarTodos("Edificios");
        ArrayList<String[]> datosLabs = bd.consultarTodos("Laboratorios");
        ArrayList<String[]> datosMaestros = bd.consultarTodos("Maestros");
        ArrayList<String[]> datosApartados = bd.consultarTodos("Apartados");
        ArrayList<String[]> datosNotas = bd.consultarTodos("NotasLaboratorio");

        for (String[] d : datosEdificios) {
            try {
                if (d.length < 2) continue;
                String prefijo = Util.textoSeguro(d[0]);
                String nombre = Util.textoSeguro(d[1]);
                if (prefijo.isEmpty()) continue;
                listaedificios.agregar(new Edificio(prefijo, nombre));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        for (String[] d : datosLabs) {
            try {
                if (d.length < 12) continue;
                String clave = Util.textoSeguro(d[0]);
                if (clave.isEmpty()) continue;
                String estado = Util.textoSeguro(d[9]);
                if (estado.isEmpty()) estado = "Disponible";
                Laboratorio nodo = new Laboratorio(
                        clave,
                        Util.textoSeguro(d[1]),
                        Util.textoSeguro(d[2]),
                        Util.textoSeguro(d[3]),
                        Math.max(1, Util.parseIntSeguro(d[4], 1)),
                        Math.max(0, Util.parseIntSeguro(d[5], 0)),
                        Util.textoSeguro(d[6]),
                        Util.textoSeguro(d[7]),
                        Util.textoSeguro(d[8]),
                        estado,
                        Util.textoSeguro(d[10]),
                        Util.textoSeguro(d[11]));
                listalaboratorios.agregar(nodo);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        for (String[] d : datosNotas) {
            try {
                if (d.length >= 2 && d[0] != null && d[1] != null) {
                    String claveLab = Util.textoSeguro(d[0]);
                    for (Laboratorio l : listalaboratorios.obtenerTodos()) {
                        if (l.getClave().equalsIgnoreCase(claveLab)) {
                            l.agregarNota(d[1]);
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        for (String[] d : datosMaestros) {
            try {
                if (d.length < 4) continue;
                Integer id = Util.entero(d[0]);
                if (id == null) continue;
                Maestro nodo = new Maestro(
                        id,
                        Util.textoSeguro(d[1]),
                        Util.textoSeguro(d[2]),
                        Util.textoSeguro(d[3]));
                listamaestros.agregar(nodo);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        for (String[] d : datosApartados) {
            try {
                if (d.length < 14) continue;
                String folio = Util.textoSeguro(d[0]);
                if (folio.isEmpty()) continue;
                String estado = Util.textoSeguro(d[11]);
                if (estado.isEmpty()) estado = "Confirmado";
                Apartado nodo = new Apartado(
                        folio,
                        Util.textoSeguro(d[1]),
                        Util.parseIntSeguro(d[2], 0),
                        Util.textoSeguro(d[3]),
                        Util.textoSeguro(d[4]),
                        Util.textoSeguro(d[5]),
                        Util.parseIntSeguro(d[6], 7),
                        Util.parseIntSeguro(d[7], 8),
                        Util.textoSeguro(d[8]),
                        Util.textoSeguro(d[9]),
                        Math.max(1, Util.parseIntSeguro(d[10], 1)),
                        estado,
                        Util.textoSeguro(d[12]),
                        Util.textoSeguro(d[13]));
                listaapartados.agregar(nodo);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (bdConectada && listaedificios.cantidad() == 0 && listalaboratorios.cantidad() == 0) {
            Edificio e1 = new Edificio("ED1", "Edificio de Cómputo");
            Edificio e2 = new Edificio("ED2", "Edificio de Mecatrónica");
            listaedificios.agregar(e1);
            listaedificios.agregar(e2);

            Laboratorio l1 = new Laboratorio("L101", "ED1", "Laboratorio de Redes", "Planta Baja", 30, 30, "Ing. Carlos Pérez", "Cisco Packet Tracer", "Proyector y clima", "Disponible", "", "");
            Laboratorio l2 = new Laboratorio("L102", "ED1", "Laboratorio de Desarrollo Web", "Planta Alta", 25, 25, "Mtra. Ana García", "Eclipse, VSCode, NodeJS", "30 computadoras Core i7", "Disponible", "", "");
            Laboratorio l3 = new Laboratorio("L201", "ED2", "Laboratorio de Robótica", "Planta Baja", 20, 10, "Dr. Roberto Silva", "MATLAB, Arduino IDE", "Brazos robóticos", "Disponible", "", "");
            listalaboratorios.agregar(l1);
            listalaboratorios.agregar(l2);
            listalaboratorios.agregar(l3);

            Maestro m1 = new Maestro(1, "Dr. Omar", "omar@uat.edu.mx", "Sistemas");
            Maestro m2 = new Maestro(2, "Mtro. Javier Ruiz", "jruiz@uat.edu.mx", "Ciencias Básicas");
            listamaestros.agregar(m1);
            listamaestros.agregar(m2);

            Apartado a1 = new Apartado("AP-0001", "L101", 1, "Dr. Omar", "Laboratorio de Redes", "2026-11-25", 8, 10, "Redes Avanzadas", "8A", 25, "Confirmado", "", "Apartado regular");
            listaapartados.agregar(a1);

            bd.ejecutarEnTransaccion(() -> {
                for (Edificio ed : listaedificios.obtenerTodos()) {
                    if (!bd.insertar("Edificios", "Prefijo, Nombre", new Object[]{ed.getPrefijo(), ed.getNombre()})) return false;
                }
                for (Laboratorio lab : listalaboratorios.obtenerTodos()) {
                    if (!bd.insertar("Laboratorios",
                            "Clave, PrefijoEdificio, Nombre, Planta, Capacidad, Equipos, Responsable, Software, Caracteristicas, Estado, Motivo, Reapertura",
                            new Object[]{lab.getClave(), lab.getPrefijoEdificio(), lab.getNombre(), lab.getPlanta(),
                                    lab.getCapacidad(), lab.getEquipos(), lab.getResponsable(),
                                    lab.getSoftware(), lab.getCaracteristicas(), lab.getEstado(), lab.getMotivo(), lab.getReapertura()})) return false;
                }
                for (Maestro m : listamaestros.obtenerTodos()) {
                    if (!bd.insertar("Maestros", "Id, Nombre, Correo, Departamento",
                            new Object[]{m.getId(), m.getNombre(), m.getCorreo(), m.getDepartamento()})) return false;
                }
                for (Apartado ap : listaapartados.obtenerTodos()) {
                    if (!bd.insertar("Apartados",
                            "Folio, ClaveLab, IdMaestro, NombreMaestro, NombreLab, Fecha, HoraInicio, HoraFin, Materia, Grupo, Alumnos, Estado, Motivo, Anotacion",
                            new Object[]{ap.getFolio(), ap.getClaveLab(), ap.getIdMaestro(), ap.getNombreMaestro(),
                                    ap.getNombreLab(), ap.getFecha(), ap.getHoraInicio(), ap.getHoraFin(),
                                    ap.getMateria(), ap.getGrupo(), ap.getAlumnos(), ap.getEstado(), ap.getMotivo(), ap.getAnotacion()})) return false;
                }
                return true;
            });
        }

        CPrincipal.sincronizarEstados();
    }
}
