package edu.nova.schedule.service;

import edu.nova.schedule.model.Edificio;
import edu.nova.schedule.repository.EdificioRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EdificioService {

    private final EdificioRepository edificioRepository;

    public EdificioService(EdificioRepository edificioRepository) {
        this.edificioRepository = edificioRepository;
    }

    public List<Edificio> listar() {
        return edificioRepository.listar();
    }

    public void crear(Edificio edificio) {
        edificioRepository.crear(edificio);
    }

    public Edificio buscar(Integer id) {
        return edificioRepository.buscar(id);
    }

    public void actualizar(Integer id, Edificio edificio) {
        edificioRepository.actualizar(id, edificio);
    }
}