
package edu.nova.schedule.controller;

import edu.nova.schedule.model.RecintoUbicacion;
import edu.nova.schedule.service.RecintoUbicacionService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recintos")
@CrossOrigin(origins = "http://localhost:5173")
public class RecintoUbicacionController {

    private final RecintoUbicacionService service;

    public RecintoUbicacionController(
            RecintoUbicacionService service) {

        this.service = service;
    }

    // LISTAR TODOS
    @GetMapping
    public List<RecintoUbicacion> listar() {
        return service.listar();
    }

    // BUSCAR POR ID
    @GetMapping("/{id}")
    public ResponseEntity<RecintoUbicacion> buscar(
            @PathVariable Integer id) {

        RecintoUbicacion recinto = service.buscar(id);

        if (recinto == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(recinto);
    }

    // CREAR
    @PostMapping
    public ResponseEntity<String> crear(
            @RequestBody RecintoUbicacion recinto) {

        service.crear(recinto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Recinto registrado correctamente");
    }

    // ACTUALIZAR
    @PutMapping("/{id}")
    public ResponseEntity<String> actualizar(
            @PathVariable Integer id,
            @RequestBody RecintoUbicacion recinto) {

        if (service.buscar(id) == null) {
            return ResponseEntity.notFound().build();
        }

        recinto.setIdRecinto(id);
        service.actualizar(recinto);

        return ResponseEntity.ok(
            "Recinto actualizado correctamente"
        );
    }

    // CAMBIAR ESTADO
    @PatchMapping("/{id}/estado")
    public ResponseEntity<String> actualizarEstado(
            @PathVariable Integer id,
            @RequestParam String estado) {

        if (service.buscar(id) == null) {
            return ResponseEntity.notFound().build();
        }

        service.actualizarEstado(id, estado);

        return ResponseEntity.ok(
            "Estado del recinto actualizado correctamente"
        );
    }

    // UBICACIONES PARA EL MAPA
    @GetMapping("/ubicaciones")
    public List<RecintoUbicacion> listarUbicaciones() {
        return service.listarUbicaciones();
    }
}
