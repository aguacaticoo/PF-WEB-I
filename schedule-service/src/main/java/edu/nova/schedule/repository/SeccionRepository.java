
package edu.nova.schedule.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import edu.nova.schedule.model.Seccion;

import java.util.List;

@Repository
public class SeccionRepository {

    private final JdbcTemplate jdbcTemplate;

    public SeccionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Seccion> rowMapper = (rs, rowNum) -> {
        Seccion seccion = new Seccion();

        seccion.setIdSeccion(rs.getInt("id_seccion"));
        seccion.setIdAsignatura(rs.getInt("id_asignatura"));
        seccion.setIdPeriodo(rs.getInt("id_periodo"));
        seccion.setIdRecinto(rs.getInt("id_recinto"));
        seccion.setCodigoSeccion(rs.getString("codigo_seccion"));
        seccion.setCapacidad(rs.getInt("capacidad"));
        seccion.setModalidad(rs.getString("modalidad"));
        seccion.setEstado(rs.getString("estado"));

        return seccion;
    };

    public List<Seccion> listar() {
        return jdbcTemplate.query(
                "CALL sp_listar_secciones()",
                rowMapper
        );
    }

    public void crear(Seccion seccion) {
        jdbcTemplate.update(
                "CALL sp_crear_seccion(?, ?, ?, ?, ?, ?)",
                seccion.getIdAsignatura(),
                seccion.getIdPeriodo(),
                seccion.getIdRecinto(),
                seccion.getCodigoSeccion(),
                seccion.getCapacidad(),
                seccion.getModalidad()
        );
    }

    public Seccion buscar(Integer id) {
        List<Seccion> resultados = jdbcTemplate.query(
                "CALL sp_buscar_seccion(?)",
                rowMapper,
                id
        );

        return resultados.isEmpty() ? null : resultados.get(0);
    }

    public void actualizar(Seccion seccion) {
        jdbcTemplate.update(
                "CALL sp_actualizar_seccion(?, ?, ?, ?, ?, ?, ?)",
                seccion.getIdSeccion(),
                seccion.getIdAsignatura(),
                seccion.getIdPeriodo(),
                seccion.getIdRecinto(),
                seccion.getCodigoSeccion(),
                seccion.getCapacidad(),
                seccion.getModalidad()
        );
    }

    public void actualizarEstado(Integer id, String estado) {
        jdbcTemplate.update(
                "CALL sp_actualizar_estado_seccion(?, ?)",
                id,
                estado
        );
    }
}
