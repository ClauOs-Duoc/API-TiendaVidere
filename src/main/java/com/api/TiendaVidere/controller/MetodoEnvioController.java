package com.api.TiendaVidere.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.TiendaVidere.model.MetodoEnvio;
import com.api.TiendaVidere.repository.MetodoEnvioRepository;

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
@RequestMapping("/api/v1/metodos-envio")
@RequiredArgsConstructor
@Tag(name = "Método de envío", description = "Formas de envío disponibles")
public class MetodoEnvioController {

    private final MetodoEnvioRepository metodoEnvioRepository;

    @GetMapping
    @Operation(summary = "Listar métodos de envío", description = "Devuelve las formas de envío disponibles")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista obtenida con éxito"),
        @ApiResponse(responseCode = "204", description = "No hay métodos de envío")
    })
    public ResponseEntity<CollectionModel<EntityModel<MetodoEnvio>>> todosLosMetodosEnvio() {
        List<MetodoEnvio> metodos = metodoEnvioRepository.findAll();
        if (metodos.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        List<EntityModel<MetodoEnvio>> modelos = metodos.stream().map(EntityModel::of).toList();
        return ResponseEntity.ok(CollectionModel.of(modelos,
            linkTo(methodOn(MetodoEnvioController.class).todosLosMetodosEnvio()).withSelfRel()));
    }

        @PostMapping
    @Operation(summary = "Crear método de envío")
    public ResponseEntity<?> crear(@Valid @RequestBody NombreRequest datos) {
        String nombre = datos.nombre().trim();
        if (metodoEnvioRepository.existsByNombreMetodoEnvioIgnoreCase(nombre)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).contentType(MediaType.TEXT_PLAIN)
                .body("Ya existe un método de envío con ese nombre");
        }
        MetodoEnvio nuevo = new MetodoEnvio();
        nuevo.setNombreMetodoEnvio(nombre);
        return ResponseEntity.status(HttpStatus.CREATED).body(EntityModel.of(metodoEnvioRepository.save(nuevo)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar método de envío", description = "No se puede eliminar si hay pedidos que lo usan")
    public ResponseEntity<?> eliminar(@PathVariable("id") Integer id) {
        if (!metodoEnvioRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        try {
            metodoEnvioRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).contentType(MediaType.TEXT_PLAIN)
                .body("No se puede eliminar: hay pedidos que usan este método de envío");
        }
    }
}