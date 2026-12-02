package application.modelo;

import java.sql.*;
import java.util.ArrayList;
import java.util.function.Supplier;
import java.util.regex.Pattern;

public class BaseDatos {
    private static final Pattern IDENTIFICADOR_SEGURO = Pattern.compile("^[A-Za-z_][A-Za-z0-9_]*$");
    private static final Pattern CAMPOS_SEGUROS = Pattern.compile("^(\\*|[A-Za-z_][A-Za-z0-9_]*(\\s*,\\s*[A-Za-z_][A-Za-z0-9_]*)*)$");

    private final Connection conexion;

    public BaseDatos(Connection conexion) {
        this.conexion = conexion;
    }

    public boolean estaConectada() {
        try {
            return conexion != null && !conexion.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    private static boolean validarIdentificador(String id) {
        return id != null && IDENTIFICADOR_SEGURO.matcher(id.trim()).matches();
    }

    private static boolean validarCampos(String campos) {
        return campos != null && CAMPOS_SEGUROS.matcher(campos.trim()).matches();
    }

    public boolean ejecutarEnTransaccion(Supplier<Boolean> accion) {
        if (!estaConectada() || accion == null) return false;
        boolean autoCommitOriginal = true;
        try {
            autoCommitOriginal = conexion.getAutoCommit();
            conexion.setAutoCommit(false);
            boolean ok = Boolean.TRUE.equals(accion.get());
            if (ok) {
                conexion.commit();
            } else {
                conexion.rollback();
            }
            return ok;
        } catch (Exception e) {
            try {
                conexion.rollback();
            } catch (SQLException rollbackErr) {
                System.err.println("❌ Error en rollback: " + rollbackErr.getMessage());
            }
            System.err.println("❌ Error en transacción: " + e.getMessage());
            return false;
        } finally {
            try {
                conexion.setAutoCommit(autoCommitOriginal);
            } catch (SQLException ignored) {
            }
        }
    }

    public ArrayList<String[]> consultarTodos(String tabla) {
        return consultar(tabla, "*");
    }

    public ArrayList<String[]> consultar(String tabla, String campos) {
        ArrayList<String[]> resultados = new ArrayList<>();
        if (!estaConectada() || !validarIdentificador(tabla)) return resultados;
        String cols = (campos == null || campos.trim().isEmpty()) ? "*" : campos.trim();
        if (!validarCampos(cols)) return resultados;

        String sql = "SELECT " + cols + " FROM " + tabla.trim();
        try (PreparedStatement stmt = conexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            ResultSetMetaData rsmd = rs.getMetaData();
            int numColumnas = rsmd.getColumnCount();
            while (rs.next()) {
                String[] fila = new String[numColumnas];
                for (int i = 1; i <= numColumnas; i++) {
                    fila[i - 1] = rs.getString(i);
                }
                resultados.add(fila);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al consultar registros: " + e.getMessage());
        }
        return resultados;
    }

    public ArrayList<String[]> consultarPorCampo(String tabla, String campos, String campoWhere, Object parametro) {
        ArrayList<String[]> resultados = new ArrayList<>();
        if (!estaConectada() || !validarIdentificador(tabla) || !validarIdentificador(campoWhere)) return resultados;
        String cols = (campos == null || campos.trim().isEmpty()) ? "*" : campos.trim();
        if (!validarCampos(cols)) return resultados;

        String sql = "SELECT " + cols + " FROM " + tabla.trim() + " WHERE " + campoWhere.trim() + " = ?";
        try (PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setObject(1, parametro);
            try (ResultSet rs = stmt.executeQuery()) {
                ResultSetMetaData rsmd = rs.getMetaData();
                int numColumnas = rsmd.getColumnCount();
                while (rs.next()) {
                    String[] fila = new String[numColumnas];
                    for (int i = 1; i <= numColumnas; i++) {
                        fila[i - 1] = rs.getString(i);
                    }
                    resultados.add(fila);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al consultar registros con parámetro: " + e.getMessage());
        }
        return resultados;
    }

    public boolean existe(String tabla, String campoWhere, Object valorWhere) {
        if (!estaConectada() || !validarIdentificador(tabla) || !validarIdentificador(campoWhere)) return false;
        String sql = "SELECT 1 FROM " + tabla.trim() + " WHERE " + campoWhere.trim() + " = ?";
        try (PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setObject(1, valorWhere);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al verificar existencia: " + e.getMessage());
            return false;
        }
    }

    public boolean insertar(String tabla, String campos, Object[] valores) {
        if (!estaConectada() || !validarIdentificador(tabla) || !validarCampos(campos)
                || valores == null || valores.length == 0) {
            return false;
        }
        String sql = "INSERT INTO " + tabla.trim() + " (" + campos.trim() + ") VALUES (" + "?,".repeat(valores.length - 1) + "?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) {
                ps.setObject(i + 1, valores[i]);
            }
            int filas = ps.executeUpdate();
            if (filas > 0) {
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.err.println("❌ Error al insertar registro: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(String tabla, String campo, Object valor) {
        if (!estaConectada() || !validarIdentificador(tabla) || !validarIdentificador(campo)) return false;
        String sql = "DELETE FROM " + tabla.trim() + " WHERE " + campo.trim() + " = ?";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setObject(1, valor);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar registros: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarSiExisten(String tabla, String campo, Object valor) {
        if (!estaConectada() || !validarIdentificador(tabla) || !validarIdentificador(campo)) return false;
        String sql = "DELETE FROM " + tabla.trim() + " WHERE " + campo.trim() + " = ?";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setObject(1, valor);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar registros asociados: " + e.getMessage());
            return false;
        }
    }

    public boolean modificarSeguro(String tabla, String campoActualizar, Object nuevoValor, String campoWhere, Object valorWhere) {
        if (!estaConectada() || !validarIdentificador(tabla)
                || !validarIdentificador(campoActualizar) || !validarIdentificador(campoWhere)) {
            return false;
        }
        String sql = "UPDATE " + tabla.trim() + " SET " + campoActualizar.trim() + " = ? WHERE " + campoWhere.trim() + " = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setObject(1, nuevoValor);
            ps.setObject(2, valorWhere);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar registros: " + e.getMessage());
            return false;
        }
    }

    public boolean modificarSeguroSiExisten(String tabla, String campoActualizar, Object nuevoValor, String campoWhere, Object valorWhere) {
        if (!estaConectada() || !validarIdentificador(tabla)
                || !validarIdentificador(campoActualizar) || !validarIdentificador(campoWhere)) {
            return false;
        }
        String sql = "UPDATE " + tabla.trim() + " SET " + campoActualizar.trim() + " = ? WHERE " + campoWhere.trim() + " = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setObject(1, nuevoValor);
            ps.setObject(2, valorWhere);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar registros asociados: " + e.getMessage());
            return false;
        }
    }

    public boolean modificarVarios(String tabla, String[] campos, Object[] valores, String campoWhere, Object valorWhere) {
        if (!estaConectada() || !validarIdentificador(tabla) || !validarIdentificador(campoWhere)
                || campos == null || valores == null || campos.length == 0 || campos.length != valores.length) {
            return false;
        }
        StringBuilder set = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (!validarIdentificador(campos[i])) return false;
            if (i > 0) set.append(", ");
            set.append(campos[i].trim()).append(" = ?");
        }
        String sql = "UPDATE " + tabla.trim() + " SET " + set + " WHERE " + campoWhere.trim() + " = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) {
                ps.setObject(i + 1, valores[i]);
            }
            ps.setObject(valores.length + 1, valorWhere);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar registros: " + e.getMessage());
            return false;
        }
    }

    public boolean asegurarTablaNotas() {
        if (!estaConectada()) return false;
        try {
            DatabaseMetaData md = conexion.getMetaData();
            try (ResultSet rs = md.getTables(null, null, "NotasLaboratorio", new String[]{"TABLE"})) {
                if (rs.next()) return true;
            }
            try (Statement st = conexion.createStatement()) {
                st.executeUpdate("CREATE TABLE NotasLaboratorio (ClaveLab VARCHAR(50), Texto VARCHAR(255))");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al verificar/crear tabla NotasLaboratorio: " + e.getMessage());
            return false;
        }
    }
}
