
package edu.nova.schedule.controller;

import edu.nova.schedule.model.Edificio;
import edu.nova.schedule.service.EdificioService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/edificios")
public class EdificioController {

    private final EdificioService edificioService;

    public EdificioController(EdificioService edificioService) {
        this.edificioService = edificioService;
    }

    // LISTAR EDIFICIOS
    @GetMapping
    public List<Edificio> listar() {
        return edificioService.listar();
    }

    // CREAR EDIFICIO
    @PostMapping
    public ResponseEntity<String> crear(
            @RequestBody Edificio edificio) {

        edificioService.crear(edificio);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Edificio creado correctamente");
    }

    // BUSCAR EDIFICIO POR ID
    @GetMapping("/{id}")
    public ResponseEntity<Edificio> buscar(
            @PathVariable Integer id) {

        Edificio edificio = edificioService.buscar(id);

        if (edificio == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(edificio);
    }

    // ACTUALIZAR EDIFICIO
    @PutMapping("/{id}")
    public ResponseEntity<String> actualizar(
            @PathVariable Integer id,
            @RequestBody Edificio edificio) {

        if (edificioService.buscar(id) == null) {
            return ResponseEntity.notFound().build();
        }

        edificioService.actualizar(id, edificio);

        return ResponseEntity.ok(
                "Edificio actualizado correctamente"
        );
    }
}
