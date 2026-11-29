package com.api.TiendaVidere.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.api.TiendaVidere.assembler.UsuarioModelAssembler;
import com.api.TiendaVidere.dto.CambioComunaRequest;
import com.api.TiendaVidere.dto.CambioNombreRequest;
import com.api.TiendaVidere.model.Usuario;
import com.api.TiendaVidere.repository.PedidoRepository;
import com.api.TiendaVidere.service.UsuarioService;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private PedidoRepository pedidoRepository;

    private UsuarioController controller;

    @BeforeEach
    void preparar() {
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
        controller = new UsuarioController(usuarioService, new UsuarioModelAssembler(pedidoRepository));
    }

    @AfterEach
    void limpiar() {
        RequestContextHolder.resetRequestAttributes();
    }

    private Usuario crearUsuario(Integer id, String nombre) {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(id);
        usuario.setNombreUsuario(nombre);
        usuario.setCorreo("ana@correo.com");
        usuario.setContrasenna("clave1");
        return usuario;
    }

    @Test
    void todosLosUsuarios_conUsuarios_responde200() {
        when(usuarioService.listarUsuarios()).thenReturn(List.of(crearUsuario(1, "Ana")));

        ResponseEntity<CollectionModel<EntityModel<Usuario>>> respuesta = controller.todosLosUsuarios();

        assertEquals(200, respuesta.getStatusCode().value());
        assertEquals(1, respuesta.getBody().getContent().size());
    }

    @Test
    void todosLosUsuarios_sinUsuarios_responde204() {
        when(usuarioService.listarUsuarios()).thenReturn(List.of());

        ResponseEntity<CollectionModel<EntityModel<Usuario>>> respuesta = controller.todosLosUsuarios();

        assertEquals(204, respuesta.getStatusCode().value());
        assertNull(respuesta.getBody());
    }

    @Test
    void buscarPorId_existente_responde200_yCuentaSusCompras() {
        when(usuarioService.buscarUsuarioPorId(1)).thenReturn(crearUsuario(1, "Ana"));
        when(pedidoRepository.countByUsuarioIdUsuario(1)).thenReturn(3L);

        ResponseEntity<EntityModel<Usuario>> respuesta = controller.buscarPorId(1);

        assertEquals(200, respuesta.getStatusCode().value());
        assertEquals(3, respuesta.getBody().getContent().getCompras());
    }

    @Test
    void buscarPorId_inexistente_responde404() {
        when(usuarioService.buscarUsuarioPorId(99)).thenThrow(new NoSuchElementException("No existe"));

        assertEquals(404, controller.buscarPorId(99).getStatusCode().value());
    }

    @Test
    void registrar_correoNuevo_responde201_conLocation() {
        when(usuarioService.registrarUsuario(org.mockito.ArgumentMatchers.any(Usuario.class)))
            .thenReturn(crearUsuario(1, "Ana"));

        ResponseEntity<EntityModel<Usuario>> respuesta = controller.registrar(crearUsuario(null, "Ana"));

        assertEquals(201, respuesta.getStatusCode().value());
        assertTrue(respuesta.getHeaders().getLocation().toString().endsWith("/api/v1/usuarios/1"));
    }

    @Test
    void registrar_correoRepetido_responde409() {
        when(usuarioService.registrarUsuario(org.mockito.ArgumentMatchers.any(Usuario.class)))
            .thenThrow(new IllegalArgumentException("Ya existe una cuenta con ese correo"));

        assertEquals(409, controller.registrar(crearUsuario(null, "Ana")).getStatusCode().value());
    }

    @Test
    void cambiarNombre_existente_responde200() {
        when(usuarioService.cambiarNombre(1, "Ana María")).thenReturn(crearUsuario(1, "Ana María"));

        ResponseEntity<EntityModel<Usuario>> respuesta =
            controller.cambiarNombre(1, new CambioNombreRequest("Ana María"));

        assertEquals(200, respuesta.getStatusCode().value());
        assertEquals("Ana María", respuesta.getBody().getContent().getNombreUsuario());
    }

    @Test
    void cambiarNombre_inexistente_responde404() {
        when(usuarioService.cambiarNombre(99, "X")).thenThrow(new NoSuchElementException("No existe"));

        assertEquals(404, controller.cambiarNombre(99, new CambioNombreRequest("X")).getStatusCode().value());
    }

    @Test
    void cambiarComuna_existente_responde200() {
        when(usuarioService.cambiarComuna(1, 5)).thenReturn(crearUsuario(1, "Ana"));

        assertEquals(200, controller.cambiarComuna(1, new CambioComunaRequest(5)).getStatusCode().value());
    }

    @Test
    void cambiarComuna_usuarioOComunaInexistente_responde404() {
        when(usuarioService.cambiarComuna(1, 9999)).thenThrow(new NoSuchElementException("La comuna no existe"));

        assertEquals(404, controller.cambiarComuna(1, new CambioComunaRequest(9999)).getStatusCode().value());
    }
}