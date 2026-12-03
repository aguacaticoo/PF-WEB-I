package edu.nova.academic.controller;

import edu.nova.academic.model.Calificacion;
import edu.nova.academic.service.CalificacionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/calificaciones")
@CrossOrigin(origins = "http://localhost:5173")
public class CalificacionController {

    private final CalificacionService calificacionService;

    public CalificacionController(CalificacionService calificacionService) {
        this.calificacionService = calificacionService;
    }

    @GetMapping("/detalle/{idDetalle}")
    public ResponseEntity<List<Calificacion>> listarPorDetalle(@PathVariable Integer idDetalle) {
        return ResponseEntity.ok(calificacionService.listarPorDetalle(idDetalle));
    }

    @GetMapping("/evaluacion/{idEvaluacion}")
    public ResponseEntity<List<Calificacion>> listarPorEvaluacion(@PathVariable Integer idEvaluacion) {
        return ResponseEntity.ok(calificacionService.listarPorEvaluacion(idEvaluacion));
    }

    @GetMapping("/seccion/{idSeccion}/estudiantes")
    public ResponseEntity<List<Map<String, Object>>> listarEstudiantesPorSeccion(@PathVariable Integer idSeccion) {
        return ResponseEntity.ok(calificacionService.listarEstudiantesPorSeccion(idSeccion));
    }

    @PostMapping
    public ResponseEntity<String> registrar(@RequestBody Calificacion calificacion) {
        calificacionService.registrar(calificacion);
        return ResponseEntity.ok("Calificación registrada correctamente.");
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> actualizar(@PathVariable Integer id, @RequestBody Calificacion calificacion) {
        calificacion.setIdCalificacion(id);
        calificacionService.actualizar(calificacion);
        return ResponseEntity.ok("Calificación actualizada correctamente.");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminar(@PathVariable Integer id) {
        calificacionService.eliminar(id);
        return ResponseEntity.ok("Calificación eliminada correctamente.");
    }
}
