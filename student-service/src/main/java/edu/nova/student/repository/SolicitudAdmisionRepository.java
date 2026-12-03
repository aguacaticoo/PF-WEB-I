
package edu.nova.student.repository;

import edu.nova.student.model.SolicitudAdmision;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SolicitudAdmisionRepository {

    private final JdbcTemplate jdbcTemplate;

    public SolicitudAdmisionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<SolicitudAdmision> listarSolicitudes() {
        String sql = "CALL sp_listar_solicitudes_admision()";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            SolicitudAdmision solicitud = new SolicitudAdmision();

            solicitud.setIdSolicitud(rs.getInt("id_solicitud"));
            solicitud.setIdSolicitante(rs.getInt("id_solicitante"));
            solicitud.setIdCarrera(rs.getInt("id_carrera"));
            solicitud.setIdRecinto(rs.getInt("id_recinto"));

            if (rs.getDate("fecha_solicitud") != null) {
                solicitud.setFechaSolicitud(
                    rs.getDate("fecha_solicitud").toLocalDate()
                );
            }

            solicitud.setEstado(rs.getString("estado"));
            solicitud.setObservaciones(rs.getString("observaciones"));

            return solicitud;
        });
    }

    public SolicitudAdmision buscarSolicitud(Integer idSolicitud) {
        String sql = """
            SELECT id_solicitud, id_solicitante, id_carrera,
                   id_recinto, fecha_solicitud, estado, observaciones
            FROM Solicitud_Admision
            WHERE id_solicitud = ?
            """;

        List<SolicitudAdmision> resultados = jdbcTemplate.query(
            sql,
            (rs, rowNum) -> {
                SolicitudAdmision solicitud = new SolicitudAdmision();

                solicitud.setIdSolicitud(rs.getInt("id_solicitud"));
                solicitud.setIdSolicitante(rs.getInt("id_solicitante"));
                solicitud.setIdCarrera(rs.getInt("id_carrera"));
                solicitud.setIdRecinto(rs.getInt("id_recinto"));

                if (rs.getDate("fecha_solicitud") != null) {
                    solicitud.setFechaSolicitud(
                        rs.getDate("fecha_solicitud").toLocalDate()
                    );
                }

                solicitud.setEstado(rs.getString("estado"));
                solicitud.setObservaciones(rs.getString("observaciones"));

                return solicitud;
            },
            idSolicitud
        );

        return resultados.isEmpty() ? null : resultados.get(0);
    }


public void actualizarEstado(
        Integer idSolicitud,
        String estado,
        String observaciones) {

    jdbcTemplate.update(
        "CALL sp_actualizar_estado_solicitud(?, ?, ?)",
        idSolicitud,
        estado,
        observaciones
    );
}

}
