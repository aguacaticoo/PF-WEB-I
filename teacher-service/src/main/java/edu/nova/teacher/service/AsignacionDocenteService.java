
package edu.nova.teacher.service;

import edu.nova.teacher.model.AsignacionDocente;
import edu.nova.teacher.repository.AsignacionDocenteRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AsignacionDocenteService {

    private final AsignacionDocenteRepository repository;

    public AsignacionDocenteService(
            AsignacionDocenteRepository repository) {
        this.repository = repository;
    }

    public List<AsignacionDocente> listar() {
        return repository.listar();
    }

    public void crear(AsignacionDocente asignacion) {
        repository.crear(asignacion);
    }

    public AsignacionDocente buscar(Integer id) {
        return repository.buscar(id);
    }

    public void actualizar(AsignacionDocente asignacion) {
        repository.actualizar(asignacion);
    }

    public void actualizarEstado(Integer id, String estado) {
        repository.actualizarEstado(id, estado);
    }
}
