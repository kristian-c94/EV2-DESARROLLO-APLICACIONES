package com.duoc.usuariosapi.service;

import com.duoc.usuariosapi.model.Usuario;
import com.duoc.usuariosapi.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    public List<Usuario> listar() {
        return repository.findAll();
    }

    public Optional<Usuario> buscarPorId(Long id) {
        return repository.findById(id);
    }

    // Devuelve vacío si el nombre de usuario ya está registrado
    public Optional<Usuario> registrar(Usuario usuario) {
        if (repository.existsByUserIgnoreCase(usuario.getUser())) {
            return Optional.empty();
        }
        usuario.setId(null);
        return Optional.of(repository.save(usuario));
    }

    // Devuelve el usuario solo si existe y la contraseña coincide
    public Optional<Usuario> login(String user, String contrasenia) {
        return repository.findByUserIgnoreCase(user)
                .filter(usuario -> usuario.getContrasenia().equals(contrasenia));
    }

    public Optional<Usuario> actualizar(Long id, Usuario datos) {
        return repository.findById(id).map(usuario -> {
            usuario.setNombre(datos.getNombre());
            usuario.setApellido(datos.getApellido());
            usuario.setCorreo(datos.getCorreo());
            usuario.setContrasenia(datos.getContrasenia());
            return repository.save(usuario);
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
