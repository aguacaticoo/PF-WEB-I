
package edu.nova.student.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.List;
import java.util.Map;
import java.util.Locale;

@Service
public class ChatbotContextService {

    private final JdbcTemplate jdbcTemplate;

    public ChatbotContextService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // =====================================================
    // OBTENER INFORMACION INSTITUCIONAL PARA NOVA AI
    // =====================================================

    public String obtenerInformacionInstitucional() {

        StringBuilder informacion = new StringBuilder();

        // RECINTOS UNIVERSITARIOS
        informacion.append("\n=== RECINTOS UNIVERSITARIOS ===\n");

        informacion.append(obtenerDatos("""
            SELECT
                nombre,
                direccion,
                ciudad,
                latitud,
                longitud,
                estado
            FROM recinto
            WHERE estado = 'Activo'
            ORDER BY nombre
            """));

        // FACULTADES
        informacion.append("\n=== FACULTADES ===\n");

        informacion.append(obtenerDatos("""
            SELECT
                nombre,
                descripcion,
                estado
            FROM facultad
            WHERE estado = 'Activa'
            ORDER BY nombre
            """));

        // ESCUELAS
        informacion.append("\n=== ESCUELAS ===\n");

        informacion.append(obtenerDatos("""
            SELECT
                e.nombre,
                e.descripcion,
                f.nombre AS facultad
            FROM escuela e
            INNER JOIN facultad f
                ON e.id_facultad = f.id_facultad
            WHERE e.estado = 'Activa'
              AND f.estado = 'Activa'
            ORDER BY e.nombre
            """));

        // CARRERAS, PLANES DE ESTUDIO Y ASIGNATURAS
        informacion.append(
            "\n=== CARRERAS, PLANES DE ESTUDIO Y ASIGNATURAS ===\n"
        );

        informacion.append(obtenerDatos("""
            SELECT
                c.id_carrera,
                c.codigo AS codigo_carrera,
                c.nombre AS carrera,
                c.titulo_otorgado,
                c.duracion_cuatrimestres,
                e.nombre AS escuela,
                f.nombre AS facultad,
                pe.version AS version_plan,
                a.codigo AS codigo_asignatura,
                a.nombre AS asignatura,
                a.creditos,
                a.descripcion AS descripcion_asignatura,
                pa.cuatrimestre_sugerido AS cuatrimestre,
                pa.obligatoria
            FROM carrera c
            INNER JOIN escuela e
                ON c.id_escuela = e.id_escuela
            LEFT JOIN facultad f
                ON e.id_facultad = f.id_facultad
            LEFT JOIN plan_estudio pe
                ON c.id_carrera = pe.id_carrera
                AND pe.estado = 'Activo'
            LEFT JOIN plan_asignatura pa
                ON pe.id_plan = pa.id_plan
            LEFT JOIN asignatura a
                ON pa.id_asignatura = a.id_asignatura
                AND a.estado = 'Activa'
            WHERE c.estado = 'Activa'
              AND e.estado = 'Activa'
            ORDER BY
                c.nombre,
                pe.version,
                pa.cuatrimestre_sugerido,
                a.nombre
            """));

        // ESTADISTICAS DE ADMISIONES
        informacion.append("\n=== ESTADISTICAS DE ADMISIONES ===\n");

        informacion.append(obtenerDatos("""
            SELECT
                sa.estado,
                r.nombre AS recinto,
                c.nombre AS carrera,
                COUNT(*) AS total
            FROM solicitud_admision sa
            INNER JOIN recinto r
                ON sa.id_recinto = r.id_recinto
            INNER JOIN carrera c
                ON sa.id_carrera = c.id_carrera
            GROUP BY
                sa.estado,
                r.nombre,
                c.nombre
            ORDER BY
                r.nombre,
                c.nombre,
                sa.estado
            """));

        // MOSTRAR CONTEXTO EN LA CONSOLA
        System.out.println(
            "========== CONTEXTO ENVIADO A NOVA AI =========="
        );

        System.out.println(informacion);

        System.out.println(
            "========== FIN DEL CONTEXTO =========="
        );

        return informacion.toString();
    }

    // =====================================================
    // EJECUTAR CONSULTAS Y FORMATEAR RESULTADOS
    // =====================================================

