
package edu.nova.academic.service;

import edu.nova.academic.model.Prerrequisito;
import edu.nova.academic.repository.PrerrequisitoRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PrerrequisitoService {

    private final PrerrequisitoRepository repository;

    public PrerrequisitoService(PrerrequisitoRepository repository) {
        this.repository = repository;
    }

    public List<Prerrequisito> listar() {
        return repository.listar();
    }

    public void agregar(Prerrequisito prerrequisito) {
        repository.agregar(prerrequisito);
    }

    public void eliminar(Integer idAsignatura,
                         Integer idAsignaturaRequerida) {
        repository.eliminar(idAsignatura, idAsignaturaRequerida);
    }
}
