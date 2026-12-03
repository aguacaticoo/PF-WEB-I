
package edu.nova.academic.service;

import edu.nova.academic.repository.AsignacionDocenteRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AsignacionDocenteService {

    private final AsignacionDocenteRepository repository;

    public AsignacionDocenteService(
        AsignacionDocenteRepository repository
    ) {
        this.repository = repository;
    }

    public List<Map<String, Object>> listarSeccionesPorDocente(
        Integer idDocente
    ) {
        if (idDocente == null || idDocente <= 0) {
            throw new IllegalArgumentException(
                "El ID del docente no es válido."
            );
        }

        return repository.listarSeccionesPorDocente(idDocente);
    }
}
