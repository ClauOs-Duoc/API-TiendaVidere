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
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.api.TiendaVidere.dto.NombreRequest;
import com.api.TiendaVidere.model.Region;
import com.api.TiendaVidere.repository.RegionRepository;

@ExtendWith(MockitoExtension.class)
class RegionControllerTest {

    @Mock
    private RegionRepository regionRepository;

    @InjectMocks
    private RegionController controller;

    @BeforeEach
    void preparar() {
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
    }

    @AfterEach
    void limpiar() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void todasLasRegiones_conRegiones_responde200() {
        when(regionRepository.findAll(any(Sort.class))).thenReturn(List.of(new Region()));

        ResponseEntity<?> respuesta = controller.todasLasRegiones();

        assertEquals(200, respuesta.getStatusCode().value());
    }

    @Test
    void todasLasRegiones_sinRegiones_responde204() {
        when(regionRepository.findAll(any(Sort.class))).thenReturn(List.of());

        assertEquals(204, controller.todasLasRegiones().getStatusCode().value());
    }

    @Test
    void crear_nombreNuevo_responde201() {
        when(regionRepository.existsByNombreRegionIgnoreCase("Aysén")).thenReturn(false);
        when(regionRepository.save(any(Region.class))).thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<?> respuesta = controller.crear(new NombreRequest("  Aysén  "));

        assertEquals(201, respuesta.getStatusCode().value());
        verify(regionRepository).save(any(Region.class));
    }

    @Test
    void crear_nombreRepetido_responde409YNoGuarda() {
        when(regionRepository.existsByNombreRegionIgnoreCase("Aysén")).thenReturn(true);

        ResponseEntity<?> respuesta = controller.crear(new NombreRequest("Aysén"));

        assertEquals(409, respuesta.getStatusCode().value());
        verify(regionRepository, never()).save(any(Region.class));
    }

    @Test
    void eliminar_regionInexistente_responde404() {
        when(regionRepository.existsById(99)).thenReturn(false);

        assertEquals(404, controller.eliminar(99).getStatusCode().value());
    }

    @Test
    void eliminar_regionConComunas_responde409() {
        when(regionRepository.existsById(1)).thenReturn(true);
        doThrow(new DataIntegrityViolationException("tiene comunas")).when(regionRepository).deleteById(1);

        assertEquals(409, controller.eliminar(1).getStatusCode().value());
    }

    @Test
    void eliminar_regionSinComunas_responde204() {
        when(regionRepository.existsById(1)).thenReturn(true);

        assertEquals(204, controller.eliminar(1).getStatusCode().value());
        verify(regionRepository).deleteById(1);
    }
}