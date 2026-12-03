
package edu.nova.academic.service;
import edu.nova.academic.model.PensumDTO;

import edu.nova.academic.model.PlanEstudio;
import edu.nova.academic.repository.PlanEstudioRepository;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class PlanEstudioService {

    private final PlanEstudioRepository repository;

    public PlanEstudioService(PlanEstudioRepository repository) {
        this.repository = repository;
    }

    public List<PlanEstudio> listarPlanes() {
        return repository.listarPlanes();
    }

    public void crearPlan(PlanEstudio plan) {
        repository.crearPlan(plan);
    }

    public PlanEstudio buscarPlan(Integer id) {
        return repository.buscarPlan(id);
    }
    public void actualizarPlan(PlanEstudio plan) {
    repository.actualizarPlan(plan);
}
public void actualizarEstado(Integer idPlan, String estado) {
    repository.actualizarEstado(idPlan, estado);
}
public PensumDTO obtenerPensum(Integer idPlan) {
    return repository.obtenerPensum(idPlan);
}


}
