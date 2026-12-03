
package edu.nova.academic.repository;

import java.sql.Date;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Repository;

import edu.nova.academic.model.PlanEstudio;
import edu.nova.academic.model.PensumDTO;
import edu.nova.academic.model.CuatrimestrePensumDTO;
import edu.nova.academic.model.AsignaturaPensumDTO;
import edu.nova.academic.model.PrerrequisitoDTO;

@Repository
public class PlanEstudioRepository {

    private final JdbcTemplate jdbcTemplate;

    public PlanEstudioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // MAPEAR RESULTADOS
    private PlanEstudio mapearPlan(java.sql.ResultSet rs)
            throws java.sql.SQLException {

        PlanEstudio plan = new PlanEstudio();

        plan.setIdPlan(rs.getInt("id_plan"));
        plan.setIdCarrera(rs.getInt("id_carrera"));
        plan.setVersion(rs.getString("version"));

        Date fecha = rs.getDate("fecha_vigencia");
        plan.setFechaVigencia(
            fecha != null ? fecha.toLocalDate() : null
        );

        plan.setDescripcion(rs.getString("descripcion"));
        plan.setEstado(rs.getString("estado"));

        return plan;
    }

    // LISTAR PLANES DE ESTUDIO
    public List<PlanEstudio> listarPlanes() {
        return jdbcTemplate.query(
            "CALL sp_listar_planes_estudio()",
            (rs, rowNum) -> mapearPlan(rs)
        );
    }

    // CREAR PLAN DE ESTUDIO
    public void crearPlan(PlanEstudio plan) {
        jdbcTemplate.update(
            "CALL sp_crear_plan_estudio(?, ?, ?, ?)",
            plan.getIdCarrera(),
            plan.getVersion(),
            Date.valueOf(plan.getFechaVigencia()),
            plan.getDescripcion()
        );
    }

    // BUSCAR PLAN POR ID
    public PlanEstudio buscarPlan(Integer id) {
        List<PlanEstudio> resultados = jdbcTemplate.query(
            "CALL sp_buscar_plan_estudio(?)",
            (rs, rowNum) -> mapearPlan(rs),
            id
        );

        return resultados.isEmpty() ? null : resultados.get(0);
    }

    // ACTUALIZAR PLAN DE ESTUDIO
    public void actualizarPlan(PlanEstudio plan) {
        jdbcTemplate.update(
            "CALL sp_actualizar_plan_estudio(?, ?, ?, ?, ?)",
            plan.getIdPlan(),
            plan.getIdCarrera(),
            plan.getVersion(),
            Date.valueOf(plan.getFechaVigencia()),
            plan.getDescripcion()
        );
    }

    // ACTUALIZAR ESTADO
    public void actualizarEstado(Integer idPlan, String estado) {
        jdbcTemplate.update(
            "CALL sp_actualizar_estado_plan(?, ?)",
            idPlan,
            estado
        );
    }

