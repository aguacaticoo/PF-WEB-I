
package edu.nova.academic.controller;

import edu.nova.academic.model.Facultad;
import edu.nova.academic.service.FacultadService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/facultades")
public class FacultadController {

    private final FacultadService service;

    public FacultadController(FacultadService service) {
        this.service = service;
    }

    @GetMapping
    public List<Facultad> listarFacultades() {
        return service.listarFacultades();
    }

    @PostMapping
    public ResponseEntity<String> crearFacultad(
            @RequestBody Facultad facultad) {

        service.crearFacultad(facultad);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body("Facultad registrada correctamente");
    }

    @GetMapping("/{id}")
    public ResponseEntity<Facultad> buscarFacultad(
            @PathVariable Integer id) {

        Facultad facultad = service.buscarFacultad(id);

        if (facultad == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(facultad);
    }
    @PutMapping("/{id}")
public ResponseEntity<String> actualizarFacultad(
        @PathVariable Integer id,
        @RequestBody Facultad facultad) {

    Facultad existente = service.buscarFacultad(id);

    if (existente == null) {
        return ResponseEntity.notFound().build();
    }

    facultad.setIdFacultad(id);
    service.actualizarFacultad(facultad);

    return ResponseEntity.ok("Facultad actualizada correctamente");
}
@PatchMapping("/{id}/estado")
public ResponseEntity<String> actualizarEstado(
        @PathVariable Integer id,
        @RequestParam String estado) {

    Facultad existente = service.buscarFacultad(id);

    if (existente == null) {
        return ResponseEntity.notFound().build();
    }

    if (!estado.equals("Activa") && !estado.equals("Inactiva")) {
        return ResponseEntity.badRequest()
                .body("Estado no válido. Use Activa o Inactiva");
    }

    service.actualizarEstado(id, estado);

    return ResponseEntity.ok("Estado de la facultad actualizado correctamente");
}
}
