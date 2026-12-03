
package edu.nova.student.controller;

import edu.nova.student.model.Estudiante;
import edu.nova.student.service.EstudianteService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/estudiantes")
@CrossOrigin(origins = "*")
public class EstudianteController {

    private final EstudianteService estudianteService;

    public EstudianteController(EstudianteService estudianteService) {
        this.estudianteService = estudianteService;
    }

    // LISTAR ESTUDIANTES
    @GetMapping
    public ResponseEntity<List<Estudiante>> listarEstudiantes() {
        return ResponseEntity.ok(
            estudianteService.listarEstudiantes()
        );
    }

    // BUSCAR ESTUDIANTE POR ID
    @GetMapping("/{id}")
    public ResponseEntity<Estudiante> buscarEstudiante(
            @PathVariable Integer id) {

        Estudiante estudiante =
            estudianteService.buscarEstudiante(id);

        if (estudiante == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(estudiante);
    }

    // CREAR ESTUDIANTE
    @PostMapping
    public ResponseEntity<Map<String, String>> crearEstudiante(
            @RequestBody Map<String, Integer> datos) {

        Integer idSolicitud = datos.get("idSolicitud");

        if (idSolicitud == null) {
            return ResponseEntity.badRequest().build();
        }

        String matricula =
            estudianteService.crearEstudiante(idSolicitud);

        return ResponseEntity.ok(
            Map.of("matricula", matricula)
        );
    }

    // ACTUALIZAR ESTADO
    @PutMapping("/{id}/estado")
    public ResponseEntity<?> actualizarEstado(
            @PathVariable Integer id,
            @RequestBody Map<String, String> datos) {

        String estado = datos.get("estado");

        if (estado == null ||
            !List.of("Activo", "Inactivo", "Graduado", "Retirado")
                .contains(estado)) {

            return ResponseEntity.badRequest()
                .body("Estado no válido. Use Activo, Inactivo, Graduado o Retirado");
        }

        Estudiante existente =
            estudianteService.buscarEstudiante(id);

        if (existente == null) {
            return ResponseEntity.notFound().build();
        }

        estudianteService.actualizarEstado(id, estado);

        return ResponseEntity.noContent().build();
    }

    // RETIRAR ESTUDIANTE (BAJA LÓGICA)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> retirarEstudiante(
            @PathVariable Integer id) {

        Estudiante existente =
            estudianteService.buscarEstudiante(id);

        if (existente == null) {
            return ResponseEntity.notFound().build();
        }

        estudianteService.retirarEstudiante(id);

        return ResponseEntity.noContent().build();
    }
}
