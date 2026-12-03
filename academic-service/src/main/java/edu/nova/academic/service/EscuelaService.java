
package edu.nova.academic.service;

import edu.nova.academic.model.Escuela;
import edu.nova.academic.repository.EscuelaRepository;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class EscuelaService {

    private final EscuelaRepository repository;

    public EscuelaService(EscuelaRepository repository) {
        this.repository = repository;
    }

    public List<Escuela> listarEscuelas() {
        return repository.listarEscuelas();
    }

    public void crearEscuela(Escuela escuela) {
        repository.crearEscuela(escuela);
    }

    public Escuela buscarEscuela(Integer id) {
        return repository.buscarEscuela(id);
    }
    public void actualizarEscuela(Escuela escuela) {
    repository.actualizarEscuela(escuela);
}
public void actualizarEstado(Integer idEscuela, String estado) {
    repository.actualizarEstado(idEscuela, estado);
}
}
