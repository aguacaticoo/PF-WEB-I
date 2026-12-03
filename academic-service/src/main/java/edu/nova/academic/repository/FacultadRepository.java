
package edu.nova.academic.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import edu.nova.academic.model.Facultad;

@Repository
public class FacultadRepository {

    private final JdbcTemplate jdbcTemplate;

    public FacultadRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // LISTAR FACULTADES
    public List<Facultad> listarFacultades() {

        return jdbcTemplate.query(
            "CALL sp_listar_facultades()",
            (rs, rowNum) -> {
                Facultad facultad = new Facultad();

                facultad.setIdFacultad(rs.getInt("id_facultad"));
                facultad.setNombre(rs.getString("nombre"));
                facultad.setDescripcion(rs.getString("descripcion"));
                facultad.setEstado(rs.getString("estado"));

                return facultad;
            }
        );
    }

    // REGISTRAR FACULTAD
    public void crearFacultad(Facultad facultad) {

        jdbcTemplate.update(
            "CALL sp_crear_facultad(?, ?)",
            facultad.getNombre(),
            facultad.getDescripcion()
        );
    }

    // BUSCAR FACULTAD POR ID
    public Facultad buscarFacultad(Integer idFacultad) {

        List<Facultad> resultados = jdbcTemplate.query(
            "CALL sp_buscar_facultad(?)",
            (rs, rowNum) -> {
                Facultad facultad = new Facultad();

                facultad.setIdFacultad(rs.getInt("id_facultad"));
                facultad.setNombre(rs.getString("nombre"));
                facultad.setDescripcion(rs.getString("descripcion"));
                facultad.setEstado(rs.getString("estado"));

                return facultad;
            },
            idFacultad
        );

        return resultados.isEmpty() ? null : resultados.get(0);
    }

public void actualizarFacultad(Facultad facultad) {

    jdbcTemplate.update(
        "CALL sp_actualizar_facultad(?, ?, ?)",
        facultad.getIdFacultad(),
        facultad.getNombre(),
        facultad.getDescripcion()
    );
}
public void actualizarEstado(Integer idFacultad, String estado) {
    jdbcTemplate.update(
        "CALL sp_actualizar_estado_facultad(?, ?)",
        idFacultad,
        estado
    );
}


}

