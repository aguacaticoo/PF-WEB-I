
package edu.nova.academic.controller;

import edu.nova.academic.model.Carrera;
import edu.nova.academic.service.CarreraService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carreras")
@CrossOrigin(origins = "http://localhost:5173")
public class CarreraController {

    private final CarreraService service;

    public CarreraController(CarreraService service) {
        this.service = service;
    }

    @GetMapping
    public List<Carrera> listarCarreras() {
        return service.listarCarreras();
    }

    @PostMapping
    public ResponseEntity<String> crearCarrera(
            @RequestBody Carrera carrera) {

        service.crearCarrera(carrera);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Carrera registrada correctamente");
    }

    @GetMapping("/{id}")
    public ResponseEntity<Carrera> buscarCarrera(
            @PathVariable Integer id) {

        Carrera carrera = service.buscarCarrera(id);

        if (carrera == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(carrera);
    }

@PutMapping("/{id}")
public ResponseEntity<String> actualizarCarrera(
        @PathVariable Integer id,
        @RequestBody Carrera carrera) {

    Carrera existente = service.buscarCarrera(id);

    if (existente == null) {
        return ResponseEntity.notFound().build();
    }

    carrera.setIdCarrera(id);
    service.actualizarCarrera(carrera);

    return ResponseEntity.ok("Carrera actualizada correctamente");
}

@PatchMapping("/{id}/estado")
public ResponseEntity<String> actualizarEstado(
        @PathVariable Integer id,
        @RequestParam String estado) {

    Carrera existente = service.buscarCarrera(id);

    if (existente == null) {
        return ResponseEntity.notFound().build();
    }

    if (!estado.equals("Activa") && !estado.equals("Inactiva")) {
        return ResponseEntity.badRequest()
                .body("Estado no valido. Use Activa o Inactiva");
    }

    service.actualizarEstado(id, estado);

    return ResponseEntity.ok(
            "Estado de la carrera actualizado correctamente"
    );
}

}
