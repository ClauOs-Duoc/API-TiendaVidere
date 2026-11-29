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
import com.api.TiendaVidere.model.MetodoEnvio;
import com.api.TiendaVidere.repository.MetodoEnvioRepository;

@ExtendWith(MockitoExtension.class)
class MetodoEnvioControllerTest {

    @Mock
    private MetodoEnvioRepository metodoEnvioRepository;

    @InjectMocks
    private MetodoEnvioController controller;

    @BeforeEach
    void preparar() {
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
    }

    @AfterEach
    void limpiar() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void todosLosMetodosEnvio_conMetodos_responde200() {
        when(metodoEnvioRepository.findAll()).thenReturn(List.of(new MetodoEnvio()));

        assertEquals(200, controller.todosLosMetodosEnvio().getStatusCode().value());
    }

    @Test
    void todosLosMetodosEnvio_sinMetodos_responde204() {
        when(metodoEnvioRepository.findAll()).thenReturn(List.of());

        assertEquals(204, controller.todosLosMetodosEnvio().getStatusCode().value());
    }

    @Test
    void crear_nombreNuevo_responde201() {
        when(metodoEnvioRepository.existsByNombreMetodoEnvioIgnoreCase("Grifo volador")).thenReturn(false);
        when(metodoEnvioRepository.save(any(MetodoEnvio.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals(201, controller.crear(new NombreRequest(" Grifo volador ")).getStatusCode().value());
        verify(metodoEnvioRepository).save(any(MetodoEnvio.class));
    }

    @Test
    void crear_nombreRepetido_responde409YNoGuarda() {
        when(metodoEnvioRepository.existsByNombreMetodoEnvioIgnoreCase("Grifo volador")).thenReturn(true);

        assertEquals(409, controller.crear(new NombreRequest("Grifo volador")).getStatusCode().value());
        verify(metodoEnvioRepository, never()).save(any(MetodoEnvio.class));
    }

    @Test
    void eliminar_metodoInexistente_responde404() {
        when(metodoEnvioRepository.existsById(99)).thenReturn(false);

        assertEquals(404, controller.eliminar(99).getStatusCode().value());
    }

    @Test
    void eliminar_metodoEnUso_responde409() {
        when(metodoEnvioRepository.existsById(1)).thenReturn(true);
        doThrow(new DataIntegrityViolationException("en uso")).when(metodoEnvioRepository).deleteById(1);

        assertEquals(409, controller.eliminar(1).getStatusCode().value());
    }

    @Test
    void eliminar_metodoLibre_responde204() {
        when(metodoEnvioRepository.existsById(1)).thenReturn(true);

        assertEquals(204, controller.eliminar(1).getStatusCode().value());
        verify(metodoEnvioRepository).deleteById(1);
    }
}