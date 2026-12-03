
package edu.nova.academic.service;

import edu.nova.academic.model.Facultad;
import edu.nova.academic.repository.FacultadRepository;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class FacultadService {

    private final FacultadRepository repository;

    public FacultadService(FacultadRepository repository) {
        this.repository = repository;
    }

    public List<Facultad> listarFacultades() {
        return repository.listarFacultades();
    }

    public void crearFacultad(Facultad facultad) {
        repository.crearFacultad(facultad);
    }

    public Facultad buscarFacultad(Integer idFacultad) {
        return repository.buscarFacultad(idFacultad);
    }
    public void actualizarFacultad(Facultad facultad) {
    repository.actualizarFacultad(facultad);
}
public void actualizarEstado(Integer idFacultad, String estado) {
    repository.actualizarEstado(idFacultad, estado);
}
}
