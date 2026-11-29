package com.api.TiendaVidere.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.api.TiendaVidere.model.Categoria;
import com.api.TiendaVidere.model.Producto;
import com.api.TiendaVidere.repository.CategoriaRepository;
import com.api.TiendaVidere.repository.ProductoRepository;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ProductoService productoService;

    private Producto crearProducto(Integer id, String nombre) {
        Producto producto = new Producto();
        producto.setIdProducto(id);
        producto.setNombreProducto(nombre);
        producto.setStock(10);
        producto.setPrecio(100);
        return producto;
    }

    private Categoria crearCategoria(Integer id, String nombre) {
        Categoria categoria = new Categoria();
        categoria.setIdCategoria(id);
        categoria.setNombreCategoria(nombre);
        return categoria;
    }

    @Test
    void listarProductos_devuelveTodosLosProductos() {
        when(productoRepository.findAll())
            .thenReturn(List.of(crearProducto(1, "Poción"), crearProducto(2, "Libro")));

        List<Producto> resultado = productoService.listarProductos();

        assertEquals(2, resultado.size());
        verify(productoRepository).findAll();
    }

    @Test
    void buscarProductoPorId_existente_devuelveElProducto() {
        Producto producto = crearProducto(1, "Poción");
        when(productoRepository.findById(1)).thenReturn(Optional.of(producto));

        Producto resultado = productoService.buscarProductoPorId(1);

        assertEquals("Poción", resultado.getNombreProducto());
    }

    @Test
    void buscarProductoPorId_inexistente_lanzaNoSuchElementException() {
        when(productoRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> productoService.buscarProductoPorId(99));
    }

    @Test
    void guardarProducto_ignoraElIdRecibido_yUsaLasCategoriasReales() {
        Categoria recibida = crearCategoria(1, null); // el cliente solo manda el ID
        Categoria real = crearCategoria(1, "Pociones");
        Producto nuevo = crearProducto(99, "Poción nueva");
        nuevo.setCategorias(new HashSet<>(Set.of(recibida)));

        when(categoriaRepository.findAllById(List.of(1))).thenReturn(List.of(real));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto guardado = productoService.guardarProducto(nuevo);

        assertNull(guardado.getIdProducto());
        assertEquals(1, guardado.getCategorias().size());
        assertTrue(guardado.getCategorias().contains(real));
    }

    @Test
    void guardarProducto_sinCategorias_noConsultaElRepositorioDeCategorias() {
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto guardado = productoService.guardarProducto(crearProducto(null, "Libro"));

        assertTrue(guardado.getCategorias().isEmpty());
        verifyNoInteractions(categoriaRepository);
    }

    @Test
    void actualizarProducto_existente_cambiaLosDatos() {
        Producto existente = crearProducto(1, "Nombre viejo");
        Producto datos = crearProducto(null, "Nombre nuevo");
        datos.setStock(3);
        datos.setPrecio(250);
        datos.setImagenUrl("https://i.ibb.co/ejemplo.png");

        when(productoRepository.findById(1)).thenReturn(Optional.of(existente));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto resultado = productoService.actualizarProducto(1, datos);

        assertEquals(1, resultado.getIdProducto());
        assertEquals("Nombre nuevo", resultado.getNombreProducto());
        assertEquals(3, resultado.getStock());
        assertEquals(250, resultado.getPrecio());
        assertEquals("https://i.ibb.co/ejemplo.png", resultado.getImagenUrl());
    }

    @Test
    void actualizarProducto_inexistente_lanzaExcepcion_yNoGuarda() {
        when(productoRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
            () -> productoService.actualizarProducto(99, crearProducto(null, "X")));

        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    void eliminarProducto_existente_loBorraYSincroniza() {
        Producto existente = crearProducto(1, "Poción");
        when(productoRepository.findById(1)).thenReturn(Optional.of(existente));

        productoService.eliminarProducto(1);

        verify(productoRepository).delete(existente);
        verify(productoRepository).flush();
    }

    @Test
    void eliminarProducto_inexistente_lanzaExcepcion_yNoBorra() {
        when(productoRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> productoService.eliminarProducto(99));

        verify(productoRepository, never()).delete(any(Producto.class));
    }
}