
package edu.nova.academic.service;

import edu.nova.academic.model.PlanAsignatura;
import edu.nova.academic.repository.PlanAsignaturaRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlanAsignaturaService {

    private final PlanAsignaturaRepository repository;

    public PlanAsignaturaService(PlanAsignaturaRepository repository) {
        this.repository = repository;
    }

    public List<PlanAsignatura> listar() {
        return repository.listar();
    }

    public void agregar(PlanAsignatura planAsignatura) {
        repository.agregar(planAsignatura);
    }

    public void eliminar(Integer idPlan, Integer idAsignatura) {
        repository.eliminar(idPlan, idAsignatura);
    }
}
