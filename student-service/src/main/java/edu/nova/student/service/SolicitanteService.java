
package edu.nova.student.service;

import edu.nova.student.model.Solicitante;
import edu.nova.student.repository.SolicitanteRepository;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class SolicitanteService {

    private final SolicitanteRepository repository;

    public SolicitanteService(SolicitanteRepository repository) {
        this.repository = repository;
    }

    public List<Solicitante> listarSolicitantes() {
        return repository.listarSolicitantes();
    }

    public void crearSolicitante(Solicitante solicitante) {
        repository.crearSolicitante(solicitante);
    }

    public Solicitante buscarSolicitante(Integer idSolicitante) {
        return repository.buscarSolicitante(idSolicitante);
    }

    public void actualizarSolicitante(Solicitante solicitante) {
        repository.actualizarSolicitante(solicitante);
    }

    public void actualizarEstado(Integer idSolicitante, String estado) {
        repository.actualizarEstado(idSolicitante, estado);
    }
}
