
package edu.nova.schedule.controller;

import edu.nova.schedule.model.EstudianteSeccion;
import edu.nova.schedule.model.Horario;
import edu.nova.schedule.model.HorarioDetalle;
import edu.nova.schedule.service.HorarioService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/horarios")
@CrossOrigin(origins = "http://localhost:5173")
public class HorarioController {

    private final HorarioService service;

    public HorarioController(HorarioService service) {
        this.service = service;
    }

    // CRUD ORIGINAL

    @GetMapping
    public List<Horario> listar() {
        return service.listar();
    }

    @PostMapping
    public ResponseEntity<String> crear(@RequestBody Horario horario) {
        service.crear(horario);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Horario registrado correctamente");
    }

    @GetMapping("/{id}")
    public ResponseEntity<Horario> buscar(@PathVariable Integer id) {
        Horario horario = service.buscar(id);

        if (horario == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(horario);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> actualizar(
            @PathVariable Integer id,
            @RequestBody Horario horario) {

        if (service.buscar(id) == null) {
            return ResponseEntity.notFound().build();
        }

        horario.setIdHorario(id);
        service.actualizar(horario);

        return ResponseEntity.ok(
                "Horario actualizado correctamente"
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminar(@PathVariable Integer id) {
        if (service.buscar(id) == null) {
            return ResponseEntity.notFound().build();
        }

        service.eliminar(id);

        return ResponseEntity.ok(
                "Horario eliminado correctamente"
        );
    }

    // HORARIO SEMANAL ESTUDIANTE

    @GetMapping("/estudiante/{idEstudiante}")
    public ResponseEntity<List<HorarioDetalle>> horarioEstudiante(
            @PathVariable Integer idEstudiante) {

        return ResponseEntity.ok(
                service.listarPorEstudiante(idEstudiante)
        );
    }

    // HORARIO SEMANAL DOCENTE

    @GetMapping("/docente/{idDocente}")
    public ResponseEntity<List<HorarioDetalle>> horarioDocente(
            @PathVariable Integer idDocente) {

        return ResponseEntity.ok(
                service.listarPorDocente(idDocente)
        );
    }

    // ESTUDIANTES POR SECCIÓN

    @GetMapping("/seccion/{idSeccion}/estudiantes")
    public ResponseEntity<List<EstudianteSeccion>> estudiantesPorSeccion(
            @PathVariable Integer idSeccion) {

        return ResponseEntity.ok(
                service.listarEstudiantesPorSeccion(idSeccion)
        );
    }
}
