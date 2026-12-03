
package edu.nova.schedule.service;

import edu.nova.schedule.model.RecintoUbicacion;
import edu.nova.schedule.repository.RecintoUbicacionRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecintoUbicacionService {

    private final RecintoUbicacionRepository repository;

    public RecintoUbicacionService(
            RecintoUbicacionRepository repository) {

        this.repository = repository;
    }

    // LISTAR
    public List<RecintoUbicacion> listar() {
        return repository.listar();
    }

    // LISTAR UBICACIONES PARA EL MAPA
    public List<RecintoUbicacion> listarUbicaciones() {
        return repository.listarUbicaciones();
    }

    // BUSCAR
    public RecintoUbicacion buscar(Integer id) {
        return repository.buscar(id);
    }

    // CREAR
    public void crear(RecintoUbicacion recinto) {
        repository.crear(recinto);
    }

    // ACTUALIZAR
    public void actualizar(RecintoUbicacion recinto) {
        repository.actualizar(recinto);
    }

    // CAMBIAR ESTADO
    public void actualizarEstado(Integer id, String estado) {

        if (!"Activo".equals(estado)
                && !"Inactivo".equals(estado)) {

            throw new IllegalArgumentException(
                "El estado debe ser Activo o Inactivo"
            );
        }

        repository.actualizarEstado(id, estado);
    }
}
