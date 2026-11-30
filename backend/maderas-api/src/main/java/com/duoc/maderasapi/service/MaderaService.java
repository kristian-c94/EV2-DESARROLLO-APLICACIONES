package com.duoc.maderasapi.service;

import com.duoc.maderasapi.model.Madera;
import com.duoc.maderasapi.repository.MaderaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

// Capa de lógica de negocio: el controlador llama al servicio y el servicio al repositorio
@Service
public class MaderaService {

    private final MaderaRepository repository;

    // Spring inyecta el repositorio por el constructor
    public MaderaService(MaderaRepository repository) {
        this.repository = repository;
    }

    public List<Madera> listar() {
        return repository.findAll();
    }

    public Optional<Madera> buscarPorId(Long id) {
        return repository.findById(id);
    }

    public Madera crear(Madera madera) {
        madera.setId(null); // el id lo asigna la base de datos
        return repository.save(madera);
    }

    // Devuelve vacío si la madera no existe
    public Optional<Madera> actualizar(Long id, Madera datos) {
        return repository.findById(id).map(madera -> {
            madera.setNombre(datos.getNombre());
            madera.setTipo(datos.getTipo());
            madera.setDescripcion(datos.getDescripcion());
            return repository.save(madera);
        });
    }

    // Devuelve false si la madera no existe
    public boolean eliminar(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
