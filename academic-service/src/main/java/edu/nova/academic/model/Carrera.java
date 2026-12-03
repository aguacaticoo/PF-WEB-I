
package edu.nova.academic.model;

public class Carrera {

    private Integer idCarrera;
    private Integer idEscuela;
    private String codigo;
    private String nombre;
    private String tituloOtorgado;
    private Integer duracionCuatrimestres;
    private String estado;

    public Carrera() {
    }

    public Integer getIdCarrera() {
        return idCarrera;
    }

    public void setIdCarrera(Integer idCarrera) {
        this.idCarrera = idCarrera;
    }

    public Integer getIdEscuela() {
        return idEscuela;
    }

    public void setIdEscuela(Integer idEscuela) {
        this.idEscuela = idEscuela;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTituloOtorgado() {
        return tituloOtorgado;
    }

    public void setTituloOtorgado(String tituloOtorgado) {
        this.tituloOtorgado = tituloOtorgado;
    }

    public Integer getDuracionCuatrimestres() {
        return duracionCuatrimestres;
    }

    public void setDuracionCuatrimestres(Integer duracionCuatrimestres) {
        this.duracionCuatrimestres = duracionCuatrimestres;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
