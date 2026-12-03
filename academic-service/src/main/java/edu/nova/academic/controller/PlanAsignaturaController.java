
package edu.nova.academic.controller;

import edu.nova.academic.model.PlanAsignatura;
import edu.nova.academic.service.PlanAsignaturaService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/plan-asignaturas")
public class PlanAsignaturaController {

    private final PlanAsignaturaService service;

    public PlanAsignaturaController(PlanAsignaturaService service) {
        this.service = service;
    }

    @GetMapping
    public List<PlanAsignatura> listar() {
        return service.listar();
    }

    @PostMapping
    public ResponseEntity<String> agregar(
            @RequestBody PlanAsignatura planAsignatura) {

        service.agregar(planAsignatura);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Asignatura agregada al plan correctamente");
    }

    @DeleteMapping("/{idPlan}/{idAsignatura}")
    public ResponseEntity<String> eliminar(
            @PathVariable Integer idPlan,
            @PathVariable Integer idAsignatura) {

        service.eliminar(idPlan, idAsignatura);

        return ResponseEntity.ok(
                "Asignatura eliminada del plan correctamente"
        );
    }
}
