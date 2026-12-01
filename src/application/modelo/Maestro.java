package application.modelo;

import java.util.Objects;

public class Maestro {
    private int id;
    private String nombre;
    private String correo;
    private String departamento;

    public Maestro(int id, String nombre, String correo, String departamento) {
        super();
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.departamento = departamento;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }

    @Override
    public String toString() {
        return this.getNombre();
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Maestro other = (Maestro) obj;
        return this.id == other.id;
    }
}
