package com.api.TiendaVidere.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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

import com.api.TiendaVidere.assembler.CategoriaModelAssembler;
import com.api.TiendaVidere.dto.NombreRequest;
import com.api.TiendaVidere.model.Categoria;
import com.api.TiendaVidere.service.CategoriaService;

@ExtendWith(MockitoExtension.class)
class CategoriaControllerTest {

    @Mock
    private CategoriaService categoriaService;

    private CategoriaController controller;

    @BeforeEach
    void preparar() {
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
        controller = new CategoriaController(categoriaService, new CategoriaModelAssembler());
    }

    @AfterEach
    void limpiar() {
        RequestContextHolder.resetRequestAttributes();
    }

    private Categoria crearCategoria(Integer id, String nombre) {
        Categoria categoria = new Categoria();
        categoria.setIdCategoria(id);
        categoria.setNombreCategoria(nombre);
        return categoria;
    }

    @Test
    void todasLasCategorias_conCategorias_responde200() {
        when(categoriaService.listarCategorias()).thenReturn(List.of(crearCategoria(1, "Pociones")));

        ResponseEntity<CollectionModel<EntityModel<Categoria>>> respuesta = controller.todasLasCategorias();

        assertEquals(200, respuesta.getStatusCode().value());
        assertEquals(1, respuesta.getBody().getContent().size());
    }

    @Test
    void todasLasCategorias_sinCategorias_responde204() {
        when(categoriaService.listarCategorias()).thenReturn(List.of());

        ResponseEntity<CollectionModel<EntityModel<Categoria>>> respuesta = controller.todasLasCategorias();

        assertEquals(204, respuesta.getStatusCode().value());
        assertNull(respuesta.getBody());
    }

    @Test
    void crearCategoria_nombreNuevo_responde201() {
        when(categoriaService.crearCategoria("Armas")).thenReturn(crearCategoria(5, "Armas"));

        assertEquals(201, controller.crearCategoria(new NombreRequest("Armas")).getStatusCode().value());
    }

    @Test
    void crearCategoria_nombreRepetido_responde409_conElMotivo() {
        when(categoriaService.crearCategoria("Armas"))
            .thenThrow(new IllegalArgumentException("Ya existe una categoría con ese nombre"));

        ResponseEntity<?> respuesta = controller.crearCategoria(new NombreRequest("Armas"));

        assertEquals(409, respuesta.getStatusCode().value());
        assertEquals("Ya existe una categoría con ese nombre", respuesta.getBody());
    }

    @Test
    void eliminarCategoria_existente_responde204() {
        assertEquals(204, controller.eliminarCategoria(1).getStatusCode().value());
    }

    @Test
    void eliminarCategoria_inexistente_responde404() {
        doThrow(new NoSuchElementException("No existe")).when(categoriaService).eliminarCategoria(99);

        assertEquals(404, controller.eliminarCategoria(99).getStatusCode().value());
    }

    @Test
    void eliminarCategoria_conProductos_responde409() {
        doThrow(new DataIntegrityViolationException("en uso")).when(categoriaService).eliminarCategoria(1);

        assertEquals(409, controller.eliminarCategoria(1).getStatusCode().value());
    }
}