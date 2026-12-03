
package edu.nova.academic.controller;

import edu.nova.academic.model.Asignatura;
import edu.nova.academic.service.AsignaturaService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/asignaturas")
public class AsignaturaController {

    private final AsignaturaService service;

    public AsignaturaController(AsignaturaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Asignatura> listarAsignaturas() {
        return service.listarAsignaturas();
    }

    @PostMapping
    public ResponseEntity<String> crearAsignatura(
            @RequestBody Asignatura asignatura) {

        service.crearAsignatura(asignatura);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Asignatura registrada correctamente");
    }

    @GetMapping("/{id}")
    public ResponseEntity<Asignatura> buscarAsignatura(
            @PathVariable Integer id) {

        Asignatura asignatura = service.buscarAsignatura(id);

        if (asignatura == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(asignatura);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> actualizarAsignatura(
            @PathVariable Integer id,
            @RequestBody Asignatura asignatura) {

        Asignatura existente = service.buscarAsignatura(id);

        if (existente == null) {
            return ResponseEntity.notFound().build();
        }

        asignatura.setIdAsignatura(id);
        service.actualizarAsignatura(asignatura);

        return ResponseEntity.ok(
                "Asignatura actualizada correctamente"
        );
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<String> actualizarEstado(
            @PathVariable Integer id,
            @RequestParam String estado) {

        Asignatura existente = service.buscarAsignatura(id);

        if (existente == null) {
            return ResponseEntity.notFound().build();
        }

        if (!estado.equals("Activa") && !estado.equals("Inactiva")) {
            return ResponseEntity.badRequest()
                    .body("Estado no valido. Use Activa o Inactiva");
        }

        service.actualizarEstado(id, estado);

        return ResponseEntity.ok(
                "Estado de la asignatura actualizado correctamente"
        );
    }
}
