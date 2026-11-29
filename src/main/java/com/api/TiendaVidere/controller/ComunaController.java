package com.api.TiendaVidere.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.api.TiendaVidere.dto.ComunaRequest;
import com.api.TiendaVidere.model.Comuna;
import com.api.TiendaVidere.model.Region;
import com.api.TiendaVidere.repository.ComunaRepository;
import com.api.TiendaVidere.repository.RegionRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/comunas")
@RequiredArgsConstructor
@Tag(name = "Comuna", description = "Comunas de cada región")
public class ComunaController {

    private final ComunaRepository comunaRepository;
    private final RegionRepository regionRepository;

    @GetMapping
    @Operation(summary = "Listar comunas",
               description = "Devuelve todas las comunas. Con el parámetro regionId, solo las de esa región")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista obtenida con éxito"),
        @ApiResponse(responseCode = "204", description = "No hay comunas")
    })
    public ResponseEntity<CollectionModel<EntityModel<Comuna>>> todasLasComunas(
            @RequestParam(name = "regionId", required = false) Integer regionId) {
        List<Comuna> comunas = (regionId == null)
            ? comunaRepository.findAll(Sort.by("nombreComuna"))
            : comunaRepository.findByRegionIdRegionOrderByNombreComunaAsc(regionId);
        if (comunas.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        List<EntityModel<Comuna>> modelos = comunas.stream().map(EntityModel::of).toList();
        return ResponseEntity.ok(CollectionModel.of(modelos,
            linkTo(methodOn(ComunaController.class).todasLasComunas(regionId)).withSelfRel()));
    }

    @PostMapping
    @Operation(summary = "Crear comuna", description = "Agrega una comuna a una región")
    public ResponseEntity<?> crear(@Valid @RequestBody ComunaRequest datos) {
        Region region = regionRepository.findById(datos.regionId()).orElse(null);
        if (region == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).contentType(MediaType.TEXT_PLAIN)
                .body("La región no existe");
        }
        String nombre = datos.nombre().trim();
        if (comunaRepository.existsByNombreComunaIgnoreCaseAndRegionIdRegion(nombre, region.getIdRegion())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).contentType(MediaType.TEXT_PLAIN)
                .body("Esa región ya tiene una comuna con ese nombre");
        }
        Comuna nueva = new Comuna();
        nueva.setNombreComuna(nombre);
        nueva.setRegion(region);
        return ResponseEntity.status(HttpStatus.CREATED).body(EntityModel.of(comunaRepository.save(nueva)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar comuna", description = "No se puede eliminar si hay usuarios o pedidos que la usan")
    public ResponseEntity<?> eliminar(@PathVariable("id") Integer id) {
        if (!comunaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        try {
            comunaRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).contentType(MediaType.TEXT_PLAIN)
                .body("No se puede eliminar: hay usuarios o pedidos que usan esta comuna");
        }
    }
}