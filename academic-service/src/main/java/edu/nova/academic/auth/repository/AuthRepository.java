
package edu.nova.academic.auth.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class AuthRepository {

    private final JdbcTemplate jdbcTemplate;

    public AuthRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

   
public Map<String, Object> buscarUsuario(String usuario) {

    String sql = """
        SELECT
            u.id_usuario,
            u.nombre_usuario,
            u.correo,
            u.contrasena_hash,
            u.estado,
            u.id_estudiante,
            u.id_docente,
            e.id_carrera,
            r.nombre AS rol,
            GROUP_CONCAT(DISTINCT p.nombre) AS permisos
        FROM usuario u
        INNER JOIN usuario_rol ur
            ON u.id_usuario = ur.id_usuario
        INNER JOIN rol r
            ON ur.id_rol = r.id_rol
        LEFT JOIN rol_permiso rp
            ON r.id_rol = rp.id_rol
        LEFT JOIN permiso p
            ON rp.id_permiso = p.id_permiso
        LEFT JOIN estudiante e
            ON u.id_estudiante = e.id_estudiante
        WHERE u.nombre_usuario = ?
           OR u.correo = ?
        GROUP BY
            u.id_usuario,
            u.nombre_usuario,
            u.correo,
            u.contrasena_hash,
            u.estado,
            u.id_estudiante,
            u.id_docente,
            e.id_carrera,
            r.nombre
        """;

    List<Map<String, Object>> resultados =
        jdbcTemplate.queryForList(sql, usuario, usuario);

    if (resultados.isEmpty()) {
        return null;
    }

    return resultados.get(0);
}

public List<Map<String, Object>> buscarInscripcionesActivas(
        Integer idEstudiante
) {

    String sql = """
        SELECT
            d.id_detalle AS idDetalle,
            d.id_seccion AS idSeccion
        FROM estudiante e
        INNER JOIN inscripcion i
            ON i.id_estudiante = e.id_estudiante
        INNER JOIN detalle_inscripcion d
            ON d.id_inscripcion = i.id_inscripcion
        WHERE e.id_estudiante = ?
          AND e.estado = 'Activo'
          AND i.estado = 'Activa'
          AND d.estado = 'Inscrita'
        ORDER BY d.id_detalle
        """;

    return jdbcTemplate.queryForList(sql, idEstudiante);
}

}
