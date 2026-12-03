
package edu.nova.academic.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import edu.nova.academic.model.PlanAsignatura;

import java.util.List;

@Repository
public class PlanAsignaturaRepository {

    private final JdbcTemplate jdbcTemplate;

    public PlanAsignaturaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<PlanAsignatura> rowMapper = (rs, rowNum) -> {
        PlanAsignatura pa = new PlanAsignatura();

        pa.setIdPlan(rs.getInt("id_plan"));
        pa.setIdAsignatura(rs.getInt("id_asignatura"));
        pa.setCuatrimestreSugerido(
                rs.getInt("cuatrimestre_sugerido"));
        pa.setObligatoria(rs.getBoolean("obligatoria"));

        return pa;
    };

    public List<PlanAsignatura> listar() {
        return jdbcTemplate.query(
                "CALL sp_listar_plan_asignaturas()",
                rowMapper
        );
    }

    public void agregar(PlanAsignatura pa) {
        jdbcTemplate.update(
                "CALL sp_agregar_asignatura_plan(?, ?, ?, ?)",
                pa.getIdPlan(),
                pa.getIdAsignatura(),
                pa.getCuatrimestreSugerido(),
                pa.getObligatoria()
        );
    }

    public void eliminar(Integer idPlan, Integer idAsignatura) {
        jdbcTemplate.update(
                "CALL sp_eliminar_asignatura_plan(?, ?)",
                idPlan,
                idAsignatura
        );
    }
}
