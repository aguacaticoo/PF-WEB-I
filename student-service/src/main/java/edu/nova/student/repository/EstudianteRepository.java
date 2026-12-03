
package edu.nova.student.repository;

import edu.nova.student.model.Estudiante;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class EstudianteRepository {

    private final JdbcTemplate jdbcTemplate;

    public EstudianteRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Listar todos los estudiantes
    public List<Estudiante> listarEstudiantes() {

        String sql = "CALL sp_listar_estudiantes()";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Estudiante estudiante = new Estudiante();

            estudiante.setIdEstudiante(rs.getInt("id_estudiante"));
            estudiante.setIdSolicitud(rs.getInt("id_solicitud"));
            estudiante.setIdCarrera(rs.getInt("id_carrera"));
            estudiante.setIdRecintoPrincipal(
                rs.getInt("id_recinto_principal")
            );
            estudiante.setMatricula(rs.getString("matricula"));

            if (rs.getDate("fecha_ingreso") != null) {
                estudiante.setFechaIngreso(
                    rs.getDate("fecha_ingreso").toLocalDate()
                );
            }

            estudiante.setEstado(rs.getString("estado"));

            return estudiante;
        });
    }


public void crearEstudiante(
        Integer idSolicitud,
        String matricula,
        java.time.LocalDate fechaIngreso) {

    String sql = "CALL sp_crear_estudiante(?, ?, ?)";

    jdbcTemplate.update(
        sql,
        idSolicitud,
        matricula,
        java.sql.Date.valueOf(fechaIngreso)
    );
}

public Estudiante buscarEstudiante(Integer idEstudiante) {

    String sql = "CALL sp_buscar_estudiante(?)";

    List<Estudiante> resultados = jdbcTemplate.query(
        sql,
        (rs, rowNum) -> {
            Estudiante estudiante = new Estudiante();

            estudiante.setIdEstudiante(rs.getInt("id_estudiante"));
            estudiante.setIdSolicitud(rs.getInt("id_solicitud"));
            estudiante.setIdCarrera(rs.getInt("id_carrera"));
            estudiante.setIdRecintoPrincipal(
                rs.getInt("id_recinto_principal")
            );
            estudiante.setMatricula(rs.getString("matricula"));

            if (rs.getDate("fecha_ingreso") != null) {
                estudiante.setFechaIngreso(
                    rs.getDate("fecha_ingreso").toLocalDate()
                );
            }

            estudiante.setEstado(rs.getString("estado"));

            return estudiante;
        },
        idEstudiante
    );

    return resultados.isEmpty() ? null : resultados.get(0);
}



// ACTUALIZAR ESTADO DEL ESTUDIANTE
public void actualizarEstado(Integer idEstudiante, String estado) {

    String sql = "CALL sp_actualizar_estado_estudiante(?, ?)";

    jdbcTemplate.update(sql, idEstudiante, estado);
}


// RETIRAR ESTUDIANTE (BAJA LÓGICA)
public void retirarEstudiante(Integer idEstudiante) {

    String sql = "CALL sp_retirar_estudiante(?)";

    jdbcTemplate.update(sql, idEstudiante);
}

}

