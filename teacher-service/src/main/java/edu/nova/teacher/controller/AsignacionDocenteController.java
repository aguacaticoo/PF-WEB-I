
package edu.nova.teacher.controller;

import edu.nova.teacher.model.AsignacionDocente;
import edu.nova.teacher.service.AsignacionDocenteService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/asignaciones-docentes")
public class AsignacionDocenteController {

    private final AsignacionDocenteService service;

    public AsignacionDocenteController(
            AsignacionDocenteService service) {
        this.service = service;
    }

    @GetMapping
    public List<AsignacionDocente> listar() {
        return service.listar();
    }

    @PostMapping
    public ResponseEntity<String> crear(
            @RequestBody AsignacionDocente asignacion) {

        service.crear(asignacion);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Asignacion docente registrada correctamente");
    }

    @GetMapping("/{id}")
    public ResponseEntity<AsignacionDocente> buscar(
            @PathVariable Integer id) {

        AsignacionDocente asignacion = service.buscar(id);

        if (asignacion == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(asignacion);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> actualizar(
            @PathVariable Integer id,
            @RequestBody AsignacionDocente asignacion) {

        if (service.buscar(id) == null) {
            return ResponseEntity.notFound().build();
        }

        asignacion.setIdAsignacion(id);
        service.actualizar(asignacion);

        return ResponseEntity.ok(
                "Asignacion docente actualizada correctamente"
        );
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<String> actualizarEstado(
            @PathVariable Integer id,
            @RequestParam String estado) {

        if (service.buscar(id) == null) {
            return ResponseEntity.notFound().build();
        }

        if (!estado.equals("Activa")
                && !estado.equals("Finalizada")
                && !estado.equals("Cancelada")) {

            return ResponseEntity.badRequest().body(
                    "Estado no valido. Use Activa, Finalizada o Cancelada"
            );
        }

        service.actualizarEstado(id, estado);

        return ResponseEntity.ok(
                "Estado de la asignacion actualizado correctamente"
        );
    }
}
