
package edu.nova.teacher.repository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import edu.nova.teacher.model.AsignacionDocente;

@Repository
public class AsignacionDocenteRepository {

    private final JdbcTemplate jdbcTemplate;

    public AsignacionDocenteRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // MAPEAR ASIGNACION
    private AsignacionDocente mapearAsignacion(ResultSet rs)
            throws SQLException {

        AsignacionDocente asignacion = new AsignacionDocente();

        asignacion.setIdAsignacion(rs.getInt("id_asignacion"));
        asignacion.setIdSeccion(rs.getInt("id_seccion"));
        asignacion.setIdDocente(rs.getInt("id_docente"));

        Date fecha = rs.getDate("fecha_asignacion");

        asignacion.setFechaAsignacion(
            fecha != null ? fecha.toLocalDate() : null
        );

        asignacion.setEstado(rs.getString("estado"));

        return asignacion;
    }

    // LISTAR ASIGNACIONES
    public List<AsignacionDocente> listar() {
        return jdbcTemplate.query(
            "CALL sp_listar_asignaciones_docentes()",
            (rs, rowNum) -> mapearAsignacion(rs)
        );
    }

    // CREAR ASIGNACION
    public void crear(AsignacionDocente asignacion) {

        Date fecha = asignacion.getFechaAsignacion() != null
            ? Date.valueOf(asignacion.getFechaAsignacion())
            : null;

        jdbcTemplate.update(
            "CALL sp_crear_asignacion_docente(?, ?, ?)",
            asignacion.getIdSeccion(),
            asignacion.getIdDocente(),
            fecha
        );
    }

    // BUSCAR ASIGNACION POR ID
    public AsignacionDocente buscar(Integer id) {
        List<AsignacionDocente> resultados = jdbcTemplate.query(
            "CALL sp_buscar_asignacion_docente(?)",
            (rs, rowNum) -> mapearAsignacion(rs),
            id
        );

        return resultados.isEmpty() ? null : resultados.get(0);
    }

    // ACTUALIZAR ASIGNACION
    public void actualizar(AsignacionDocente asignacion) {

        Date fecha = asignacion.getFechaAsignacion() != null
            ? Date.valueOf(asignacion.getFechaAsignacion())
            : null;

        jdbcTemplate.update(
            "CALL sp_actualizar_asignacion_docente(?, ?, ?, ?)",
            asignacion.getIdAsignacion(),
            asignacion.getIdSeccion(),
            asignacion.getIdDocente(),
            fecha
        );
    }

    // ACTUALIZAR ESTADO
    public void actualizarEstado(Integer id, String estado) {
        jdbcTemplate.update(
            "CALL sp_actualizar_estado_asignacion(?, ?)",
            id,
            estado
        );
    }
}
