
package edu.nova.teacher.repository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import edu.nova.teacher.model.Docente;

@Repository
public class DocenteRepository {

    private final JdbcTemplate jdbcTemplate;

    public DocenteRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // MAPEAR RESULTADOS
    private Docente mapearDocente(ResultSet rs)
            throws SQLException {

        Docente docente = new Docente();

        docente.setIdDocente(rs.getInt("id_docente"));
        docente.setDocumentoIdentidad(
            rs.getString("documento_identidad")
        );
        docente.setNombres(rs.getString("nombres"));
        docente.setApellidos(rs.getString("apellidos"));
        docente.setCorreo(rs.getString("correo"));
        docente.setTelefono(rs.getString("telefono"));
        docente.setEspecialidad(rs.getString("especialidad"));

        Date fecha = rs.getDate("fecha_contratacion");

        docente.setFechaContratacion(
            fecha != null ? fecha.toLocalDate() : null
        );

        docente.setEstado(rs.getString("estado"));

        return docente;
    }

    // LISTAR DOCENTES
    public List<Docente> listarDocentes() {
        return jdbcTemplate.query(
            "CALL sp_listar_docentes()",
            (rs, rowNum) -> mapearDocente(rs)
        );
    }

    // REGISTRAR DOCENTE
    public void crearDocente(Docente docente) {

        Date fecha = docente.getFechaContratacion() != null
            ? Date.valueOf(docente.getFechaContratacion())
            : null;

        jdbcTemplate.update(
            "CALL sp_crear_docente(?, ?, ?, ?, ?, ?, ?)",
            docente.getDocumentoIdentidad(),
            docente.getNombres(),
            docente.getApellidos(),
            docente.getCorreo(),
            docente.getTelefono(),
            docente.getEspecialidad(),
            fecha
        );
    }

    // BUSCAR DOCENTE POR ID
    public Docente buscarDocente(Integer idDocente) {
        List<Docente> resultados = jdbcTemplate.query(
            "CALL sp_buscar_docente(?)",
            (rs, rowNum) -> mapearDocente(rs),
            idDocente
        );

        return resultados.isEmpty() ? null : resultados.get(0);
    }

    // ACTUALIZAR DOCENTE
    public void actualizarDocente(Docente docente) {

        Date fecha = docente.getFechaContratacion() != null
            ? Date.valueOf(docente.getFechaContratacion())
            : null;

        jdbcTemplate.update(
            "CALL sp_actualizar_docente(?, ?, ?, ?, ?, ?, ?, ?)",
            docente.getIdDocente(),
            docente.getDocumentoIdentidad(),
            docente.getNombres(),
            docente.getApellidos(),
            docente.getCorreo(),
            docente.getTelefono(),
            docente.getEspecialidad(),
            fecha
        );
    }

    // ACTUALIZAR ESTADO
    public void actualizarEstado(Integer idDocente, String estado) {
        jdbcTemplate.update(
            "CALL sp_actualizar_estado_docente(?, ?)",
            idDocente,
            estado
        );
    }

    // RETIRAR DOCENTE (BAJA LÓGICA)
    public void retirarDocente(Integer idDocente) {
        jdbcTemplate.update(
            "CALL sp_retirar_docente(?)",
            idDocente
        );
    }
}
