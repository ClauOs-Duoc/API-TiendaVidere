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

import com.api.TiendaVidere.assembler.CategoriaModelAssembler;
import com.api.TiendaVidere.model.Categoria;
import com.api.TiendaVidere.service.CategoriaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import java.util.NoSuchElementException;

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
@RequestMapping("/api/v1/categorias")
@RequiredArgsConstructor
@Tag(name = "Categoria", description = "Endpoints para consultar las categorías de productos")
public class CategoriaController {

    private final CategoriaService categoriaService;
    private final CategoriaModelAssembler assembler;

    @GetMapping
    @Operation(summary = "Listar todas las categorías",
               description = "Devuelve las categorías disponibles para clasificar productos")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista obtenida con éxito"),
        @ApiResponse(responseCode = "204", description = "No hay categorías")
    })
    public ResponseEntity<CollectionModel<EntityModel<Categoria>>> todasLasCategorias() {
        List<Categoria> categorias = categoriaService.listarCategorias();
        if (categorias.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        CollectionModel<EntityModel<Categoria>> modelo = assembler.toCollectionModel(categorias);
        modelo.add(linkTo(methodOn(CategoriaController.class).todasLasCategorias()).withSelfRel());
        return ResponseEntity.ok(modelo);
    }

        @PostMapping
    @Operation(summary = "Crear una categoría", description = "Agrega una categoría nueva para clasificar productos")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Categoría creada"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre")
    })
    public ResponseEntity<?> crearCategoria(@Valid @RequestBody NombreRequest datos) {
        try {
            Categoria creada = categoriaService.crearCategoria(datos.nombre());
            return ResponseEntity.status(HttpStatus.CREATED).body(assembler.toModel(creada));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).contentType(MediaType.TEXT_PLAIN)
                .body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una categoría", description = "No se puede eliminar si hay productos que la usan")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Categoría eliminada"),
        @ApiResponse(responseCode = "404", description = "La categoría no existe"),
        @ApiResponse(responseCode = "409", description = "La categoría está en uso")
    })
    public ResponseEntity<?> eliminarCategoria(@PathVariable("id") Integer id) {
        try {
            categoriaService.eliminarCategoria(id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).contentType(MediaType.TEXT_PLAIN)
                .body("No se puede eliminar: hay productos que usan esta categoría");
        }
    }
}