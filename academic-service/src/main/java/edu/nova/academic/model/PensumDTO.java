
package edu.nova.academic.model;

import java.util.List;

public class PensumDTO {

    private Integer idPlan;
    private Integer idCarrera;
    private String version;
    private String nombreCarrera;
    private String tituloOtorgado;
    private Integer duracionCuatrimestres;
    private Integer totalAsignaturas;
    private Integer totalCreditos;
    private List<CuatrimestrePensumDTO> cuatrimestres;

    public Integer getIdPlan() { return idPlan; }
    public void setIdPlan(Integer idPlan) { this.idPlan = idPlan; }

    public Integer getIdCarrera() { return idCarrera; }
    public void setIdCarrera(Integer idCarrera) { this.idCarrera = idCarrera; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public String getNombreCarrera() { return nombreCarrera; }
    public void setNombreCarrera(String nombreCarrera) { this.nombreCarrera = nombreCarrera; }

    public String getTituloOtorgado() { return tituloOtorgado; }
    public void setTituloOtorgado(String tituloCarrera) { this.tituloOtorgado = tituloCarrera; }

    public Integer getDuracionCuatrimestres() { return duracionCuatrimestres; }
    public void setDuracionCuatrimestres(Integer duracionCuatrimestres) {
        this.duracionCuatrimestres = duracionCuatrimestres;
    }

    public Integer getTotalAsignaturas() { return totalAsignaturas; }
    public void setTotalAsignaturas(Integer totalAsignaturas) { this.totalAsignaturas = totalAsignaturas; }

    public Integer getTotalCreditos() { return totalCreditos; }
    public void setTotalCreditos(Integer totalCreditos) { this.totalCreditos = totalCreditos; }

    public List<CuatrimestrePensumDTO> getCuatrimestres() { return cuatrimestres; }
    public void setCuatrimestres(List<CuatrimestrePensumDTO> cuatrimestres) {
        this.cuatrimestres = cuatrimestres;
    }
}
