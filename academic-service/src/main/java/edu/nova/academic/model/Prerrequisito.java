
package edu.nova.academic.model;

public class Prerrequisito {

    private Integer idAsignatura;
    private Integer idAsignaturaRequerida;

    public Prerrequisito() {
    }

    public Integer getIdAsignatura() {
        return idAsignatura;
    }

    public void setIdAsignatura(Integer idAsignatura) {
        this.idAsignatura = idAsignatura;
    }

    public Integer getIdAsignaturaRequerida() {
        return idAsignaturaRequerida;
    }

    public void setIdAsignaturaRequerida(Integer idAsignaturaRequerida) {
        this.idAsignaturaRequerida = idAsignaturaRequerida;
    }
}
