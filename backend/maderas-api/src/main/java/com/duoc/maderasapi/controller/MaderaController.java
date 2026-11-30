package com.duoc.maderasapi.controller;

import com.duoc.maderasapi.model.Madera;
import com.duoc.maderasapi.service.MaderaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Endpoints REST del microservicio. La app móvil los consume con Retrofit.
@RestController
@RequestMapping("/api/maderas")
public class MaderaController {

    private final MaderaService service;

    public MaderaController(MaderaService service) {
        this.service = service;
    }

    // GET /api/maderas -> lista todas las maderas
    @GetMapping
    public List<Madera> listar() {
        return service.listar();
    }

    // GET /api/maderas/{id} -> una madera, o 404 si no existe
    @GetMapping("/{id}")
    public ResponseEntity<Madera> buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/maderas -> crea una madera y responde 201 Created
    @PostMapping
    public ResponseEntity<Madera> crear(@RequestBody Madera madera) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(madera));
    }

    // PUT /api/maderas/{id} -> actualiza, o 404 si no existe
    @PutMapping("/{id}")
    public ResponseEntity<Madera> actualizar(@PathVariable Long id, @RequestBody Madera madera) {
        return service.actualizar(id, madera)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/maderas/{id} -> elimina y responde 204 No Content, o 404 si no existe
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        return service.eliminar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
