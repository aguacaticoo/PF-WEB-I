
package edu.nova.academic.service;

import edu.nova.academic.model.Evaluacion;
import edu.nova.academic.repository.EvaluacionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class EvaluacionService {

    private final EvaluacionRepository evaluacionRepository;

    public EvaluacionService(EvaluacionRepository evaluacionRepository) {
        this.evaluacionRepository = evaluacionRepository;
    }

    public List<Evaluacion> listarPorSeccion(Integer idSeccion) {
        if (idSeccion == null || idSeccion <= 0) {
            throw new IllegalArgumentException("El ID de sección no es válido.");
        }

        return evaluacionRepository.listarPorSeccion(idSeccion);
    }

    public void crear(Evaluacion evaluacion) {

        if (evaluacion == null) {
            throw new IllegalArgumentException("La evaluación es obligatoria.");
        }

        if (evaluacion.getIdSeccion() == null ||
            evaluacion.getIdSeccion() <= 0) {
            throw new IllegalArgumentException("Debe indicar una sección válida.");
        }

        if (evaluacion.getNombre() == null ||
            evaluacion.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }

        BigDecimal ponderacion = evaluacion.getPonderacion();
        BigDecimal notaMaxima = evaluacion.getNotaMaxima();

        if (ponderacion == null ||
            ponderacion.compareTo(BigDecimal.ZERO) <= 0 ||
            ponderacion.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException(
                "La ponderación debe estar entre 0 y 100."
            );
        }

        if (notaMaxima == null ||
            notaMaxima.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "La nota máxima debe ser mayor que cero."
            );
        }

        evaluacionRepository.crear(evaluacion);
    }
}
