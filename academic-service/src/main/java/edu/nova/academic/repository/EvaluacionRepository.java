
package edu.nova.academic.repository;

import edu.nova.academic.model.Evaluacion;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;

@Repository
public class EvaluacionRepository {

    private final JdbcTemplate jdbcTemplate;

    public EvaluacionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Evaluacion> rowMapper = (rs, rowNum) -> {
        Evaluacion evaluacion = new Evaluacion();

        evaluacion.setIdEvaluacion(rs.getInt("id_evaluacion"));
        evaluacion.setIdSeccion(rs.getInt("id_seccion"));
        evaluacion.setNombre(rs.getString("nombre"));
        evaluacion.setDescripcion(rs.getString("descripcion"));
        evaluacion.setPonderacion(rs.getBigDecimal("ponderacion"));
        evaluacion.setNotaMaxima(rs.getBigDecimal("nota_maxima"));

        Date fecha = rs.getDate("fecha_evaluacion");
        evaluacion.setFechaEvaluacion(
            fecha != null ? fecha.toLocalDate() : null
        );

        return evaluacion;
    };

    public List<Evaluacion> listarPorSeccion(Integer idSeccion) {
        return jdbcTemplate.query(
            "CALL sp_listar_evaluaciones_seccion(?)",
            rowMapper,
            idSeccion
        );
    }

    public void crear(Evaluacion evaluacion) {
        jdbcTemplate.update(
            "CALL sp_crear_evaluacion(?, ?, ?, ?, ?, ?)",
            evaluacion.getIdSeccion(),
            evaluacion.getNombre(),
            evaluacion.getDescripcion(),
            evaluacion.getPonderacion(),
            evaluacion.getNotaMaxima(),
            evaluacion.getFechaEvaluacion()
        );
    }
}
