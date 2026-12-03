
package edu.nova.academic.repository;

import edu.nova.academic.model.EstudianteSeccionDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class EstudianteSeccionRepository {

    private final JdbcTemplate jdbcTemplate;

    public EstudianteSeccionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<EstudianteSeccionDTO> rowMapper =
        (rs, rowNum) -> {
            EstudianteSeccionDTO estudiante = new EstudianteSeccionDTO();

            estudiante.setIdDetalle(rs.getInt("id_detalle"));
            estudiante.setIdEstudiante(rs.getInt("id_estudiante"));
            estudiante.setMatricula(rs.getString("matricula"));
            estudiante.setNombres(rs.getString("nombres"));
            estudiante.setApellidos(rs.getString("apellidos"));
            estudiante.setCorreo(rs.getString("correo"));

            return estudiante;
        };

    public List<EstudianteSeccionDTO> listarPorSeccion(
        Integer idSeccion
    ) {
        return jdbcTemplate.query(
            "CALL sp_listar_estudiantes_seccion(?)",
            rowMapper,
            idSeccion
        );
    }
}
