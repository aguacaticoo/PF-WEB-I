
package edu.nova.academic.model;

import java.util.List;

public class CuatrimestrePensumDTO {

    private Integer numero;
    private List<AsignaturaPensumDTO> asignaturas;

    public Integer getNumero() { return numero; }
    public void setNumero(Integer numero) { this.numero = numero; }

    public List<AsignaturaPensumDTO> getAsignaturas() { return asignaturas; }
    public void setAsignaturas(List<AsignaturaPensumDTO> asignaturas) {
        this.asignaturas = asignaturas;
    }
}
