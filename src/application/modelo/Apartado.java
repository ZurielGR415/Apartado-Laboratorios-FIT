package application.modelo;

import java.util.Objects;

public class Apartado {
    private String folio;
    private String claveLab;
    private int idMaestro;
    private String nombreMaestro;
    private String nombreLab;
    private String fecha;
    private int horaInicio;
    private int horaFin;
    private String materia;
    private String grupo;
    private int alumnos;
    private String estado;
    private String motivo;
    private String anotacion;

    public Apartado(String folio, String claveLab, int idMaestro, String nombreMaestro, String nombreLab, String fecha,
            int horaInicio, int horaFin, String materia, String grupo, int alumnos, String estado, String motivo,
            String anotacion) {
        super();
        this.folio = folio;
        this.claveLab = claveLab;
        this.idMaestro = idMaestro;
        this.nombreMaestro = nombreMaestro;
        this.nombreLab = nombreLab;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.materia = materia;
        this.grupo = grupo;
        this.alumnos = alumnos;
        this.estado = estado;
        this.motivo = motivo;
        this.anotacion = anotacion;
    }

    public String getFolio() { return folio; }
    public void setFolio(String folio) { this.folio = folio; }
    public String getClaveLab() { return claveLab; }
    public void setClaveLab(String claveLab) { this.claveLab = claveLab; }
    public int getIdMaestro() { return idMaestro; }
    public void setIdMaestro(int idMaestro) { this.idMaestro = idMaestro; }
    public String getNombreMaestro() { return nombreMaestro; }
    public void setNombreMaestro(String nombreMaestro) { this.nombreMaestro = nombreMaestro; }
    public String getNombreLab() { return nombreLab; }
    public void setNombreLab(String nombreLab) { this.nombreLab = nombreLab; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public int getHoraInicio() { return horaInicio; }
    public void setHoraInicio(int horaInicio) { this.horaInicio = horaInicio; }
    public int getHoraFin() { return horaFin; }
    public void setHoraFin(int horaFin) { this.horaFin = horaFin; }
    public String getMateria() { return materia; }
    public void setMateria(String materia) { this.materia = materia; }
    public String getGrupo() { return grupo; }
    public void setGrupo(String grupo) { this.grupo = grupo; }
    public int getAlumnos() { return alumnos; }
    public void setAlumnos(int alumnos) { this.alumnos = alumnos; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public String getAnotacion() { return anotacion; }
    public void setAnotacion(String anotacion) { this.anotacion = anotacion; }

    public String getHorario() {
        return String.format("%02d:00 - %02d:00", horaInicio, horaFin);
    }

    @Override
    public String toString() {
        return this.getFolio();
    }

    @Override
    public int hashCode() {
        return Objects.hash(folio);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Apartado other = (Apartado) obj;
        return Objects.equals(folio, other.folio);
    }
}
