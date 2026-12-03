
package edu.nova.teacher.service;

import edu.nova.teacher.model.Docente;
import edu.nova.teacher.repository.DocenteRepository;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class DocenteService {

    private final DocenteRepository repository;

    public DocenteService(DocenteRepository repository) {
        this.repository = repository;
    }

    public List<Docente> listarDocentes() {
        return repository.listarDocentes();
    }

    public void crearDocente(Docente docente) {
        repository.crearDocente(docente);
    }

    public Docente buscarDocente(Integer idDocente) {
        return repository.buscarDocente(idDocente);
    }

    public void actualizarDocente(Docente docente) {
        repository.actualizarDocente(docente);
    }

    public void actualizarEstado(Integer idDocente, String estado) {
        repository.actualizarEstado(idDocente, estado);
    }

    public void retirarDocente(Integer idDocente) {
        repository.retirarDocente(idDocente);
    }
}
