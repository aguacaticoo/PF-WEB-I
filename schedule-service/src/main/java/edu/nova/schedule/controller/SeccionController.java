
package edu.nova.schedule.controller;

import edu.nova.schedule.model.Seccion;
import edu.nova.schedule.service.SeccionService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/secciones")
@CrossOrigin(origins = "http://localhost:5173")
public class SeccionController {

    private final SeccionService service;

    public SeccionController(SeccionService service) {
        this.service = service;
    }

    @GetMapping
    public List<Seccion> listar() {
        return service.listar();
    }

    @PostMapping
    public ResponseEntity<String> crear(
            @RequestBody Seccion seccion) {

        service.crear(seccion);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Seccion registrada correctamente");
    }

    @GetMapping("/{id}")
    public ResponseEntity<Seccion> buscar(
            @PathVariable Integer id) {

        Seccion seccion = service.buscar(id);

        if (seccion == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(seccion);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> actualizar(
            @PathVariable Integer id,
            @RequestBody Seccion seccion) {

        if (service.buscar(id) == null) {
            return ResponseEntity.notFound().build();
        }

        seccion.setIdSeccion(id);
        service.actualizar(seccion);

        return ResponseEntity.ok(
                "Seccion actualizada correctamente"
        );
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<String> actualizarEstado(
            @PathVariable Integer id,
            @RequestParam String estado) {

        if (service.buscar(id) == null) {
            return ResponseEntity.notFound().build();
        }

        service.actualizarEstado(id, estado);

        return ResponseEntity.ok(
                "Estado de la seccion actualizado correctamente"
        );
    }
}
