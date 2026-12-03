
package edu.nova.academic.service;

import edu.nova.academic.model.EstudianteSeccionDTO;
import edu.nova.academic.repository.EstudianteSeccionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EstudianteSeccionService {

    private final EstudianteSeccionRepository repository;

    public EstudianteSeccionService(
        EstudianteSeccionRepository repository
    ) {
        this.repository = repository;
    }

    public List<EstudianteSeccionDTO> listarPorSeccion(
        Integer idSeccion
    ) {
        if (idSeccion == null || idSeccion <= 0) {
            throw new IllegalArgumentException(
                "El ID de sección no es válido."
            );
        }

        return repository.listarPorSeccion(idSeccion);
    }
}
