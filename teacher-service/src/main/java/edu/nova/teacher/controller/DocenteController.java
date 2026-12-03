
package edu.nova.teacher.controller;

import edu.nova.teacher.model.Docente;
import edu.nova.teacher.service.DocenteService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/docentes")
@CrossOrigin(origins = "http://localhost:5173")
public class DocenteController {

    private final DocenteService service;

    public DocenteController(DocenteService service) {
        this.service = service;
    }

    @GetMapping
    public List<Docente> listarDocentes() {
        return service.listarDocentes();
    }

    @PostMapping
    public ResponseEntity<String> crearDocente(
            @RequestBody Docente docente) {

        service.crearDocente(docente);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body("Docente registrado correctamente");
    }

    @GetMapping("/{id}")
    public ResponseEntity<Docente> buscarDocente(
            @PathVariable Integer id) {

        Docente docente = service.buscarDocente(id);

        if (docente == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(docente);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> actualizarDocente(
            @PathVariable Integer id,
            @RequestBody Docente docente) {

        Docente existente = service.buscarDocente(id);

        if (existente == null) {
            return ResponseEntity.notFound().build();
        }

        docente.setIdDocente(id);
        service.actualizarDocente(docente);

        return ResponseEntity.ok(
            "Datos del docente actualizados correctamente"
        );
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<String> actualizarEstado(
            @PathVariable Integer id,
            @RequestParam String estado) {

        Docente existente = service.buscarDocente(id);

        if (existente == null) {
            return ResponseEntity.notFound().build();
        }

        if (!"Activo".equals(estado) &&
            !"Inactivo".equals(estado)) {

            return ResponseEntity.badRequest()
                .body("Estado no válido. Use Activo o Inactivo");
        }

        service.actualizarEstado(id, estado);

        return ResponseEntity.ok(
            "Estado del docente actualizado correctamente"
        );
    }

    // RETIRAR DOCENTE (BAJA LÓGICA)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> retirarDocente(
            @PathVariable Integer id) {

        Docente existente = service.buscarDocente(id);

        if (existente == null) {
            return ResponseEntity.notFound().build();
        }

        service.retirarDocente(id);

        return ResponseEntity.noContent().build();
    }
}
