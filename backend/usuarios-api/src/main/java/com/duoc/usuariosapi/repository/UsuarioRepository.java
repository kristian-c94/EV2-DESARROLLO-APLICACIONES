package com.duoc.usuariosapi.repository;

import com.duoc.usuariosapi.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Spring genera la consulta a partir del nombre del método
    Optional<Usuario> findByUserIgnoreCase(String user);

    boolean existsByUserIgnoreCase(String user);
}
