
package edu.nova.schedule.service;

import edu.nova.schedule.model.Seccion;
import edu.nova.schedule.repository.SeccionRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SeccionService {

    private final SeccionRepository repository;

    public SeccionService(SeccionRepository repository) {
        this.repository = repository;
    }

    public List<Seccion> listar() {
        return repository.listar();
    }

    public void crear(Seccion seccion) {
        repository.crear(seccion);
    }

    public Seccion buscar(Integer id) {
        return repository.buscar(id);
    }

    public void actualizar(Seccion seccion) {
        repository.actualizar(seccion);
    }

    public void actualizarEstado(Integer id, String estado) {
        repository.actualizarEstado(id, estado);
    }
}
