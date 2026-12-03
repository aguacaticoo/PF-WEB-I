
package edu.nova.student.service;

import edu.nova.student.model.Estudiante;
import edu.nova.student.repository.EstudianteRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;

@Service
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;

    public EstudianteService(EstudianteRepository estudianteRepository) {
        this.estudianteRepository = estudianteRepository;
    }

    public List<Estudiante> listarEstudiantes() {
        return estudianteRepository.listarEstudiantes();
    }

    public String crearEstudiante(Integer idSolicitud) {

        LocalDate fechaIngreso = LocalDate.now();

        String matricula = String.format(
            "%d-%06d",
            Year.now().getValue(),
            idSolicitud
        );

        estudianteRepository.crearEstudiante(
            idSolicitud,
            matricula,
            fechaIngreso
        );

        return matricula;
    }

    // BUSCAR ESTUDIANTE POR ID
public Estudiante buscarEstudiante(Integer idEstudiante) {
    return estudianteRepository.buscarEstudiante(idEstudiante);
}
// ACTUALIZAR ESTADO DEL ESTUDIANTE
public void actualizarEstado(Integer idEstudiante, String estado) {
    estudianteRepository.actualizarEstado(idEstudiante, estado);
}

// RETIRAR ESTUDIANTE
public void retirarEstudiante(Integer idEstudiante) {
    estudianteRepository.retirarEstudiante(idEstudiante);
}


}
