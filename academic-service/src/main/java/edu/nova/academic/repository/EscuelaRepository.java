
package edu.nova.academic.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import edu.nova.academic.model.Escuela;

@Repository
public class EscuelaRepository {

    private final JdbcTemplate jdbcTemplate;

    public EscuelaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // LISTAR ESCUELAS
    public List<Escuela> listarEscuelas() {
        return jdbcTemplate.query(
            "CALL sp_listar_escuelas()",
            (rs, rowNum) -> {
                Escuela escuela = new Escuela();

                escuela.setIdEscuela(rs.getInt("id_escuela"));
                escuela.setIdFacultad(rs.getInt("id_facultad"));
                escuela.setNombre(rs.getString("nombre"));
                escuela.setDescripcion(rs.getString("descripcion"));
                escuela.setEstado(rs.getString("estado"));

                return escuela;
            }
        );
    }

    // CREAR ESCUELA
    public void crearEscuela(Escuela escuela) {
        jdbcTemplate.update(
            "CALL sp_crear_escuela(?, ?, ?)",
            escuela.getIdFacultad(),
            escuela.getNombre(),
            escuela.getDescripcion()
        );
    }

    // BUSCAR ESCUELA POR ID
    public Escuela buscarEscuela(Integer id) {
        List<Escuela> resultados = jdbcTemplate.query(
            "CALL sp_buscar_escuela(?)",
            (rs, rowNum) -> {
                Escuela escuela = new Escuela();

                escuela.setIdEscuela(rs.getInt("id_escuela"));
                escuela.setIdFacultad(rs.getInt("id_facultad"));
                escuela.setNombre(rs.getString("nombre"));
                escuela.setDescripcion(rs.getString("descripcion"));
                escuela.setEstado(rs.getString("estado"));

                return escuela;
            },
            id
        );

        return resultados.isEmpty() ? null : resultados.get(0);
    }

    // ACTUALIZAR ESCUELA
    public void actualizarEscuela(Escuela escuela) {
        jdbcTemplate.update(
            "CALL sp_actualizar_escuela(?, ?, ?, ?)",
            escuela.getIdEscuela(),
            escuela.getIdFacultad(),
            escuela.getNombre(),
            escuela.getDescripcion()
        );
    }

    // ACTUALIZAR ESTADO
    public void actualizarEstado(Integer idEscuela, String estado) {
        jdbcTemplate.update(
            "CALL sp_actualizar_estado_escuela(?, ?)",
            idEscuela,
            estado
        );
    }
}
