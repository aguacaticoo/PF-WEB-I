
package edu.nova.academic.controller;

import edu.nova.academic.model.Prerrequisito;
import edu.nova.academic.service.PrerrequisitoService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prerrequisitos")
public class PrerrequisitoController {

    private final PrerrequisitoService service;

    public PrerrequisitoController(PrerrequisitoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Prerrequisito> listar() {
        return service.listar();
    }

    @PostMapping
    public ResponseEntity<String> agregar(
            @RequestBody Prerrequisito prerrequisito) {

        service.agregar(prerrequisito);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Prerrequisito registrado correctamente");
    }

    @DeleteMapping("/{idAsignatura}/{idAsignaturaRequerida}")
    public ResponseEntity<String> eliminar(
            @PathVariable Integer idAsignatura,
            @PathVariable Integer idAsignaturaRequerida) {

        service.eliminar(idAsignatura, idAsignaturaRequerida);

        return ResponseEntity.ok(
                "Prerrequisito eliminado correctamente"
        );
    }
}
