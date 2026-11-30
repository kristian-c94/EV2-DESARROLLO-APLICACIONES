package com.duoc.maderasapi.config;

import com.duoc.maderasapi.model.Madera;
import com.duoc.maderasapi.repository.MaderaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// Carga las maderas iniciales la primera vez que arranca (solo si la tabla está vacía)
@Component
public class DataLoader implements CommandLineRunner {

    private final MaderaRepository repository;

    public DataLoader(MaderaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.saveAll(List.of(
                    new Madera("Nogal Americano", "Madera Dura", "Excelente durabilidad y acabado elegante"),
                    new Madera("Pino Silvestre", "Madera Blanda", "Fácil trabajo, ideal para carpintería general"),
                    new Madera("Roble Blanco", "Madera Dura", "Resistente a la humedad y de gran densidad"),
                    new Madera("Cerezo", "Madera Semidura", "Tono rojizo único y pulido suave")
            ));
        }
    }
}
