
package edu.nova.academic.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import edu.nova.academic.model.Asignatura;

import java.util.List;

@Repository
public class AsignaturaRepository {

    private final JdbcTemplate jdbcTemplate;

    public AsignaturaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Asignatura> rowMapper = (rs, rowNum) -> {
        Asignatura asignatura = new Asignatura();

        asignatura.setIdAsignatura(rs.getInt("id_asignatura"));
        asignatura.setCodigo(rs.getString("codigo"));
        asignatura.setNombre(rs.getString("nombre"));
        asignatura.setCreditos(rs.getInt("creditos"));
        asignatura.setDescripcion(rs.getString("descripcion"));
        asignatura.setEstado(rs.getString("estado"));

        return asignatura;
    };

    public List<Asignatura> listarAsignaturas() {
        return jdbcTemplate.query(
                "CALL sp_listar_asignaturas()",
                rowMapper
        );
    }

    public void crearAsignatura(Asignatura asignatura) {
        jdbcTemplate.update(
                "CALL sp_crear_asignatura(?, ?, ?, ?)",
                asignatura.getCodigo(),
                asignatura.getNombre(),
                asignatura.getCreditos(),
                asignatura.getDescripcion()
        );
    }

    public Asignatura buscarAsignatura(Integer id) {
        List<Asignatura> resultados = jdbcTemplate.query(
                "CALL sp_buscar_asignatura(?)",
                rowMapper,
                id
        );

        return resultados.isEmpty() ? null : resultados.get(0);
    }

    public void actualizarAsignatura(Asignatura asignatura) {
        jdbcTemplate.update(
                "CALL sp_actualizar_asignatura(?, ?, ?, ?, ?)",
                asignatura.getIdAsignatura(),
                asignatura.getCodigo(),
                asignatura.getNombre(),
                asignatura.getCreditos(),
                asignatura.getDescripcion()
        );
    }

    public void actualizarEstado(Integer id, String estado) {
        jdbcTemplate.update(
                "CALL sp_actualizar_estado_asignatura(?, ?)",
                id,
                estado
        );
    }
}
