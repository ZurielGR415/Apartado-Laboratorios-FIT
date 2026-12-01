package application.modelo;

import java.util.Objects;

public class Edificio {
    private String prefijo;
    private String nombre;

    public Edificio(String prefijo, String nombre) {
        super();
        this.prefijo = prefijo;
        this.nombre = nombre;
    }

    public String getPrefijo() {
        return prefijo;
    }

    public void setPrefijo(String prefijo) {
        this.prefijo = prefijo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return this.getNombre();
    }

    @Override
    public int hashCode() {
        return Objects.hash(prefijo);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Edificio other = (Edificio) obj;
        return Objects.equals(prefijo, other.prefijo);
    }
}
