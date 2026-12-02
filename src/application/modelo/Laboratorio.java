package application.modelo;

import java.util.Objects;

public class Laboratorio {
    private String clave;
    private String prefijoEdificio;
    private String nombre;
    private String planta;
    private int capacidad;
    private int equipos;
    private String responsable;
    private String software;
    private String caracteristicas;
    private String estado;
    private String motivo;
    private String reapertura;
    private java.util.List<String> notas = new java.util.ArrayList<>();

    public Laboratorio(String clave, String prefijoEdificio, String nombre, String planta, int capacidad, int equipos,
            String responsable, String software, String caracteristicas, String estado, String motivo, String reapertura) {
        super();
        this.clave = clave;
        this.prefijoEdificio = prefijoEdificio;
        this.nombre = nombre;
        this.planta = planta;
        this.capacidad = capacidad;
        this.equipos = equipos;
        this.responsable = responsable;
        this.software = software;
        this.caracteristicas = caracteristicas;
        this.estado = estado;
        this.motivo = motivo;
        this.reapertura = reapertura;
    }

    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getPrefijoEdificio() { return prefijoEdificio; }
    public void setPrefijoEdificio(String prefijoEdificio) { this.prefijoEdificio = prefijoEdificio; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getPlanta() { return planta; }
    public void setPlanta(String planta) { this.planta = planta; }
    public int getCapacidad() { return capacidad; }
    public void setCapacidad(int capacidad) { this.capacidad = capacidad; }
    public int getEquipos() { return equipos; }
    public void setEquipos(int equipos) { this.equipos = equipos; }
    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }
    public String getSoftware() { return software; }
    public void setSoftware(String software) { this.software = software; }
    public String getCaracteristicas() { return caracteristicas; }
    public void setCaracteristicas(String caracteristicas) { this.caracteristicas = caracteristicas; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public String getReapertura() { return reapertura; }
    public void setReapertura(String reapertura) { this.reapertura = reapertura; }

    public java.util.List<String> getNotas() { return notas; }
    public void agregarNota(String nota) { if (nota != null && !nota.trim().isEmpty()) notas.add(nota.trim()); }

    public String getUbicacion() {
        return prefijoEdificio + " - " + planta;
    }

    @Override
    public String toString() {
        return this.getNombre();
    }

    @Override
    public int hashCode() {
        return Objects.hash(clave);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Laboratorio other = (Laboratorio) obj;
        return Objects.equals(clave, other.clave);
    }
}
