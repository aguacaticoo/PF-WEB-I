package edu.nova.academic.service;

import edu.nova.academic.model.Calificacion;
import edu.nova.academic.repository.CalificacionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class CalificacionService {

    private final CalificacionRepository calificacionRepository;

    public CalificacionService(CalificacionRepository calificacionRepository) {
        this.calificacionRepository = calificacionRepository;
    }

    public List<Calificacion> listarPorDetalle(Integer idDetalle) {
        validarId(idDetalle, "inscripción");
        return calificacionRepository.listarPorDetalle(idDetalle);
    }

    public List<Calificacion> listarPorEvaluacion(Integer idEvaluacion) {
        validarId(idEvaluacion, "evaluación");
        return calificacionRepository.listarPorEvaluacion(idEvaluacion);
    }

    public List<Map<String, Object>> listarEstudiantesPorSeccion(Integer idSeccion) {
        validarId(idSeccion, "sección");
        return calificacionRepository.listarEstudiantesPorSeccion(idSeccion);
    }

    public void registrar(Calificacion calificacion) {
        if (calificacion == null) throw new IllegalArgumentException("La calificación es obligatoria.");
        validarId(calificacion.getIdDetalle(), "inscripción");
        validarId(calificacion.getIdEvaluacion(), "evaluación");
        validarNota(calificacion.getNotaObtenida());
        calificacionRepository.registrar(calificacion);
    }

    public void actualizar(Calificacion calificacion) {
        if (calificacion == null) throw new IllegalArgumentException("La calificación es obligatoria.");
        validarId(calificacion.getIdCalificacion(), "calificación");
        validarNota(calificacion.getNotaObtenida());
        calificacionRepository.actualizar(calificacion);
    }

    public void eliminar(Integer idCalificacion) {
        validarId(idCalificacion, "calificación");
        calificacionRepository.eliminar(idCalificacion);
    }

    private void validarId(Integer id, String campo) {
        if (id == null || id <= 0) throw new IllegalArgumentException("El ID de " + campo + " no es válido.");
    }

    private void validarNota(BigDecimal nota) {
        if (nota == null) throw new IllegalArgumentException("Debe introducir una nota.");
        if (nota.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("La nota no puede ser negativa.");
    }
}
