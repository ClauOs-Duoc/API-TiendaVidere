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

import com.api.TiendaVidere.model.MetodoPago;
import com.api.TiendaVidere.repository.MetodoPagoRepository;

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
@RequestMapping("/api/v1/metodos-pago")
@RequiredArgsConstructor
@Tag(name = "Método de pago", description = "Formas de pago disponibles")
public class MetodoPagoController {

    private final MetodoPagoRepository metodoPagoRepository;

    @GetMapping
    @Operation(summary = "Listar métodos de pago", description = "Devuelve las formas de pago disponibles")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista obtenida con éxito"),
        @ApiResponse(responseCode = "204", description = "No hay métodos de pago")
    })
    public ResponseEntity<CollectionModel<EntityModel<MetodoPago>>> todosLosMetodosPago() {
        List<MetodoPago> metodos = metodoPagoRepository.findAll();
        if (metodos.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        List<EntityModel<MetodoPago>> modelos = metodos.stream().map(EntityModel::of).toList();
        return ResponseEntity.ok(CollectionModel.of(modelos,
            linkTo(methodOn(MetodoPagoController.class).todosLosMetodosPago()).withSelfRel()));
    }

        @PostMapping
    @Operation(summary = "Crear método de pago")
    public ResponseEntity<?> crear(@Valid @RequestBody NombreRequest datos) {
        String nombre = datos.nombre().trim();
        if (metodoPagoRepository.existsByNombreMetodoPagoIgnoreCase(nombre)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).contentType(MediaType.TEXT_PLAIN)
                .body("Ya existe un método de pago con ese nombre");
        }
        MetodoPago nuevo = new MetodoPago();
        nuevo.setNombreMetodoPago(nombre);
        return ResponseEntity.status(HttpStatus.CREATED).body(EntityModel.of(metodoPagoRepository.save(nuevo)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar método de pago", description = "No se puede eliminar si hay pedidos que lo usan")
    public ResponseEntity<?> eliminar(@PathVariable("id") Integer id) {
        if (!metodoPagoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        try {
            metodoPagoRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).contentType(MediaType.TEXT_PLAIN)
                .body("No se puede eliminar: hay pedidos que usan este método de pago");
        }
    }
}