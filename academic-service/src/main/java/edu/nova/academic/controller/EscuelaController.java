
package edu.nova.academic.controller;

import edu.nova.academic.model.Escuela;
import edu.nova.academic.service.EscuelaService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/escuelas")
public class EscuelaController {

    private final EscuelaService service;

    public EscuelaController(EscuelaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Escuela> listarEscuelas() {
        return service.listarEscuelas();
    }

    @PostMapping
    public ResponseEntity<String> crearEscuela(
            @RequestBody Escuela escuela) {

        service.crearEscuela(escuela);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Escuela registrada correctamente");
    }

    @GetMapping("/{id}")
    public ResponseEntity<Escuela> buscarEscuela(
            @PathVariable Integer id) {

        Escuela escuela = service.buscarEscuela(id);

        if (escuela == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(escuela);
    }
    @PutMapping("/{id}")
public ResponseEntity<String> actualizarEscuela(
        @PathVariable Integer id,
        @RequestBody Escuela escuela) {

    Escuela existente = service.buscarEscuela(id);

    if (existente == null) {
        return ResponseEntity.notFound().build();
    }

    escuela.setIdEscuela(id);
    service.actualizarEscuela(escuela);

    return ResponseEntity.ok("Escuela actualizada correctamente");
}
@PatchMapping("/{id}/estado")
public ResponseEntity<String> actualizarEstado(
        @PathVariable Integer id,
        @RequestParam String estado) {

    Escuela existente = service.buscarEscuela(id);

    if (existente == null) {
        return ResponseEntity.notFound().build();
    }

    if (!estado.equals("Activa") && !estado.equals("Inactiva")) {
        return ResponseEntity.badRequest()
                .body("Estado no valido. Use Activa o Inactiva");
    }

    service.actualizarEstado(id, estado);

    return ResponseEntity.ok(
            "Estado de la escuela actualizado correctamente"
    );
}
}
