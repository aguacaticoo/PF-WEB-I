
package edu.nova.schedule.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import edu.nova.schedule.model.Edificio;

import java.util.List;

@Repository
public class EdificioRepository {

    private final JdbcTemplate jdbcTemplate;

    public EdificioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Edificio> rowMapper = (rs, rowNum) -> {
        Edificio edificio = new Edificio();

        edificio.setIdEdificio(rs.getInt("id_edificio"));
        edificio.setIdRecinto(rs.getInt("id_recinto"));
        edificio.setNombre(rs.getString("nombre"));
        edificio.setDescripcion(rs.getString("descripcion"));

        return edificio;
    };

    public List<Edificio> listar() {
        return jdbcTemplate.query(
            "CALL sp_listar_edificios()", rowMapper
        );
    }

    public void crear(Edificio edificio) {
        jdbcTemplate.update(
            "CALL sp_crear_edificio(?,?,?)",
            edificio.getIdRecinto(),
            edificio.getNombre(),
            edificio.getDescripcion()
        );
    }

    public Edificio buscar(Integer id) {
        List<Edificio> resultado = jdbcTemplate.query(
            "CALL sp_buscar_edificio(?)",
            rowMapper,
            id
        );

        return resultado.isEmpty() ? null : resultado.get(0);
    }

    public void actualizar(Integer id, Edificio edificio) {
        jdbcTemplate.update(
            "CALL sp_actualizar_edificio(?,?,?,?)",
            id,
            edificio.getIdRecinto(),
            edificio.getNombre(),
            edificio.getDescripcion()
        );
    }
}
