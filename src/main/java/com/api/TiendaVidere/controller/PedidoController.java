package com.api.TiendaVidere.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.api.TiendaVidere.assembler.PedidoModelAssembler;
import com.api.TiendaVidere.dto.PedidoRequest;
import com.api.TiendaVidere.model.Pedido;
import com.api.TiendaVidere.service.PedidoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/pedidos")
@RequiredArgsConstructor
@Tag(name = "Pedido", description = "Endpoints para crear y consultar pedidos")
public class PedidoController {

    private final PedidoService pedidoService;
    private final PedidoModelAssembler assembler;

    @GetMapping
    @Operation(summary = "Listar pedidos",
               description = "Devuelve todos los pedidos. Con el parámetro usuarioId, solo los de ese usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista obtenida con éxito"),
        @ApiResponse(responseCode = "204", description = "No hay pedidos")
    })
    public ResponseEntity<CollectionModel<EntityModel<Pedido>>> todosLosPedidos(
            @RequestParam(name = "usuarioId", required = false) Integer usuarioId) {
        List<Pedido> pedidos = pedidoService.listarPedidos(usuarioId);
        if (pedidos.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        CollectionModel<EntityModel<Pedido>> modelo = assembler.toCollectionModel(pedidos);
        modelo.add(linkTo(methodOn(PedidoController.class).todosLosPedidos(usuarioId)).withSelfRel());
        return ResponseEntity.ok(modelo);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pedido por ID", description = "Devuelve un pedido con su detalle")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
        @ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    })
    public ResponseEntity<EntityModel<Pedido>> buscarPorId(@PathVariable("id") Integer id) {
        try {
            return ResponseEntity.ok(assembler.toModel(pedidoService.buscarPedidoPorId(id)));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    @Operation(summary = "Crear un pedido",
               description = "Guarda el pedido con su detalle, calcula el total con los precios actuales "
                           + "y descuenta el stock. Si algún producto no tiene stock suficiente, no se guarda nada")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Pedido creado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "404", description = "Usuario, método o producto inexistente"),
        @ApiResponse(responseCode = "409", description = "Stock insuficiente")
    })
    public ResponseEntity<?> crearPedido(@Valid @RequestBody PedidoRequest datos) {
        try {
            Pedido pedido = pedidoService.crearPedido(datos);
            EntityModel<Pedido> modelo = assembler.toModel(pedido);
            return ResponseEntity
                .created(modelo.getRequiredLink(IanaLinkRelations.SELF).toUri())
                .body(modelo);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.TEXT_PLAIN).body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .contentType(MediaType.TEXT_PLAIN).body(e.getMessage());
        }
    }
}