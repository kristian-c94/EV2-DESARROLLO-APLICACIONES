package com.duoc.maderasapi.repository;

import com.duoc.maderasapi.model.Madera;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Al extender JpaRepository, Spring genera solo los métodos
// findAll, findById, save, deleteById, existsById, count, etc.
@Repository
public interface MaderaRepository extends JpaRepository<Madera, Long> {
}
