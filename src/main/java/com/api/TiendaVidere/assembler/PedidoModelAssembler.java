package com.api.TiendaVidere.assembler;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import com.api.TiendaVidere.controller.PedidoController;
import com.api.TiendaVidere.model.Pedido;

@Component
public class PedidoModelAssembler
        implements RepresentationModelAssembler<Pedido, EntityModel<Pedido>> {

    @Override
    public EntityModel<Pedido> toModel(Pedido pedido) {
        return EntityModel.of(pedido,
            linkTo(methodOn(PedidoController.class).buscarPorId(pedido.getIdPedido())).withSelfRel(),
            linkTo(methodOn(PedidoController.class).todosLosPedidos(null)).withRel("pedidos"));
    }
}