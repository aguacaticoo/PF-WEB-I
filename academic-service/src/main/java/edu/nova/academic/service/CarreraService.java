
package edu.nova.academic.service;

import edu.nova.academic.model.Carrera;
import edu.nova.academic.repository.CarreraRepository;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class CarreraService {

    private final CarreraRepository repository;

    public CarreraService(CarreraRepository repository) {
        this.repository = repository;
    }

    public List<Carrera> listarCarreras() {
        return repository.listarCarreras();
    }

    public void crearCarrera(Carrera carrera) {
        repository.crearCarrera(carrera);
    }

    public Carrera buscarCarrera(Integer id) {
        return repository.buscarCarrera(id);
    }

    public void actualizarCarrera(Carrera carrera) {
    repository.actualizarCarrera(carrera);
}
public void actualizarEstado(Integer idCarrera, String estado) {
    repository.actualizarEstado(idCarrera, estado);
}
}
