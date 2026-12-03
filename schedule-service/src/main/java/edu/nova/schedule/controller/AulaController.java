package edu.nova.schedule.controller;

import edu.nova.schedule.model.Aula;
import edu.nova.schedule.service.AulaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/aulas")
public class AulaController {

    private final AulaService aulaService;

    public AulaController(AulaService aulaService) {
        this.aulaService = aulaService;
    }

    @GetMapping
    public List<Aula> listar() {
        return aulaService.listar();
    }

    @PostMapping
    public ResponseEntity<String> crear(@RequestBody Aula aula) {
        aulaService.crear(aula);
        return ResponseEntity.ok("Aula creada correctamente");
    }

    @GetMapping("/{id}")
    public ResponseEntity<Aula> buscar(@PathVariable Integer id) {
        Aula aula = aulaService.buscar(id);

        if (aula == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(aula);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> actualizar(
            @PathVariable Integer id,
            @RequestBody Aula aula) {

        if (aulaService.buscar(id) == null) {
            return ResponseEntity.notFound().build();
        }

        aulaService.actualizar(id, aula);
        return ResponseEntity.ok("Aula actualizada correctamente");
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<String> actualizarEstado(
            @PathVariable Integer id,
            @RequestParam String estado) {

        if (aulaService.buscar(id) == null) {
            return ResponseEntity.notFound().build();
        }

        aulaService.actualizarEstado(id, estado);
        return ResponseEntity.ok("Estado del aula actualizado correctamente");
    }
}