package edu.nova.schedule.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import edu.nova.schedule.model.Aula;

import java.util.List;

@Repository
public class AulaRepository {

    private final JdbcTemplate jdbcTemplate;

    public AulaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Aula> rowMapper = (rs, rowNum) -> {
        Aula aula = new Aula();
        aula.setIdAula(rs.getInt("id_aula"));
        aula.setIdEdificio(rs.getInt("id_edificio"));
        aula.setCodigo(rs.getString("codigo"));
        aula.setCapacidad(rs.getInt("capacidad"));
        aula.setTipo(rs.getString("tipo"));
        aula.setEstado(rs.getString("estado"));
        return aula;
    };

    public List<Aula> listar() {
        return jdbcTemplate.query(
            "CALL sp_listar_aulas()", rowMapper
        );
    }

    public void crear(Aula aula) {
        jdbcTemplate.update(
            "CALL sp_crear_aula(?,?,?,?)",
            aula.getIdEdificio(),
            aula.getCodigo(),
            aula.getCapacidad(),
            aula.getTipo()
        );
    }

    public Aula buscar(Integer id) {
        List<Aula> resultado = jdbcTemplate.query(
            "CALL sp_buscar_aula(?)",
            rowMapper,
            id
        );

        return resultado.isEmpty() ? null : resultado.get(0);
    }

    public void actualizar(Integer id, Aula aula) {
        jdbcTemplate.update(
            "CALL sp_actualizar_aula(?,?,?,?,?)",
            id,
            aula.getIdEdificio(),
            aula.getCodigo(),
            aula.getCapacidad(),
            aula.getTipo()
        );
    }

    public void actualizarEstado(Integer id, String estado) {
        jdbcTemplate.update(
            "CALL sp_actualizar_estado_aula(?,?)",
            id,
            estado
        );
    }
}