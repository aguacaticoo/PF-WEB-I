
package edu.nova.academic.controller;

import edu.nova.academic.model.Evaluacion;
import edu.nova.academic.service.EvaluacionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/evaluaciones")
@CrossOrigin(origins = "http://localhost:5173")
public class EvaluacionController {

    private final EvaluacionService evaluacionService;

    public EvaluacionController(EvaluacionService evaluacionService) {
        this.evaluacionService = evaluacionService;
    }

    @GetMapping("/seccion/{idSeccion}")
    public ResponseEntity<List<Evaluacion>> listarPorSeccion(
        @PathVariable Integer idSeccion
    ) {
        return ResponseEntity.ok(
            evaluacionService.listarPorSeccion(idSeccion)
        );
    }

    @PostMapping
    public ResponseEntity<String> crear(
        @RequestBody Evaluacion evaluacion
    ) {
        evaluacionService.crear(evaluacion);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body("Evaluación creada correctamente.");
    }
}
