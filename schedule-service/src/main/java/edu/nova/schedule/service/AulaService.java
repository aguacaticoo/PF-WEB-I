package edu.nova.schedule.service;

import edu.nova.schedule.model.Aula;
import edu.nova.schedule.repository.AulaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AulaService {

    private final AulaRepository aulaRepository;

    public AulaService(AulaRepository aulaRepository) {
        this.aulaRepository = aulaRepository;
    }

    public List<Aula> listar() {
        return aulaRepository.listar();
    }

    public void crear(Aula aula) {
        aulaRepository.crear(aula);
    }

    public Aula buscar(Integer id) {
        return aulaRepository.buscar(id);
    }

    public void actualizar(Integer id, Aula aula) {
        aulaRepository.actualizar(id, aula);
    }

    public void actualizarEstado(Integer id, String estado) {
        aulaRepository.actualizarEstado(id, estado);
    }
}
