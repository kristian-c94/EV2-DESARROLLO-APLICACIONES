package com.duoc.maderasapi.service;

import com.duoc.maderasapi.model.Madera;
import com.duoc.maderasapi.repository.MaderaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Prueba unitaria del servicio: se mockea el repositorio (Mockito),
// así no se necesita base de datos para probar la lógica.
@ExtendWith(MockitoExtension.class)
class MaderaServiceTest {

    @Mock
    private MaderaRepository repository;

    @InjectMocks
    private MaderaService service;

    @Test
    void listar_retornaLasMaderasDelRepositorio() {
        List<Madera> maderas = List.of(new Madera("Nogal", "Madera Dura", "Durable"));
        when(repository.findAll()).thenReturn(maderas);

        assertEquals(maderas, service.listar());
    }

    @Test
    void crear_ignoraElIdRecibidoYGuarda() {
        Madera nueva = new Madera("Raulí", "Madera Semidura", "Nativa");
        nueva.setId(99L); // aunque venga un id, lo debe asignar la base de datos
        when(repository.save(any(Madera.class))).thenAnswer(inv -> inv.getArgument(0));

        Madera guardada = service.crear(nueva);

        assertNull(guardada.getId());
        verify(repository).save(nueva);
    }

    @Test
    void actualizar_maderaExistente_cambiaLosDatos() {
        Madera existente = new Madera("Nogal", "Madera Dura", "Durable");
        existente.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any(Madera.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<Madera> resultado = service.actualizar(1L, new Madera("Nogal", "Madera Dura", "Muy durable"));

        assertTrue(resultado.isPresent());
        assertEquals("Muy durable", resultado.get().getDescripcion());
    }

    @Test
    void actualizar_maderaInexistente_retornaVacio() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertTrue(service.actualizar(99L, new Madera("x", "y", "z")).isEmpty());
        verify(repository, never()).save(any(Madera.class));
    }

    @Test
    void eliminar_maderaExistente_retornaTrueYBorra() {
        when(repository.existsById(1L)).thenReturn(true);

        assertTrue(service.eliminar(1L));
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_maderaInexistente_retornaFalseYNoBorra() {
        when(repository.existsById(99L)).thenReturn(false);

        assertFalse(service.eliminar(99L));
        verify(repository, never()).deleteById(any());
    }
}
