
package edu.nova.student.repository;

import edu.nova.student.model.Solicitante;

import java.sql.Date;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SolicitanteRepository {

    private final JdbcTemplate jdbcTemplate;

    public SolicitanteRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // LISTAR SOLICITANTES
    public List<Solicitante> listarSolicitantes() {

        String sql = "CALL sp_listar_solicitantes()";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Solicitante solicitante = new Solicitante();

            solicitante.setIdSolicitante(rs.getInt("id_solicitante"));
            solicitante.setDocumentoIdentidad(rs.getString("documento_identidad"));
            solicitante.setNombres(rs.getString("nombres"));
            solicitante.setApellidos(rs.getString("apellidos"));

            if (rs.getDate("fecha_nacimiento") != null) {
                solicitante.setFechaNacimiento(
                    rs.getDate("fecha_nacimiento").toLocalDate()
                );
            }

            solicitante.setCorreo(rs.getString("correo"));
            solicitante.setTelefono(rs.getString("telefono"));
            solicitante.setDireccion(rs.getString("direccion"));
            solicitante.setEstado(rs.getString("estado"));

            return solicitante;
        });
    }

    // CREAR SOLICITANTE
    public void crearSolicitante(Solicitante solicitante) {

        Date fecha = solicitante.getFechaNacimiento() != null
            ? Date.valueOf(solicitante.getFechaNacimiento())
            : null;

        jdbcTemplate.update(
            "CALL sp_crear_solicitante(?, ?, ?, ?, ?, ?, ?)",
            solicitante.getDocumentoIdentidad(),
            solicitante.getNombres(),
            solicitante.getApellidos(),
            fecha,
            solicitante.getCorreo(),
            solicitante.getTelefono(),
            solicitante.getDireccion()
        );
    }

    // BUSCAR SOLICITANTE POR ID
    public Solicitante buscarSolicitante(Integer idSolicitante) {

        String sql = """
            SELECT *
            FROM Solicitante
            WHERE id_solicitante = ?
            """;

        List<Solicitante> resultados = jdbcTemplate.query(
            sql,
            (rs, rowNum) -> {
                Solicitante solicitante = new Solicitante();

                solicitante.setIdSolicitante(rs.getInt("id_solicitante"));
                solicitante.setDocumentoIdentidad(rs.getString("documento_identidad"));
                solicitante.setNombres(rs.getString("nombres"));
                solicitante.setApellidos(rs.getString("apellidos"));

                if (rs.getDate("fecha_nacimiento") != null) {
                    solicitante.setFechaNacimiento(
                        rs.getDate("fecha_nacimiento").toLocalDate()
                    );
                }

                solicitante.setCorreo(rs.getString("correo"));
                solicitante.setTelefono(rs.getString("telefono"));
                solicitante.setDireccion(rs.getString("direccion"));
                solicitante.setEstado(rs.getString("estado"));

                return solicitante;
            },
            idSolicitante
        );

        return resultados.isEmpty() ? null : resultados.get(0);
    }

    // ACTUALIZAR DATOS DEL SOLICITANTE
    public void actualizarSolicitante(Solicitante solicitante) {

        Date fecha = solicitante.getFechaNacimiento() != null
            ? Date.valueOf(solicitante.getFechaNacimiento())
            : null;

        jdbcTemplate.update(
            "CALL sp_actualizar_solicitante(?, ?, ?, ?, ?, ?, ?, ?)",
            solicitante.getIdSolicitante(),
            solicitante.getDocumentoIdentidad(),
            solicitante.getNombres(),
            solicitante.getApellidos(),
            fecha,
            solicitante.getCorreo(),
            solicitante.getTelefono(),
            solicitante.getDireccion()
        );
    }

    // ACTUALIZAR ESTADO DEL SOLICITANTE
    public void actualizarEstado(Integer idSolicitante, String estado) {

        jdbcTemplate.update(
            "CALL sp_actualizar_estado_solicitante(?, ?)",
            idSolicitante,
            estado
        );
    }
}
