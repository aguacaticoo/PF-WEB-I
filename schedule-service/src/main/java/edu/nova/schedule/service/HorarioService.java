
package edu.nova.schedule.service;

import edu.nova.schedule.model.Horario;
import edu.nova.schedule.model.HorarioDetalle;
import edu.nova.schedule.repository.HorarioRepository;
import edu.nova.schedule.model.EstudianteSeccion;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HorarioService {

    private final HorarioRepository repository;

    public HorarioService(HorarioRepository repository) {
        this.repository = repository;
    }

    // CRUD original

    public List<Horario> listar() {
        return repository.listar();
    }

    public void crear(Horario horario) {
        repository.crear(horario);
    }

    public Horario buscar(Integer id) {
        return repository.buscar(id);
    }

    public void actualizar(Horario horario) {
        repository.actualizar(horario);
    }

    public void eliminar(Integer id) {
        repository.eliminar(id);
    }

    // Consultas del calendario semanal

    public List<HorarioDetalle> listarPorEstudiante(Integer idEstudiante) {
        return repository.listarPorEstudiante(idEstudiante);
    }

    public List<HorarioDetalle> listarPorDocente(Integer idDocente) {
        return repository.listarPorDocente(idDocente);

    }

public List<EstudianteSeccion> listarEstudiantesPorSeccion(
        Integer idSeccion) {

    return repository.listarEstudiantesPorSeccion(idSeccion);
}
}