    // OBTENER PENSUM COMPLETO
    public PensumDTO obtenerPensum(Integer idPlan) {

        String sql = """
            SELECT
                pe.id_plan,
                pe.id_carrera,
                pe.version,
                c.nombre AS nombre_carrera,
                c.titulo_otorgado,
                c.duracion_cuatrimestres,
                pa.cuatrimestre_sugerido,
                pa.obligatoria,
                a.id_asignatura,
                a.codigo,
                a.nombre AS nombre_asignatura,
                a.creditos,
                pr.id_asignatura_requerida,
                ar.codigo AS codigo_prerrequisito,
                ar.nombre AS nombre_prerrequisito
            FROM plan_estudio pe
            INNER JOIN carrera c
                ON c.id_carrera = pe.id_carrera
            INNER JOIN plan_asignatura pa
                ON pa.id_plan = pe.id_plan
            INNER JOIN asignatura a
                ON a.id_asignatura = pa.id_asignatura
            LEFT JOIN prerrequisito pr
                ON pr.id_asignatura = a.id_asignatura
            LEFT JOIN asignatura ar
                ON ar.id_asignatura = pr.id_asignatura_requerida
            WHERE pe.id_plan = ?
            ORDER BY pa.cuatrimestre_sugerido, a.codigo
            """;

        return jdbcTemplate.query(
            sql,
            (ResultSetExtractor<PensumDTO>) rs -> {

                PensumDTO pensum = null;

                Map<Integer, CuatrimestrePensumDTO> cuatrimestres =
                    new LinkedHashMap<>();

                Map<Integer, AsignaturaPensumDTO> asignaturas =
                    new LinkedHashMap<>();

                while (rs.next()) {

                    if (pensum == null) {
                        pensum = new PensumDTO();

                        pensum.setIdPlan(rs.getInt("id_plan"));
                        pensum.setIdCarrera(rs.getInt("id_carrera"));
                        pensum.setVersion(rs.getString("version"));
                        pensum.setNombreCarrera(
                            rs.getString("nombre_carrera"));
                        pensum.setTituloOtorgado(
                            rs.getString("titulo_otorgado"));
                        pensum.setDuracionCuatrimestres(
                            rs.getInt("duracion_cuatrimestres"));
                    }

                    Integer numeroCuatrimestre =
                        rs.getInt("cuatrimestre_sugerido");

                    CuatrimestrePensumDTO cuatrimestre =
                        cuatrimestres.get(numeroCuatrimestre);

                    if (cuatrimestre == null) {
                        cuatrimestre = new CuatrimestrePensumDTO();
                        cuatrimestre.setNumero(numeroCuatrimestre);
                        cuatrimestre.setAsignaturas(new ArrayList<>());

                        cuatrimestres.put(
                            numeroCuatrimestre, cuatrimestre);
                    }

                    Integer idAsignatura =
                        rs.getInt("id_asignatura");

                    AsignaturaPensumDTO asignatura =
                        asignaturas.get(idAsignatura);

                    if (asignatura == null) {
                        asignatura = new AsignaturaPensumDTO();

                        asignatura.setIdAsignatura(idAsignatura);
                        asignatura.setCodigo(rs.getString("codigo"));
                        asignatura.setNombre(
                            rs.getString("nombre_asignatura"));
                        asignatura.setCreditos(
                            rs.getInt("creditos"));
                        asignatura.setObligatoria(
                            rs.getBoolean("obligatoria"));
                        asignatura.setPrerrequisitos(
                            new ArrayList<>());

                        asignaturas.put(idAsignatura, asignatura);
                        cuatrimestre.getAsignaturas().add(asignatura);
                    }

                    Integer idRequerida =
                        (Integer) rs.getObject(
                            "id_asignatura_requerida");

                    if (idRequerida != null) {

                        boolean existe = asignatura.getPrerrequisitos()
                            .stream()
                            .anyMatch(p ->
                                p.getIdAsignatura().equals(idRequerida));

                        if (!existe) {
                            PrerrequisitoDTO requisito =
                                new PrerrequisitoDTO();

                            requisito.setIdAsignatura(idRequerida);
                            requisito.setCodigo(
                                rs.getString("codigo_prerrequisito"));
                            requisito.setNombre(
                                rs.getString("nombre_prerrequisito"));

                            asignatura.getPrerrequisitos().add(requisito);
                        }
                    }
                }

                if (pensum == null) {
                    return null;
                }

                pensum.setCuatrimestres(
                    new ArrayList<>(cuatrimestres.values()));

                pensum.setTotalAsignaturas(asignaturas.size());

                int totalCreditos = asignaturas.values()
                    .stream()
                    .mapToInt(a -> a.getCreditos() == null
                        ? 0 : a.getCreditos())
                    .sum();

                pensum.setTotalCreditos(totalCreditos);

                return pensum;
            },
            idPlan
        );
    }
}
