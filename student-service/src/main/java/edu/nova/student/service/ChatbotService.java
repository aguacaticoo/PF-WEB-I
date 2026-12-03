
package edu.nova.student.service;

import edu.nova.student.dto.ChatRequest;
import edu.nova.student.dto.ChatResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class ChatbotService {

    private final RestClient restClient;
    private final ChatbotContextService contextService;

    @Value("${ollama.model}")
    private String modelo;

    public ChatbotService(
            @Value("${ollama.url}") String ollamaUrl,
            ChatbotContextService contextService) {

        this.restClient = RestClient.builder()
                .baseUrl(ollamaUrl)
                .build();

        this.contextService = contextService;
    }

    public ChatResponse responder(ChatRequest request) {

        // VALIDAR MENSAJE
        if (request == null ||
                request.getMensaje() == null ||
                request.getMensaje().isBlank()) {

            throw new IllegalArgumentException(
                "El mensaje no puede estar vacío"
            );
        }

        String pregunta = request.getMensaje();

        // 1. CONSULTAS DIRECTAS SOBRE UBICACIONES
        String respuestaUbicacion =
            contextService.responderConsultaUbicacion(pregunta);

        if (respuestaUbicacion != null) {
            return new ChatResponse(respuestaUbicacion);
        }

        // 2. CONSULTAS DIRECTAS SOBRE CARRERAS
        String respuestaCarreras =
            contextService.responderConsultaCarreras(pregunta);

        if (respuestaCarreras != null) {
            return new ChatResponse(respuestaCarreras);
        }

        // 3. OBTENER CONTEXTO INSTITUCIONAL
        String informacion =
            contextService.obtenerInformacionInstitucional();

        // 4. CONSTRUIR PROMPT
        String prompt = """
            Eres NOVA AI, el asistente institucional
            de Universidad NOVA en República Dominicana.

            Responde siempre en español, de forma clara,
            amable y profesional.

            REGLAS OBLIGATORIAS:

            1. Utiliza únicamente la información institucional
               proporcionada en el contexto.

            2. No inventes carreras, asignaturas, precios,
               direcciones ni procesos institucionales.

            3. Si no tienes información suficiente,
               indícalo claramente.

            4. Copia exactamente los nombres institucionales
               proporcionados en el contexto.

            5. Nunca alteres nombres de ciudades,
               recintos, carreras o facultades.

            6. La ciudad se escribe
               "Santiago de los Caballeros".

            7. Cuando te pregunten por información estadística,
               utiliza los valores exactos del contexto.

            8. Responde directamente a la pregunta.

            9. Si el contexto contiene varios registros
               relevantes, considera todos antes de responder.
               No omitas registros relevantes.

            INFORMACIÓN INSTITUCIONAL:

            %s

            PREGUNTA DEL USUARIO:

            %s
            """.formatted(informacion, pregunta);

        // 5. CONSTRUIR PETICIÓN PARA OLLAMA
        Map<String, Object> cuerpo = Map.of(
            "model", modelo,
            "prompt", prompt,
            "stream", false
        );

        // 6. CONSULTAR MODELO
        Map<?, ?> resultado = restClient.post()
            .uri("/api/generate")
            .body(cuerpo)
            .retrieve()
            .body(Map.class);

        if (resultado == null ||
                resultado.get("response") == null) {

            throw new IllegalStateException(
                "No se recibió una respuesta válida de NOVA AI"
            );
        }

        String respuesta =
            resultado.get("response").toString();

        // 7. CORREGIR NOMBRE DE LA CIUDAD
        respuesta = respuesta.replaceAll(
            "(?i)Santiago de los (?:Caballeros|Caball\\w*|Caberos)",
            "Santiago de los Caballeros"
        );

        return new ChatResponse(respuesta);
    }
}
