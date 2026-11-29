package com.api.TiendaVidere.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.TiendaVidere.assembler.ProductoModelAssembler;
import com.api.TiendaVidere.model.Producto;
import com.api.TiendaVidere.service.ProductoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
@Tag(name = "Producto", description = "Endpoints para administrar los productos de la tienda")
public class ProductoController {

    private final ProductoService productoService;
    private final ProductoModelAssembler assembler;

    @GetMapping
    @Operation(summary = "Listar todos los productos",
               description = "Devuelve todos los productos guardados en Neon, con sus categorías")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista obtenida con éxito"),
        @ApiResponse(responseCode = "204", description = "No hay productos")
    })
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> todosLosProductos() {
        List<Producto> productos = productoService.listarProductos();
        if (productos.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        CollectionModel<EntityModel<Producto>> modelo = assembler.toCollectionModel(productos);
        modelo.add(linkTo(methodOn(ProductoController.class).todosLosProductos()).withSelfRel());
        return ResponseEntity.ok(modelo);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar producto por ID",
               description = "Devuelve el detalle completo de un producto")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Producto encontrado"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    public ResponseEntity<EntityModel<Producto>> buscarPorId(@PathVariable("id") Integer id) {
        try {
            Producto producto = productoService.buscarProductoPorId(id);
            return ResponseEntity.ok(assembler.toModel(producto));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    @Operation(summary = "Crear un producto",
               description = "Agrega un producto nuevo. Las categorías se envían solo con su idCategoria")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Producto creado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    public ResponseEntity<EntityModel<Producto>> crearProducto(@Valid @RequestBody Producto producto) {
        Producto guardado = productoService.guardarProducto(producto);
        EntityModel<Producto> modelo = assembler.toModel(guardado);
        return ResponseEntity
            .created(modelo.getRequiredLink(IanaLinkRelations.SELF).toUri())
            .body(modelo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un producto",
               description = "Reemplaza los datos de un producto existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Producto actualizado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    public ResponseEntity<EntityModel<Producto>> actualizarProducto(
            @PathVariable("id") Integer id, @Valid @RequestBody Producto producto) {
        try {
            Producto actualizado = productoService.actualizarProducto(id, producto);
            return ResponseEntity.ok(assembler.toModel(actualizado));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un producto",
               description = "Elimina un producto. Falla si ya está asociado a un pedido")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Producto eliminado"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
        @ApiResponse(responseCode = "409", description = "El producto está en uso en pedidos")
    })
    public ResponseEntity<Void> eliminarProducto(@PathVariable("id") Integer id) {
        try {
            productoService.eliminarProducto(id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
}