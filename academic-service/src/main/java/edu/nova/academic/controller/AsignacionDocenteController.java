
package edu.nova.academic.controller;

import edu.nova.academic.service.AsignacionDocenteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/asignaciones")
@CrossOrigin(origins = "http://localhost:5173")
public class AsignacionDocenteController {

    private final AsignacionDocenteService service;

    public AsignacionDocenteController(
        AsignacionDocenteService service
    ) {
        this.service = service;
    }

    @GetMapping("/docente/{idDocente}")
    public ResponseEntity<List<Map<String, Object>>> listarSecciones(
        @PathVariable Integer idDocente
    ) {
        return ResponseEntity.ok(
            service.listarSeccionesPorDocente(idDocente)
        );
    }
}
