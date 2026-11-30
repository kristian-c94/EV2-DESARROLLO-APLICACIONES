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
                    new Madera("Pino Insigne Tratado", "Madera Blanda / Estructural", "Alta resistencia a la humedad por autoclave. Ideal para fundaciones, tabiquería y estructuras en terrenos húmedos o lluviosos."),
                    new Madera("Roble Pellín", "Madera Dura", "Alta densidad y durabilidad natural inigualable. Recomendado para cimientos expuestos, pilotes y estructuras pesadas sobre terrenos arcillosos."),
                    new Madera("Eucalyptus Nitens", "Madera Semidura", "Gran resistencia mecánica y tracción. Muy utilizado en pisos, revestimientos y vigas maestras para construcciones en zonas de viento."),
                    new Madera("Coigüe Nativo", "Madera Semidura", "Excelente comportamiento estructural y acabado uniforme. Adecuado para techumbres, cerchas y tabiques en zonas de clima templado."),
                    new Madera("Raulí", "Madera Noble", "Estabilidad dimensional y gran belleza estética. Ideal para terminaciones finas, puertas, marcos y revestimientos interiores de alta gama.")
            ));
        }
    }
}
