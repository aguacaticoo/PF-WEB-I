
package edu.nova.schedule.repository;

import edu.nova.schedule.model.Horario;
import edu.nova.schedule.model.HorarioDetalle;
import edu.nova.schedule.model.EstudianteSeccion;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Time;
import java.util.List;

@Repository
public class HorarioRepository {

    private final JdbcTemplate jdbcTemplate;

    public HorarioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Mapper original del CRUD
    private final RowMapper<Horario> rowMapper = (rs, rowNum) -> {
        Horario horario = new Horario();

        horario.setIdHorario(rs.getInt("id_horario"));
        horario.setIdAsignacion(rs.getInt("id_asignacion"));
        horario.setIdAula(rs.getInt("id_aula"));
        horario.setDiaSemana(rs.getString("dia_semana"));

        Time inicio = rs.getTime("hora_inicio");
        Time fin = rs.getTime("hora_fin");

        horario.setHoraInicio(
                inicio != null ? inicio.toLocalTime() : null
        );

        horario.setHoraFin(
                fin != null ? fin.toLocalTime() : null
        );

        return horario;
    };

    // Mapper para el calendario semanal
    private final RowMapper<HorarioDetalle> detalleRowMapper = (rs, rowNum) -> {
        HorarioDetalle detalle = new HorarioDetalle();

        detalle.setIdHorario(rs.getInt("id_horario"));
        detalle.setIdSeccion(rs.getInt("id_seccion"));
        detalle.setCodigoSeccion(rs.getString("codigo_seccion"));
        detalle.setDiaSemana(rs.getString("dia_semana"));

        Time inicio = rs.getTime("hora_inicio");
        Time fin = rs.getTime("hora_fin");

        detalle.setHoraInicio(
                inicio != null ? inicio.toLocalTime() : null
        );

        detalle.setHoraFin(
                fin != null ? fin.toLocalTime() : null
        );

        detalle.setAsignatura(rs.getString("asignatura"));
        detalle.setDocente(rs.getString("docente"));
        detalle.setCodigoAula(rs.getString("codigo_aula"));
        detalle.setEdificio(rs.getString("edificio"));
        detalle.setRecinto(rs.getString("recinto"));
        detalle.setModalidad(rs.getString("modalidad"));

        return detalle;
    };

    // =========================
    // CRUD ORIGINAL
    // =========================

    public List<Horario> listar() {
        return jdbcTemplate.query(
                "CALL sp_listar_horarios()",
                rowMapper
        );
    }

    public void crear(Horario horario) {
        jdbcTemplate.update(
                "CALL sp_crear_horario(?, ?, ?, ?, ?)",
                horario.getIdAsignacion(),
                horario.getIdAula(),
                horario.getDiaSemana(),
                Time.valueOf(horario.getHoraInicio()),
                Time.valueOf(horario.getHoraFin())
        );
    }

    public Horario buscar(Integer id) {
        List<Horario> resultados = jdbcTemplate.query(
                "CALL sp_buscar_horario(?)",
                rowMapper,
                id
        );

        return resultados.isEmpty() ? null : resultados.get(0);
    }

    public void actualizar(Horario horario) {
        jdbcTemplate.update(
                "CALL sp_actualizar_horario(?, ?, ?, ?, ?, ?)",
                horario.getIdHorario(),
                horario.getIdAsignacion(),
                horario.getIdAula(),
                horario.getDiaSemana(),
                Time.valueOf(horario.getHoraInicio()),
                Time.valueOf(horario.getHoraFin())
        );
    }

    public void eliminar(Integer id) {
        jdbcTemplate.update(
                "CALL sp_eliminar_horario(?)",
                id
        );
    }

    // =========================
    // HORARIO SEMANAL
    // =========================

    public List<HorarioDetalle> listarPorEstudiante(Integer idEstudiante) {
        return jdbcTemplate.query(
                "CALL sp_horario_estudiante(?)",
                detalleRowMapper,
                idEstudiante
        );
    }

    public List<HorarioDetalle> listarPorDocente(Integer idDocente) {
        return jdbcTemplate.query(
                "CALL sp_horario_docente(?)",
                detalleRowMapper,
                idDocente
        );
    }
    private final RowMapper<EstudianteSeccion> estudianteSeccionRowMapper =
        (rs, rowNum) -> {

    EstudianteSeccion estudiante = new EstudianteSeccion();

    estudiante.setIdDetalle(rs.getInt("id_detalle"));
    estudiante.setIdEstudiante(rs.getInt("id_estudiante"));
    estudiante.setMatricula(rs.getString("matricula"));
    estudiante.setNombres(rs.getString("nombres"));
    estudiante.setApellidos(rs.getString("apellidos"));
    estudiante.setCorreo(rs.getString("correo"));

    return estudiante;
};
public List<EstudianteSeccion> listarEstudiantesPorSeccion(
        Integer idSeccion) {

    return jdbcTemplate.query(
            "CALL sp_listar_estudiantes_seccion(?)",
            estudianteSeccionRowMapper,
            idSeccion
    );
}
}
