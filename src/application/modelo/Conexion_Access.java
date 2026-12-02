package application.modelo;

import java.io.File;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;

public class Conexion_Access extends ConexionBD {

    public static final String ARCHIVO_POR_DEFECTO = "ApartadosLabFIT.accdb";
    private static Conexion_Access instanciaCompartida;

    public Conexion_Access(String servidor, String baseDatos, String usuario, String password) {
        super(servidor, resolverRuta(baseDatos), usuario, password);
    }

    @Override
    protected String construirURL(String servidor, String baseDatos) {
        return "jdbc:ucanaccess://" + baseDatos;
    }

    public static synchronized BaseDatos obtenerBaseDatos() {
        if (instanciaCompartida == null || instanciaCompartida.getConexion() == null) {
            instanciaCompartida = new Conexion_Access("", ARCHIVO_POR_DEFECTO, "", "");
        }
        return new BaseDatos(instanciaCompartida.getConexion());
    }

    public static synchronized Connection obtenerConexionCompartida() {
        if (instanciaCompartida == null || instanciaCompartida.getConexion() == null) {
            instanciaCompartida = new Conexion_Access("", ARCHIVO_POR_DEFECTO, "", "");
        }
        return instanciaCompartida.getConexion();
    }

    public static synchronized String getUltimoErrorCompartido() {
        return instanciaCompartida == null ? null : instanciaCompartida.getUltimoError();
    }

    public static synchronized void cerrarConexionCompartida() {
        if (instanciaCompartida != null) {
            instanciaCompartida.cerrarConexion();
            instanciaCompartida = null;
        }
    }

    public static String resolverRuta(String baseDatos) {
        String prop = System.getProperty("apartadoslab.bd");
        if (prop != null && !prop.trim().isEmpty()) {
            Path pProp = Paths.get(prop.trim());
            if (Files.exists(pProp)) {
                return pProp.toAbsolutePath().toString();
            }
        }

        String nombre = (baseDatos == null || baseDatos.trim().isEmpty()) ? ARCHIVO_POR_DEFECTO : baseDatos.trim();
        Path directa = Paths.get(nombre);
        if (Files.exists(directa)) {
            return directa.toAbsolutePath().toString();
        }

        try {
            Path codigo = Paths.get(Conexion_Access.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            Path dir = Files.isDirectory(codigo) ? codigo : codigo.getParent();
            for (int i = 0; i < 4 && dir != null; i++) {
                Path candidata = dir.resolve(new File(nombre).getName());
                if (Files.exists(candidata)) {
                    return candidata.toAbsolutePath().toString();
                }
                dir = dir.getParent();
            }
        } catch (URISyntaxException | SecurityException ignored) {
        }

        return directa.toAbsolutePath().toString();
    }
}
