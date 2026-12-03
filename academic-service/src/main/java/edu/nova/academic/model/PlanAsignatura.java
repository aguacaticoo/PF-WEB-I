
package edu.nova.academic.model;

public class PlanAsignatura {

    private Integer idPlan;
    private Integer idAsignatura;
    private Integer cuatrimestreSugerido;
    private Boolean obligatoria;

    public PlanAsignatura() {
    }

    public Integer getIdPlan() {
        return idPlan;
    }

    public void setIdPlan(Integer idPlan) {
        this.idPlan = idPlan;
    }

    public Integer getIdAsignatura() {
        return idAsignatura;
    }

    public void setIdAsignatura(Integer idAsignatura) {
        this.idAsignatura = idAsignatura;
    }

    public Integer getCuatrimestreSugerido() {
        return cuatrimestreSugerido;
    }

    public void setCuatrimestreSugerido(Integer cuatrimestreSugerido) {
        this.cuatrimestreSugerido = cuatrimestreSugerido;
    }

    public Boolean getObligatoria() {
        return obligatoria;
    }

    public void setObligatoria(Boolean obligatoria) {
        this.obligatoria = obligatoria;
    }
}
