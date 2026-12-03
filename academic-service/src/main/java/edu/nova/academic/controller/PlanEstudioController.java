
package edu.nova.academic.controller;
import edu.nova.academic.model.PensumDTO;
import edu.nova.academic.model.PlanEstudio;
import edu.nova.academic.service.PlanEstudioService;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/planes-estudio")
public class PlanEstudioController {

    private final PlanEstudioService service;

    public PlanEstudioController(PlanEstudioService service) {
        this.service = service;
    }

    @GetMapping
    public List<PlanEstudio> listarPlanes() {
        return service.listarPlanes();
    }

    @PostMapping
    public ResponseEntity<String> crearPlan(
            @RequestBody PlanEstudio plan) {

        service.crearPlan(plan);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Plan de estudio registrado correctamente");
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlanEstudio> buscarPlan(
            @PathVariable Integer id) {

        PlanEstudio plan = service.buscarPlan(id);

        if (plan == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(plan);
    }

@PutMapping("/{id}")
public ResponseEntity<String> actualizarPlan(
        @PathVariable Integer id,
        @RequestBody PlanEstudio plan) {

    PlanEstudio existente = service.buscarPlan(id);

    if (existente == null) {
        return ResponseEntity.notFound().build();
    }

    plan.setIdPlan(id);
    service.actualizarPlan(plan);

    return ResponseEntity.ok(
        "Plan de estudio actualizado correctamente"
    );
}

@PatchMapping("/{id}/estado")
public ResponseEntity<String> actualizarEstado(
        @PathVariable Integer id,
        @RequestParam String estado) {

    PlanEstudio existente = service.buscarPlan(id);

    if (existente == null) {
        return ResponseEntity.notFound().build();
    }

    if (!estado.equals("Activo") && !estado.equals("Inactivo")) {
        return ResponseEntity.badRequest()
                .body("Estado no valido. Use Activo o Inactivo");
    }

    service.actualizarEstado(id, estado);

    return ResponseEntity.ok(
            "Estado del plan de estudio actualizado correctamente"
    );
}

@GetMapping("/{id}/pensum")
public ResponseEntity<PensumDTO> obtenerPensum(
        @PathVariable Integer id) {

    PensumDTO pensum = service.obtenerPensum(id);

    if (pensum == null) {
        return ResponseEntity.notFound().build();
    }

    return ResponseEntity.ok(pensum);
}

}
