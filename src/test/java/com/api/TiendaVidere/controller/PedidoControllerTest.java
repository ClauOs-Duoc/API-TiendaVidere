package com.api.TiendaVidere.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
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

import com.api.TiendaVidere.assembler.PedidoModelAssembler;
import com.api.TiendaVidere.dto.ItemPedidoRequest;
import com.api.TiendaVidere.dto.PedidoRequest;
import com.api.TiendaVidere.model.Pedido;
import com.api.TiendaVidere.service.PedidoService;

@ExtendWith(MockitoExtension.class)
class PedidoControllerTest {

    @Mock
    private PedidoService pedidoService;

    private PedidoController controller;

    @BeforeEach
    void preparar() {
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
        controller = new PedidoController(pedidoService, new PedidoModelAssembler());
    }

    @AfterEach
    void limpiar() {
        RequestContextHolder.resetRequestAttributes();
    }

    private Pedido crearPedido(Integer id) {
        Pedido pedido = new Pedido();
        pedido.setIdPedido(id);
        pedido.setTotal(200);
        return pedido;
    }

    private PedidoRequest crearRequest() {
        return new PedidoRequest(1, 1, 1, 5, "Calle Falsa 123", List.of(new ItemPedidoRequest(3, 2)));
    }

    @Test
    void todosLosPedidos_sinFiltro_responde200() {
        when(pedidoService.listarPedidos(null)).thenReturn(List.of(crearPedido(1), crearPedido(2)));

        ResponseEntity<CollectionModel<EntityModel<Pedido>>> respuesta = controller.todosLosPedidos(null);

        assertEquals(200, respuesta.getStatusCode().value());
        assertEquals(2, respuesta.getBody().getContent().size());
    }

    @Test
    void todosLosPedidos_conUsuario_pideSoloLosDeEseUsuario() {
        when(pedidoService.listarPedidos(1)).thenReturn(List.of(crearPedido(1)));

        ResponseEntity<CollectionModel<EntityModel<Pedido>>> respuesta = controller.todosLosPedidos(1);

        assertEquals(200, respuesta.getStatusCode().value());
        verify(pedidoService).listarPedidos(1);
    }

    @Test
    void todosLosPedidos_sinPedidos_responde204() {
        when(pedidoService.listarPedidos(1)).thenReturn(List.of());

        ResponseEntity<CollectionModel<EntityModel<Pedido>>> respuesta = controller.todosLosPedidos(1);

        assertEquals(204, respuesta.getStatusCode().value());
        assertNull(respuesta.getBody());
    }

    @Test
    void buscarPorId_existente_responde200() {
        when(pedidoService.buscarPedidoPorId(1)).thenReturn(crearPedido(1));

        assertEquals(200, controller.buscarPorId(1).getStatusCode().value());
    }

    @Test
    void buscarPorId_inexistente_responde404() {
        when(pedidoService.buscarPedidoPorId(99)).thenThrow(new NoSuchElementException("No existe"));

        assertEquals(404, controller.buscarPorId(99).getStatusCode().value());
    }

    @Test
    void crearPedido_datosCorrectos_responde201_conLocation() {
        when(pedidoService.crearPedido(any(PedidoRequest.class))).thenReturn(crearPedido(10));

        ResponseEntity<?> respuesta = controller.crearPedido(crearRequest());

        assertEquals(201, respuesta.getStatusCode().value());
        assertTrue(respuesta.getHeaders().getLocation().toString().endsWith("/api/v1/pedidos/10"));
    }

    @Test
    void crearPedido_conDatosInexistentes_responde404_conElMotivo() {
        when(pedidoService.crearPedido(any(PedidoRequest.class)))
            .thenThrow(new NoSuchElementException("El producto 3 no existe"));

        ResponseEntity<?> respuesta = controller.crearPedido(crearRequest());

        assertEquals(404, respuesta.getStatusCode().value());
        assertEquals("El producto 3 no existe", respuesta.getBody());
    }

    @Test
    void crearPedido_sinStock_responde409_conElMotivo() {
        when(pedidoService.crearPedido(any(PedidoRequest.class)))
            .thenThrow(new IllegalStateException("Stock insuficiente de Poción de Maná (quedan 1)"));

        ResponseEntity<?> respuesta = controller.crearPedido(crearRequest());

        assertEquals(409, respuesta.getStatusCode().value());
        assertEquals("Stock insuficiente de Poción de Maná (quedan 1)", respuesta.getBody());
    }
}