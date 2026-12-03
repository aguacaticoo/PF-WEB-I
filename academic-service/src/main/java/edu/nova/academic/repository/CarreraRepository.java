
package edu.nova.academic.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import edu.nova.academic.model.Carrera;

@Repository
public class CarreraRepository {

    private final JdbcTemplate jdbcTemplate;

    public CarreraRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // MAPEAR LOS RESULTADOS DE CARRERA
    private Carrera mapearCarrera(java.sql.ResultSet rs)
            throws java.sql.SQLException {

        Carrera carrera = new Carrera();

        carrera.setIdCarrera(rs.getInt("id_carrera"));
        carrera.setIdEscuela(rs.getInt("id_escuela"));
        carrera.setCodigo(rs.getString("codigo"));
        carrera.setNombre(rs.getString("nombre"));
        carrera.setTituloOtorgado(rs.getString("titulo_otorgado"));
        carrera.setDuracionCuatrimestres(
            rs.getInt("duracion_cuatrimestres")
        );
        carrera.setEstado(rs.getString("estado"));

        return carrera;
    }

    // LISTAR CARRERAS
    public List<Carrera> listarCarreras() {
        return jdbcTemplate.query(
            "CALL sp_listar_carreras()",
            (rs, rowNum) -> mapearCarrera(rs)
        );
    }

    // CREAR CARRERA
    public void crearCarrera(Carrera carrera) {
        jdbcTemplate.update(
            "CALL sp_crear_carrera(?, ?, ?, ?, ?)",
            carrera.getIdEscuela(),
            carrera.getCodigo(),
            carrera.getNombre(),
            carrera.getTituloOtorgado(),
            carrera.getDuracionCuatrimestres()
        );
    }

    // BUSCAR CARRERA POR ID
    public Carrera buscarCarrera(Integer id) {
        List<Carrera> resultados = jdbcTemplate.query(
            "CALL sp_buscar_carrera(?)",
            (rs, rowNum) -> mapearCarrera(rs),
            id
        );

        return resultados.isEmpty() ? null : resultados.get(0);
    }

    // ACTUALIZAR CARRERA
    public void actualizarCarrera(Carrera carrera) {
        jdbcTemplate.update(
            "CALL sp_actualizar_carrera(?, ?, ?, ?, ?, ?)",
            carrera.getIdCarrera(),
            carrera.getIdEscuela(),
            carrera.getCodigo(),
            carrera.getNombre(),
            carrera.getTituloOtorgado(),
            carrera.getDuracionCuatrimestres()
        );
    }

    // ACTUALIZAR ESTADO
    public void actualizarEstado(Integer idCarrera, String estado) {
        jdbcTemplate.update(
            "CALL sp_actualizar_estado_carrera(?, ?)",
            idCarrera,
            estado
        );
    }
}
