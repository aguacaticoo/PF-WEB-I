
package edu.nova.academic.model;

import java.util.List;

public class AsignaturaPensumDTO {

    private Integer idAsignatura;
    private String codigo;
    private String nombre;
    private Integer creditos;
    private Boolean obligatoria;
    private List<PrerrequisitoDTO> prerrequisitos;

    public Integer getIdAsignatura() { return idAsignatura; }
    public void setIdAsignatura(Integer idAsignatura) { this.idAsignatura = idAsignatura; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Integer getCreditos() { return creditos; }
    public void setCreditos(Integer creditos) { this.creditos = creditos; }

    public Boolean getObligatoria() { return obligatoria; }
    public void setObligatoria(Boolean obligatoria) { this.obligatoria = obligatoria; }

    public List<PrerrequisitoDTO> getPrerrequisitos() { return prerrequisitos; }
    public void setPrerrequisitos(List<PrerrequisitoDTO> prerrequisitos) {
        this.prerrequisitos = prerrequisitos;
    }
}
