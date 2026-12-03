
package edu.nova.student.service;

import edu.nova.student.model.SolicitudAdmision;
import edu.nova.student.repository.SolicitudAdmisionRepository;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class SolicitudAdmisionService {

    private final SolicitudAdmisionRepository repository;

    public SolicitudAdmisionService(SolicitudAdmisionRepository repository) {
        this.repository = repository;
    }

    public List<SolicitudAdmision> listarSolicitudes() {
        return repository.listarSolicitudes();
    }

    public SolicitudAdmision buscarSolicitud(Integer idSolicitud) {
        return repository.buscarSolicitud(idSolicitud);
    }

public void actualizarEstado(
        Integer idSolicitud,
        String estado,
        String observaciones) {

    repository.actualizarEstado(
        idSolicitud,
        estado,
        observaciones
    );
}

}
