
package edu.nova.academic.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import edu.nova.academic.model.Prerrequisito;

import java.util.List;

@Repository
public class PrerrequisitoRepository {

    private final JdbcTemplate jdbcTemplate;

    public PrerrequisitoRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Prerrequisito> rowMapper = (rs, rowNum) -> {
        Prerrequisito prerrequisito = new Prerrequisito();

        prerrequisito.setIdAsignatura(
                rs.getInt("id_asignatura"));

        prerrequisito.setIdAsignaturaRequerida(
                rs.getInt("id_asignatura_requerida"));

        return prerrequisito;
    };

    public List<Prerrequisito> listar() {
        return jdbcTemplate.query(
                "CALL sp_listar_prerrequisitos()",
                rowMapper
        );
    }

    public void agregar(Prerrequisito prerrequisito) {
        jdbcTemplate.update(
                "CALL sp_agregar_prerrequisito(?, ?)",
                prerrequisito.getIdAsignatura(),
                prerrequisito.getIdAsignaturaRequerida()
        );
    }

    public void eliminar(Integer idAsignatura,
                         Integer idAsignaturaRequerida) {

        jdbcTemplate.update(
                "CALL sp_eliminar_prerrequisito(?, ?)",
                idAsignatura,
                idAsignaturaRequerida
        );
    }
}