    private String obtenerDatos(String sql) {

        List<String> resultados = jdbcTemplate.query(
            sql,
            (rs, rowNum) -> {

                StringBuilder fila = new StringBuilder();

                int columnas = rs.getMetaData().getColumnCount();

                for (int i = 1; i <= columnas; i++) {

                    fila.append(rs.getMetaData().getColumnLabel(i))
                        .append(": ")
                        .append(rs.getString(i))
                        .append(" | ");
                }

                return fila.toString();
            }
        );

        if (resultados.isEmpty()) {
            return "No hay registros disponibles.\n";
        }

        return String.join("\n", resultados) + "\n";
    }

    // =====================================================
    // RESPUESTAS DIRECTAS SOBRE UBICACIONES
    // =====================================================

    public String responderConsultaUbicacion(String pregunta) {

        if (pregunta == null || pregunta.isBlank()) {
            return null;
        }

        String preguntaNormalizada = normalizar(pregunta);

        boolean consultaUbicacion =
            preguntaNormalizada.contains("recinto") ||
            preguntaNormalizada.contains("ubicacion") ||
            preguntaNormalizada.contains("donde") ||
            preguntaNormalizada.contains("ciudad");

        if (!consultaUbicacion) {
            return null;
        }

        List<Map<String, Object>> recintos =
            jdbcTemplate.queryForList("""
                SELECT
                    nombre,
                    direccion,
                    ciudad,
                    estado
                FROM recinto
                WHERE estado = 'Activo'
                """);

        for (Map<String, Object> recinto : recintos) {

            String nombre = String.valueOf(recinto.get("nombre"));
            String ciudad = String.valueOf(recinto.get("ciudad"));

            String ciudadNormalizada = normalizar(ciudad);

            boolean coincide =
                preguntaNormalizada.contains(ciudadNormalizada)
                || (
                    preguntaNormalizada.contains("santiago")
                    && ciudadNormalizada.contains("santiago")
                );

            if (coincide) {

                return "El recinto " + nombre
                    + " se encuentra en la ciudad de " + ciudad
                    + ". Dirección: " + recinto.get("direccion")
                    + ". Estado: " + recinto.get("estado") + ".";
            }
        }

        return null;
    }

    // =====================================================
    // NORMALIZAR TEXTO
    // =====================================================

    private String normalizar(String texto) {

        return Normalizer.normalize(
            texto.toLowerCase(Locale.ROOT),
            Normalizer.Form.NFD
        ).replaceAll("\\p{M}", "");
    }



    // CONSULTAS DIRECTAS SOBRE LAS CARRERAS

    public String responderConsultaCarreras(String pregunta) {

        if (pregunta == null || pregunta.isBlank()) {
            return null;
        }

        String texto = normalizar(pregunta);

        boolean consultaCarreras =
            texto.contains("carrera") ||
            texto.contains("carreras") ||
            texto.contains("oferta academica");

        if (!consultaCarreras) {
            return null;
        }

        // Consultar directamente las carreras activas
        List<String> carreras = jdbcTemplate.query(
            """
            SELECT DISTINCT c.nombre
            FROM carrera c
            INNER JOIN escuela e
                ON c.id_escuela = e.id_escuela
            WHERE c.estado = 'Activa'
              AND e.estado = 'Activa'
            ORDER BY c.nombre
            """,
            (rs, rowNum) -> rs.getString("nombre")
        );

        if (carreras.isEmpty()) {
            return "Actualmente no hay carreras activas registradas en Universidad NOVA.";
        }

        StringBuilder respuesta = new StringBuilder();

        respuesta.append(
            "Universidad NOVA ofrece actualmente "
        ).append(carreras.size()).append(" carreras:\n\n");

        for (int i = 0; i < carreras.size(); i++) {
            respuesta.append(i + 1)
                .append(". ")
                .append(carreras.get(i))
                .append("\n");
        }

        return respuesta.toString();
    }

    // RESUMEN PARA EL DASHBOARD

    public Map<String, Long> obtenerResumenDashboard() {

        Long estudiantes = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM estudiante",
            Long.class
        );

        Long docentes = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM docente",
            Long.class
        );

        Long carreras = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM carrera WHERE estado = 'Activa'",
            Long.class
        );

        Long asignaturas = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM asignatura WHERE estado = 'Activa'",
            Long.class
        );

        return Map.of(
            "estudiantes", estudiantes,
            "docentes", docentes,
            "carreras", carreras,
            "asignaturas", asignaturas
        );
    }
}
