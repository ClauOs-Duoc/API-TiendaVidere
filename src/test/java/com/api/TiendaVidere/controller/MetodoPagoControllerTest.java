package com.api.TiendaVidere.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.api.TiendaVidere.dto.NombreRequest;
import com.api.TiendaVidere.model.MetodoPago;
import com.api.TiendaVidere.repository.MetodoPagoRepository;

@ExtendWith(MockitoExtension.class)
class MetodoPagoControllerTest {

    @Mock
    private MetodoPagoRepository metodoPagoRepository;

    @InjectMocks
    private MetodoPagoController controller;

    @BeforeEach
    void preparar() {
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
    }

    @AfterEach
    void limpiar() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void todosLosMetodosPago_conMetodos_responde200() {
        when(metodoPagoRepository.findAll()).thenReturn(List.of(new MetodoPago()));

        assertEquals(200, controller.todosLosMetodosPago().getStatusCode().value());
    }

    @Test
    void todosLosMetodosPago_sinMetodos_responde204() {
        when(metodoPagoRepository.findAll()).thenReturn(List.of());

        assertEquals(204, controller.todosLosMetodosPago().getStatusCode().value());
    }

    @Test
    void crear_nombreNuevo_responde201() {
        when(metodoPagoRepository.existsByNombreMetodoPagoIgnoreCase("Transferencia")).thenReturn(false);
        when(metodoPagoRepository.save(any(MetodoPago.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals(201, controller.crear(new NombreRequest(" Transferencia ")).getStatusCode().value());
        verify(metodoPagoRepository).save(any(MetodoPago.class));
    }

    @Test
    void crear_nombreRepetido_responde409YNoGuarda() {
        when(metodoPagoRepository.existsByNombreMetodoPagoIgnoreCase("Transferencia")).thenReturn(true);

        assertEquals(409, controller.crear(new NombreRequest("Transferencia")).getStatusCode().value());
        verify(metodoPagoRepository, never()).save(any(MetodoPago.class));
    }

    @Test
    void eliminar_metodoInexistente_responde404() {
        when(metodoPagoRepository.existsById(99)).thenReturn(false);

        assertEquals(404, controller.eliminar(99).getStatusCode().value());
    }

    @Test
    void eliminar_metodoEnUso_responde409() {
        when(metodoPagoRepository.existsById(1)).thenReturn(true);
        doThrow(new DataIntegrityViolationException("en uso")).when(metodoPagoRepository).deleteById(1);

        assertEquals(409, controller.eliminar(1).getStatusCode().value());
    }

    @Test
    void eliminar_metodoLibre_responde204() {
        when(metodoPagoRepository.existsById(1)).thenReturn(true);

        assertEquals(204, controller.eliminar(1).getStatusCode().value());
        verify(metodoPagoRepository).deleteById(1);
    }
}