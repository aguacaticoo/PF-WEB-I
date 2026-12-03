
package edu.nova.academic.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class AsignacionDocenteRepository {

    private final JdbcTemplate jdbcTemplate;

    public AsignacionDocenteRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> listarSeccionesPorDocente(
        Integer idDocente
    ) {
        return jdbcTemplate.queryForList(
            "CALL sp_listar_secciones_docente(?)",
            idDocente
        );
    }
}
