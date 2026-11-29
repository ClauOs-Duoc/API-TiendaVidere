package com.api.TiendaVidere.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.api.TiendaVidere.model.Categoria;
import com.api.TiendaVidere.repository.CategoriaRepository;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    @Test
    void listarCategorias_devuelveLasDelRepositorio() {
        when(categoriaRepository.findAll()).thenReturn(List.of(new Categoria(), new Categoria()));

        assertEquals(2, categoriaService.listarCategorias().size());
    }

    @Test
    void crearCategoria_nombreNuevo_laGuardaSinEspacios() {
        when(categoriaRepository.existsByNombreCategoriaIgnoreCase("Armas")).thenReturn(false);
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));

        Categoria creada = categoriaService.crearCategoria("  Armas ");

        assertEquals("Armas", creada.getNombreCategoria());
    }

    @Test
    void crearCategoria_nombreRepetido_lanzaExcepcion_yNoGuarda() {
        when(categoriaRepository.existsByNombreCategoriaIgnoreCase("Armas")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> categoriaService.crearCategoria("Armas"));

        verify(categoriaRepository, never()).save(any(Categoria.class));
    }

    @Test
    void eliminarCategoria_existente_laBorra() {
        when(categoriaRepository.existsById(1)).thenReturn(true);

        categoriaService.eliminarCategoria(1);

        verify(categoriaRepository).deleteById(1);
    }

    @Test
    void eliminarCategoria_inexistente_lanzaExcepcion_yNoBorra() {
        when(categoriaRepository.existsById(99)).thenReturn(false);

        assertThrows(NoSuchElementException.class, () -> categoriaService.eliminarCategoria(99));

        verify(categoriaRepository, never()).deleteById(99);
    }

    // Maldito tutorial de Reddit, tuve que rehacer esta mierda 4 veces
}