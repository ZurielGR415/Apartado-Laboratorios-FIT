package application.modelo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public abstract class ConexionBD {
    private Connection conexion;
    private String url;
    private String usuario;
    private String password;
    private String ultimoError;

    public ConexionBD(String servidor, String baseDatos, String usuario, String password) {
        this.usuario = usuario;
        this.password = password;
        this.url = construirURL(servidor, baseDatos);
        conectar();
    }

    protected abstract String construirURL(String servidor, String baseDatos);

    private void conectar() {
        try {
            conexion = DriverManager.getConnection(url, usuario, password);
            ultimoError = null;
            System.out.println("✅ Conexión establecida correctamente con " + url);
        } catch (SQLException e) {
            ultimoError = e.getMessage();
            System.err.println("❌ Error al conectar a la BD: " + e.getMessage());
        }
    }

    public Connection getConexion() {
        try {
            if (conexion != null && conexion.isClosed()) {
                conexion = null;
            }
        } catch (SQLException e) {
            conexion = null;
        }
        return conexion;
    }

    public String getUltimoError() {
        return ultimoError;
    }

    public String getUrl() {
        return url;
    }

    public void cerrarConexion() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                System.out.println("✅ Conexión cerrada correctamente.");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al cerrar la conexión: " + e.getMessage());
        }
    }
}
