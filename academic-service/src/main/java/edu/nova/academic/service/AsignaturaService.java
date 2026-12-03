
package edu.nova.academic.service;

import edu.nova.academic.model.Asignatura;
import edu.nova.academic.repository.AsignaturaRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AsignaturaService {

    private final AsignaturaRepository repository;

    public AsignaturaService(AsignaturaRepository repository) {
        this.repository = repository;
    }

    public List<Asignatura> listarAsignaturas() {
        return repository.listarAsignaturas();
    }

    public void crearAsignatura(Asignatura asignatura) {
        repository.crearAsignatura(asignatura);
    }

    public Asignatura buscarAsignatura(Integer id) {
        return repository.buscarAsignatura(id);
    }

    public void actualizarAsignatura(Asignatura asignatura) {
        repository.actualizarAsignatura(asignatura);
    }

    public void actualizarEstado(Integer id, String estado) {
        repository.actualizarEstado(id, estado);
    }
}
