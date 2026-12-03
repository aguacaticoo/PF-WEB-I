package edu.nova.academic.repository;

import edu.nova.academic.model.Calificacion;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

@Repository
public class CalificacionRepository {

    private final JdbcTemplate jdbcTemplate;

    public CalificacionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Calificacion> rowMapper = (rs, rowNum) -> {
        Calificacion calificacion = new Calificacion();
        calificacion.setIdCalificacion((Integer) rs.getObject("id_calificacion"));
        calificacion.setIdDetalle(rs.getInt("id_detalle"));
        calificacion.setIdEvaluacion(rs.getInt("id_evaluacion"));
        calificacion.setNotaObtenida(rs.getBigDecimal("nota_obtenida"));
        Timestamp fecha = rs.getTimestamp("fecha_registro");
        calificacion.setFechaRegistro(fecha != null ? fecha.toLocalDateTime() : null);
        calificacion.setObservaciones(rs.getString("observaciones"));
        calificacion.setNombreEvaluacion(rs.getString("nombre_evaluacion"));
        calificacion.setNotaMaxima(rs.getBigDecimal("nota_maxima"));
        calificacion.setPonderacion(rs.getBigDecimal("ponderacion"));
        return calificacion;
    };

    public List<Calificacion> listarPorDetalle(Integer idDetalle) {
        return jdbcTemplate.query("CALL sp_listar_calificaciones_detalle(?)", rowMapper, idDetalle);
    }

    public List<Calificacion> listarPorEvaluacion(Integer idEvaluacion) {
        return jdbcTemplate.query("CALL sp_listar_calificaciones_evaluacion(?)", rowMapper, idEvaluacion);
    }

    public List<Map<String, Object>> listarEstudiantesPorSeccion(Integer idSeccion) {
        return jdbcTemplate.queryForList("CALL sp_listar_estudiantes_seccion(?)", idSeccion);
    }

    public void registrar(Calificacion calificacion) {
        jdbcTemplate.update("CALL sp_registrar_calificacion(?, ?, ?)", calificacion.getIdDetalle(), calificacion.getIdEvaluacion(), calificacion.getNotaObtenida());
    }

    public void actualizar(Calificacion calificacion) {
        jdbcTemplate.update("CALL sp_actualizar_calificacion(?, ?, ?)", calificacion.getIdCalificacion(), calificacion.getNotaObtenida(), calificacion.getObservaciones());
    }
public void eliminar(Integer idCalificacion) {
    jdbcTemplate.execute(
        "{CALL sp_eliminar_calificacion(?)}",
        (java.sql.CallableStatement cs) -> {
            cs.setInt(1, idCalificacion);
            cs.execute();
            return null;
        }
    );
}
}
