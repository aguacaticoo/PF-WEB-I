
package edu.nova.student.controller;

import edu.nova.student.model.Solicitante;
import edu.nova.student.service.SolicitanteService;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/solicitantes")
public class SolicitanteController {

    private final SolicitanteService service;

    public SolicitanteController(SolicitanteService service) {
        this.service = service;
    }

    // LISTAR SOLICITANTES
    @GetMapping
    public List<Solicitante> listarSolicitantes() {
        return service.listarSolicitantes();
    }

    // REGISTRAR SOLICITANTE
    @PostMapping
    public ResponseEntity<String> crearSolicitante(
            @RequestBody Solicitante solicitante) {

        service.crearSolicitante(solicitante);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body("Solicitante registrado correctamente");
    }

    // BUSCAR SOLICITANTE
    @GetMapping("/{id}")
    public ResponseEntity<Solicitante> buscarSolicitante(
            @PathVariable Integer id) {

        Solicitante solicitante = service.buscarSolicitante(id);

        if (solicitante == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(solicitante);
    }

    // ACTUALIZAR DATOS
    @PutMapping("/{id}")
    public ResponseEntity<String> actualizarSolicitante(
            @PathVariable Integer id,
            @RequestBody Solicitante solicitante) {

        Solicitante existente = service.buscarSolicitante(id);

        if (existente == null) {
            return ResponseEntity.notFound().build();
        }

        solicitante.setIdSolicitante(id);
        service.actualizarSolicitante(solicitante);

        return ResponseEntity.ok(
            "Datos del solicitante actualizados correctamente"
        );
    }

    // ACTIVAR O DESACTIVAR SOLICITANTE
    @PatchMapping("/{id}/estado")
    public ResponseEntity<Map<String, String>> actualizarEstado(
            @PathVariable Integer id,
            @RequestParam String estado) {

        Solicitante existente = service.buscarSolicitante(id);

        if (existente == null) {
            return ResponseEntity.notFound().build();
        }

        if (!estado.equals("Activo") && !estado.equals("Inactivo")) {
            return ResponseEntity.badRequest().body(
                Map.of("mensaje", "Estado no válido")
            );
        }

        service.actualizarEstado(id, estado);

        return ResponseEntity.ok(
            Map.of("mensaje", "Estado del solicitante actualizado correctamente")
        );
    }
}
