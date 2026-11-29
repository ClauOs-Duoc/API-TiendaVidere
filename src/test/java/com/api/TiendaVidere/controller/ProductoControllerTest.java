package com.api.TiendaVidere.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.api.TiendaVidere.assembler.ProductoModelAssembler;
import com.api.TiendaVidere.model.Producto;
import com.api.TiendaVidere.service.ProductoService;

@ExtendWith(MockitoExtension.class)
class ProductoControllerTest {

    @Mock
    private ProductoService productoService;

    private ProductoController controller;

    @BeforeEach
    void preparar() {
        // Los links HATEOAS necesitan una petición "actual", aquí la simulamos
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
        controller = new ProductoController(productoService, new ProductoModelAssembler());
    }

    @AfterEach
    void limpiar() {
        RequestContextHolder.resetRequestAttributes();
    }

    private Producto crearProducto(Integer id, String nombre) {
        Producto producto = new Producto();
        producto.setIdProducto(id);
        producto.setNombreProducto(nombre);
        producto.setStock(10);
        producto.setPrecio(100);
        return producto;
    }

    @Test
    void todosLosProductos_conProductos_responde200_conLinks() {
        when(productoService.listarProductos()).thenReturn(List.of(crearProducto(1, "Poción")));

        ResponseEntity<CollectionModel<EntityModel<Producto>>> respuesta = controller.todosLosProductos();

        assertEquals(200, respuesta.getStatusCode().value());
        assertEquals(1, respuesta.getBody().getContent().size());
        assertTrue(respuesta.getBody().hasLink("self"));
    }

    @Test
    void todosLosProductos_sinProductos_responde204() {
        when(productoService.listarProductos()).thenReturn(List.of());

        ResponseEntity<CollectionModel<EntityModel<Producto>>> respuesta = controller.todosLosProductos();

        assertEquals(204, respuesta.getStatusCode().value());
        assertNull(respuesta.getBody());
    }

    @Test
    void buscarPorId_existente_responde200() {
        when(productoService.buscarProductoPorId(1)).thenReturn(crearProducto(1, "Poción"));

        ResponseEntity<EntityModel<Producto>> respuesta = controller.buscarPorId(1);

        assertEquals(200, respuesta.getStatusCode().value());
        assertEquals("Poción", respuesta.getBody().getContent().getNombreProducto());
        assertTrue(respuesta.getBody().hasLink("self"));
    }

    @Test
    void buscarPorId_inexistente_responde404() {
        when(productoService.buscarProductoPorId(99)).thenThrow(new NoSuchElementException("No existe"));

        assertEquals(404, controller.buscarPorId(99).getStatusCode().value());
    }

    @Test
    void crearProducto_responde201_conLocationDelNuevoProducto() {
        when(productoService.guardarProducto(any(Producto.class))).thenAnswer(inv -> {
            Producto p = inv.getArgument(0);
            p.setIdProducto(7);
            return p;
        });

        ResponseEntity<EntityModel<Producto>> respuesta = controller.crearProducto(crearProducto(null, "Libro"));

        assertEquals(201, respuesta.getStatusCode().value());
        assertTrue(respuesta.getHeaders().getLocation().toString().endsWith("/api/v1/productos/7"));
    }

    @Test
    void actualizarProducto_existente_responde200() {
        when(productoService.actualizarProducto(any(Integer.class), any(Producto.class)))
            .thenReturn(crearProducto(1, "Poción renovada"));

        ResponseEntity<EntityModel<Producto>> respuesta =
            controller.actualizarProducto(1, crearProducto(null, "Poción renovada"));

        assertEquals(200, respuesta.getStatusCode().value());
    }

    @Test
    void actualizarProducto_inexistente_responde404() {
        when(productoService.actualizarProducto(any(Integer.class), any(Producto.class)))
            .thenThrow(new NoSuchElementException("No existe"));

        assertEquals(404, controller.actualizarProducto(99, crearProducto(null, "X")).getStatusCode().value());
    }

    @Test
    void eliminarProducto_existente_responde204() {
        assertEquals(204, controller.eliminarProducto(1).getStatusCode().value());
    }

    @Test
    void eliminarProducto_inexistente_responde404() {
        doThrow(new NoSuchElementException("No existe")).when(productoService).eliminarProducto(99);

        assertEquals(404, controller.eliminarProducto(99).getStatusCode().value());
    }

    @Test
    void eliminarProducto_enUsoEnPedidos_responde409() {
        doThrow(new DataIntegrityViolationException("en uso")).when(productoService).eliminarProducto(1);

        assertEquals(409, controller.eliminarProducto(1).getStatusCode().value());
    }
}