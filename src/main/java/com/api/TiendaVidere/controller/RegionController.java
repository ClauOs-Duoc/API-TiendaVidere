package com.api.TiendaVidere.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.TiendaVidere.model.Region;
import com.api.TiendaVidere.repository.RegionRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.api.TiendaVidere.dto.NombreRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/regiones")
@RequiredArgsConstructor
@Tag(name = "Región", description = "Regiones del país")
public class RegionController {

    private final RegionRepository regionRepository;

    @GetMapping
    @Operation(summary = "Listar regiones", description = "Devuelve todas las regiones, de norte a sur")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista obtenida con éxito"),
        @ApiResponse(responseCode = "204", description = "No hay regiones")
    })
    public ResponseEntity<CollectionModel<EntityModel<Region>>> todasLasRegiones() {
        List<Region> regiones = regionRepository.findAll(Sort.by("idRegion"));
        if (regiones.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        List<EntityModel<Region>> modelos = regiones.stream().map(EntityModel::of).toList();
        return ResponseEntity.ok(CollectionModel.of(modelos,
            linkTo(methodOn(RegionController.class).todasLasRegiones()).withSelfRel()));
    }

        @PostMapping
    @Operation(summary = "Crear región")
    public ResponseEntity<?> crear(@Valid @RequestBody NombreRequest datos) {
        String nombre = datos.nombre().trim();
        if (regionRepository.existsByNombreRegionIgnoreCase(nombre)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).contentType(MediaType.TEXT_PLAIN)
                .body("Ya existe una región con ese nombre");
        }
        Region nueva = new Region();
        nueva.setNombreRegion(nombre);
        return ResponseEntity.status(HttpStatus.CREATED).body(EntityModel.of(regionRepository.save(nueva)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar región", description = "No se puede eliminar si tiene comunas")
    public ResponseEntity<?> eliminar(@PathVariable("id") Integer id) {
        if (!regionRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        try {
            regionRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).contentType(MediaType.TEXT_PLAIN)
                .body("No se puede eliminar: la región tiene comunas");
        }
    }
}