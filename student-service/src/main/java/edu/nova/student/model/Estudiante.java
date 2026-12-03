
package edu.nova.student.model;

import java.time.LocalDate;

public class Estudiante {

    private Integer idEstudiante;
    private Integer idSolicitud;
    private Integer idCarrera;
    private Integer idRecintoPrincipal;
    private String matricula;
    private LocalDate fechaIngreso;
    private String estado;

    public Estudiante() {
    }

    public Integer getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(Integer idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public Integer getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(Integer idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public Integer getIdCarrera() {
        return idCarrera;
    }

    public void setIdCarrera(Integer idCarrera) {
        this.idCarrera = idCarrera;
    }

    public Integer getIdRecintoPrincipal() {
        return idRecintoPrincipal;
    }

    public void setIdRecintoPrincipal(Integer idRecintoPrincipal) {
        this.idRecintoPrincipal = idRecintoPrincipal;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
