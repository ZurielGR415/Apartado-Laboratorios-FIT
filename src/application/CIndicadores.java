package application;

import java.util.ArrayList;

import application.controller.CPrincipal;
import application.controller.CVista;
import application.Librerias.ListCrud;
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
import javafx.stage.Stage;

public class CIndicadores extends Application {

    public static ListCrud<Edificio> listaedificios = new ListCrud<>();
    public static ListCrud<Laboratorio> listalaboratorios = new ListCrud<>();
    public static ListCrud<Maestro> listamaestros = new ListCrud<>();
    public static ListCrud<Apartado> listaapartados = new ListCrud<>();

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        stage.setTitle("Apartado de Laboratorios - Facultad de Ingeniería Tampico, UAT");
        mostrarPrincipal();
    }

    public static void mostrarPrincipal() {
        try {
            FXMLLoader loader = new FXMLLoader(CIndicadores.class.getResource("/application/vista/PantallaPrincipal.fxml"));
            Parent root = loader.load();

            CVista vista = loader.getController();
            System.out.println("son " + listaedificios.cantidad());
            CPrincipal controlador = new CPrincipal(vista, listaedificios, listalaboratorios, listamaestros, listaapartados);

            Scene scene = new Scene(root, 1280, 720);
            scene.getStylesheets().add(CIndicadores.class.getResource("/application/vista/estilos.css").toExternalForm());
            primaryStage.setScene(scene);
            primaryStage.setMaximized(true);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void mostrarEdificios() {
        try {
            FXMLLoader loader = new FXMLLoader(CIndicadores.class.getResource("/application/vista/Edificios.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 1000, 600);
            scene.getStylesheets().add(CIndicadores.class.getResource("/application/vista/estilos.css").toExternalForm());
            primaryStage.setScene(scene);
            primaryStage.setMaximized(true);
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

        Conexion_Access conexion = new Conexion_Access("", "ApartadosLabFIT.accdb", "", "");
        BaseDatos bd = new BaseDatos(conexion.getConexion());
        bd.asegurarTablaNotas();

        ArrayList<String[]> datosEdificios = bd.consultar("Edificios", "*", "");
        ArrayList<String[]> datosLabs = bd.consultar("Laboratorios", "*", "");
        ArrayList<String[]> datosMaestros = bd.consultar("Maestros", "*", "");
        ArrayList<String[]> datosApartados = bd.consultar("Apartados", "*", "");
        ArrayList<String[]> datosNotas = bd.consultar("NotasLaboratorio", "*", "");

        conexion.cerrarConexion();

        try {
            for (String[] d : datosEdificios) {
                Edificio nodo = new Edificio(d[0], d[1]);
                try {
                    listaedificios.agregar(nodo);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            for (String[] d : datosLabs) {
                Laboratorio nodo = new Laboratorio(d[0], d[1], d[2], d[3], Integer.parseInt(d[4]), Integer.parseInt(d[5]),
                        d[6], d[7], d[8], d[9], d[10], d[11]);
                try {
                    listalaboratorios.agregar(nodo);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            for (String[] d : datosNotas) {
                if (d.length >= 2 && d[0] != null && d[1] != null) {
                    for (Laboratorio l : listalaboratorios.obtenerTodos()) {
                        if (l.getClave().equalsIgnoreCase(d[0])) {
                            l.agregarNota(d[1]);
                            break;
                        }
                    }
                }
            }
            for (String[] d : datosMaestros) {
                Maestro nodo = new Maestro(Integer.parseInt(d[0]), d[1], d[2], d[3]);
                try {
                    listamaestros.agregar(nodo);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            for (String[] d : datosApartados) {
                Apartado nodo = new Apartado(d[0], d[1], Integer.parseInt(d[2]), d[3], d[4], d[5],
                        Integer.parseInt(d[6]), Integer.parseInt(d[7]), d[8], d[9], Integer.parseInt(d[10]), d[11], d[12], d[13]);
                try {
                    listaapartados.agregar(nodo);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (listaedificios.cantidad() == 0) {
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
        }
    }

    public static void main(String[] args) {
        cargadedatos();
        launch(args);
    }
}
