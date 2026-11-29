package com.api.TiendaVidere.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.api.TiendaVidere.assembler.UsuarioModelAssembler;
import com.api.TiendaVidere.dto.LoginRequest;
import com.api.TiendaVidere.model.Usuario;
import com.api.TiendaVidere.repository.PedidoRepository;
import com.api.TiendaVidere.service.UsuarioService;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private PedidoRepository pedidoRepository;

    private AuthController controller;

    @BeforeEach
    void preparar() {
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
        controller = new AuthController(usuarioService, new UsuarioModelAssembler(pedidoRepository));
    }

    @AfterEach
    void limpiar() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void login_credencialesCorrectas_responde200_conElUsuario() {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(1);
        usuario.setNombreUsuario("Ana");
        when(usuarioService.autenticar("ana@correo.com", "clave1")).thenReturn(Optional.of(usuario));

        ResponseEntity<EntityModel<Usuario>> respuesta =
            controller.login(new LoginRequest("ana@correo.com", "clave1"));

        assertEquals(200, respuesta.getStatusCode().value());
        assertEquals("Ana", respuesta.getBody().getContent().getNombreUsuario());
    }

    @Test
    void login_credencialesIncorrectas_responde401() {
        when(usuarioService.autenticar("ana@correo.com", "mala")).thenReturn(Optional.empty());

        ResponseEntity<EntityModel<Usuario>> respuesta =
            controller.login(new LoginRequest("ana@correo.com", "mala"));

        assertEquals(401, respuesta.getStatusCode().value());
    }
}