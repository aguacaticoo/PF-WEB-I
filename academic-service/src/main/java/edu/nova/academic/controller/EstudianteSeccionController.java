
package edu.nova.academic.controller;

import edu.nova.academic.model.EstudianteSeccionDTO;
import edu.nova.academic.service.EstudianteSeccionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/estudiantes-seccion")
@CrossOrigin(origins = "http://localhost:5173")
public class EstudianteSeccionController {

    private final EstudianteSeccionService service;

    public EstudianteSeccionController(
        EstudianteSeccionService service
    ) {
        this.service = service;
    }

    @GetMapping("/seccion/{idSeccion}")
    public ResponseEntity<List<EstudianteSeccionDTO>> listarPorSeccion(
        @PathVariable Integer idSeccion
    ) {
        return ResponseEntity.ok(
            service.listarPorSeccion(idSeccion)
        );
    }
}
