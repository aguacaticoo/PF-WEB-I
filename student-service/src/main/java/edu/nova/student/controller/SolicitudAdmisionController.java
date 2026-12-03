
package edu.nova.student.controller;

import edu.nova.student.model.SolicitudAdmision;
import edu.nova.student.service.SolicitudAdmisionService;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/solicitudes-admision")
@CrossOrigin(origins = "http://localhost:5173")
public class SolicitudAdmisionController {

    private final SolicitudAdmisionService service;

    public SolicitudAdmisionController(SolicitudAdmisionService service) {
        this.service = service;
    }

    @GetMapping
    public List<SolicitudAdmision> listarSolicitudes() {
        return service.listarSolicitudes();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SolicitudAdmision> buscarSolicitud(
            @PathVariable Integer id) {

        SolicitudAdmision solicitud = service.buscarSolicitud(id);

        if (solicitud == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(solicitud);
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<Map<String, String>> actualizarEstado(
            @PathVariable Integer id,
            @RequestParam String estado,
            @RequestParam(required = false) String observaciones) {

        SolicitudAdmision solicitud = service.buscarSolicitud(id);

        if (solicitud == null) {
            return ResponseEntity.notFound().build();
        }

        service.actualizarEstado(id, estado, observaciones);

        return ResponseEntity.ok(
            Map.of("mensaje", "Estado de solicitud actualizado correctamente")
        );
    }
}
