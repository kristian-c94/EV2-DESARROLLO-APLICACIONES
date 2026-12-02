package com.duoc.proveedoresapi.service;

import com.duoc.proveedoresapi.model.Proveedor;
import com.duoc.proveedoresapi.repository.ProveedorRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProveedorService {

    private final ProveedorRepository repository;

    public ProveedorService(ProveedorRepository repository) {
        this.repository = repository;
    }

    public List<Proveedor> listar() {
        return repository.findAll();
    }

    public Optional<Proveedor> buscarPorId(Long id) {
        return repository.findById(id);
    }

    public Proveedor crear(Proveedor proveedor) {
        proveedor.setId(null);
        return repository.save(proveedor);
    }

    public Optional<Proveedor> actualizar(Long id, Proveedor datos) {
        return repository.findById(id).map(proveedor -> {
            proveedor.setNombre(datos.getNombre());
            proveedor.setCiudad(datos.getCiudad());
            proveedor.setTelefono(datos.getTelefono());
            return repository.save(proveedor);
        });
    }

    public boolean eliminar(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
