
package edu.nova.schedule.repository;

import edu.nova.schedule.model.RecintoUbicacion;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class RecintoUbicacionRepository {

    private final JdbcTemplate jdbcTemplate;

    public RecintoUbicacionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<RecintoUbicacion> rowMapper = (rs, rowNum) -> {

        RecintoUbicacion recinto = new RecintoUbicacion();

        recinto.setIdRecinto(rs.getInt("id_recinto"));
        recinto.setNombre(rs.getString("nombre"));
        recinto.setDireccion(rs.getString("direccion"));
        recinto.setCiudad(rs.getString("ciudad"));
        recinto.setLatitud(rs.getBigDecimal("latitud"));
        recinto.setLongitud(rs.getBigDecimal("longitud"));
        recinto.setTelefono(rs.getString("telefono"));
        recinto.setEstado(rs.getString("estado"));

        return recinto;
    };

    // LISTAR TODOS LOS RECINTOS
    public List<RecintoUbicacion> listar() {

        return jdbcTemplate.query(
            "CALL sp_listar_recintos()",
            rowMapper
        );
    }

    // LISTAR RECINTOS PARA EL MAPA
    public List<RecintoUbicacion> listarUbicaciones() {

        String sql = """
            SELECT id_recinto, nombre, direccion,
                   ciudad, latitud, longitud, telefono, estado
            FROM recinto
            WHERE estado = 'Activo'
              AND latitud IS NOT NULL
              AND longitud IS NOT NULL
            """;

        return jdbcTemplate.query(sql, rowMapper);
    }

    // BUSCAR RECINTO
    public RecintoUbicacion buscar(Integer id) {

        List<RecintoUbicacion> resultados = jdbcTemplate.query(
            "CALL sp_buscar_recinto(?)",
            rowMapper,
            id
        );

        return resultados.isEmpty() ? null : resultados.get(0);
    }

    // CREAR RECINTO
    public void crear(RecintoUbicacion recinto) {

        jdbcTemplate.update(
            "CALL sp_crear_recinto(?, ?, ?, ?, ?, ?)",
            recinto.getNombre(),
            recinto.getDireccion(),
            recinto.getCiudad(),
            recinto.getLatitud(),
            recinto.getLongitud(),
            recinto.getTelefono()
        );
    }

    // ACTUALIZAR RECINTO
    public void actualizar(RecintoUbicacion recinto) {

        jdbcTemplate.update(
            "CALL sp_actualizar_recinto(?, ?, ?, ?, ?, ?, ?)",
            recinto.getIdRecinto(),
            recinto.getNombre(),
            recinto.getDireccion(),
            recinto.getCiudad(),
            recinto.getLatitud(),
            recinto.getLongitud(),
            recinto.getTelefono()
        );
    }

    // CAMBIAR ESTADO
    public void actualizarEstado(Integer id, String estado) {

        jdbcTemplate.update(
            "CALL sp_actualizar_estado_recinto(?, ?)",
            id,
            estado
        );
    }
}
