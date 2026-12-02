package application.modelo;

import java.sql.*;
import java.util.ArrayList;

public class BaseDatos {
    private Connection conexion;

    public BaseDatos(Connection conexion) {
        this.conexion = conexion;
    }

    public ArrayList<String[]> consultar(String tabla, String campos, String condicion) {
        ArrayList<String[]> resultados = new ArrayList<>();
        if (conexion == null) return resultados;
        String sql = (campos == null || campos.equals("*")) ? "SELECT * FROM " + tabla : "SELECT " + campos + " FROM " + tabla;
        if (condicion != null && !condicion.isEmpty()) {
            sql += " WHERE " + condicion;
        }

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

    public ArrayList<String[]> consultar(String tabla, String campos, String condicion, Object parametro) {
        ArrayList<String[]> resultados = new ArrayList<>();
        if (conexion == null) return resultados;
        String sql = (campos == null || campos.equals("*")) ? "SELECT * FROM " + tabla : "SELECT " + campos + " FROM " + tabla;
        if (condicion != null && !condicion.isEmpty()) {
            sql += " WHERE " + condicion;
        }

        try (PreparedStatement stmt = conexion.prepareStatement(sql)) {
            if (parametro != null) {
                stmt.setObject(1, parametro);
            }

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

    public boolean existe(String tabla, String condicion) {
        boolean enc = false;
        if (conexion == null) return false;
        String sql = "SELECT 1 FROM " + tabla + " WHERE " + condicion;

        try (PreparedStatement stmt = conexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            enc = rs.next();
        } catch (SQLException e) {
            System.err.println("❌ Error al verificar existencia: " + e.getMessage());
        }
        return enc;
    }

    public boolean insertar(String tabla, String campos, String[] valores) {
        if (conexion == null) return false;
        String sql = "INSERT INTO " + tabla + " (" + campos + ") VALUES (" + "?,".repeat(valores.length - 1) + "?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) {
                ps.setString(i + 1, valores[i]);
            }
            ps.executeUpdate();
            System.out.println("✅ Registro insertado correctamente.");
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Error al insertar registro: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(String tabla, String campo, String valor) {
        if (conexion == null) return false;
        String sql = "DELETE FROM " + tabla + " WHERE " + campo + " = ?";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, valor);
            int resultado = pstmt.executeUpdate();
            System.out.println(resultado > 0 ? "✅ Registros eliminados correctamente." : "⚠️ No se encontraron registros para eliminar.");
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar registros: " + e.getMessage());
            return false;
        }
    }

    public boolean modificar(String tabla, String campoActualizar, String nuevoValor, String condicion) {
        if (conexion == null) return false;
        String sql = "UPDATE " + tabla + " SET " + campoActualizar + " = ? WHERE " + condicion;
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, nuevoValor);
            ps.executeUpdate();
            System.out.println("✅ Registro(s) actualizado(s) correctamente.");
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar registros: " + e.getMessage());
            return false;
        }
    }

    public boolean modificarSeguro(String tabla, String campoActualizar, String nuevoValor, String campoWhere, Object valorWhere) {
        if (conexion == null) return false;
        String sql = "UPDATE " + tabla + " SET " + campoActualizar + " = ? WHERE " + campoWhere + " = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, nuevoValor);
            ps.setObject(2, valorWhere);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar registros: " + e.getMessage());
            return false;
        }
    }

    public boolean modificarVarios(String tabla, String[] campos, String[] valores, String campoWhere, Object valorWhere) {
        if (conexion == null || campos == null || valores == null || campos.length == 0 || campos.length != valores.length) {
            return false;
        }
        StringBuilder set = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) set.append(", ");
            set.append(campos[i]).append(" = ?");
        }
        String sql = "UPDATE " + tabla + " SET " + set + " WHERE " + campoWhere + " = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) {
                ps.setString(i + 1, valores[i]);
            }
            ps.setObject(valores.length + 1, valorWhere);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar registros: " + e.getMessage());
            return false;
        }
    }

    public boolean asegurarTablaNotas() {
        if (conexion == null) return false;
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
