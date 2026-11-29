package com.api.TiendaVidere.controller;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.api.TiendaVidere.dto.ComunaRequest;
import com.api.TiendaVidere.model.Comuna;
import com.api.TiendaVidere.model.Region;
import com.api.TiendaVidere.repository.ComunaRepository;
import com.api.TiendaVidere.repository.RegionRepository;

@ExtendWith(MockitoExtension.class)
class ComunaControllerTest {

    @Mock
    private ComunaRepository comunaRepository;

    @Mock
    private RegionRepository regionRepository;

    @InjectMocks
    private ComunaController controller;

    @BeforeEach
    void preparar() {
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
    }

    @AfterEach
    void limpiar() {
        RequestContextHolder.resetRequestAttributes();
    }

    private Region crearRegion(Integer id) {
        Region region = new Region();
        region.setIdRegion(id);
        return region;
    }

    @Test
    void todasLasComunas_sinFiltro_responde200() {
        when(comunaRepository.findAll(any(Sort.class))).thenReturn(List.of(new Comuna()));

        assertEquals(200, controller.todasLasComunas(null).getStatusCode().value());
    }

    @Test
    void todasLasComunas_conRegion_pideSoloLasDeEsaRegion() {
        when(comunaRepository.findByRegionIdRegionOrderByNombreComunaAsc(7)).thenReturn(List.of(new Comuna()));

        assertEquals(200, controller.todasLasComunas(7).getStatusCode().value());
        verify(comunaRepository, never()).findAll(any(Sort.class));
    }

    @Test
    void todasLasComunas_sinResultados_responde204() {
        when(comunaRepository.findByRegionIdRegionOrderByNombreComunaAsc(7)).thenReturn(List.of());

        assertEquals(204, controller.todasLasComunas(7).getStatusCode().value());
    }

    @Test
    void crear_regionInexistente_responde404() {
        when(regionRepository.findById(99)).thenReturn(Optional.empty());

        ResponseEntity<?> respuesta = controller.crear(new ComunaRequest("Maipú", 99));

        assertEquals(404, respuesta.getStatusCode().value());
        verify(comunaRepository, never()).save(any(Comuna.class));
    }

    @Test
    void crear_nombreRepetidoEnLaRegion_responde409() {
        when(regionRepository.findById(7)).thenReturn(Optional.of(crearRegion(7)));
        when(comunaRepository.existsByNombreComunaIgnoreCaseAndRegionIdRegion(anyString(), any()))
            .thenReturn(true);

        assertEquals(409, controller.crear(new ComunaRequest("Maipú", 7)).getStatusCode().value());
    }

    @Test
    void crear_datosValidos_responde201() {
        when(regionRepository.findById(7)).thenReturn(Optional.of(crearRegion(7)));
        when(comunaRepository.existsByNombreComunaIgnoreCaseAndRegionIdRegion(anyString(), any()))
            .thenReturn(false);
        when(comunaRepository.save(any(Comuna.class))).thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<?> respuesta = controller.crear(new ComunaRequest("  Maipú ", 7));

        assertEquals(201, respuesta.getStatusCode().value());
        verify(comunaRepository).save(any(Comuna.class));
    }

    @Test
    void eliminar_comunaInexistente_responde404() {
        when(comunaRepository.existsById(99)).thenReturn(false);

        assertEquals(404, controller.eliminar(99).getStatusCode().value());
    }

    @Test
    void eliminar_comunaEnUso_responde409() {
        when(comunaRepository.existsById(5)).thenReturn(true);
        doThrow(new DataIntegrityViolationException("en uso")).when(comunaRepository).deleteById(5);

        assertEquals(409, controller.eliminar(5).getStatusCode().value());
    }
}