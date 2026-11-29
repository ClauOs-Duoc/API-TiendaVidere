package com.api.TiendaVidere.assembler;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import com.api.TiendaVidere.controller.ProductoController;
import com.api.TiendaVidere.model.Producto;

@Component
public class ProductoModelAssembler
        implements RepresentationModelAssembler<Producto, EntityModel<Producto>> {

    @Override
    public EntityModel<Producto> toModel(Producto producto) {
        return EntityModel.of(producto,
            linkTo(methodOn(ProductoController.class).buscarPorId(producto.getIdProducto())).withSelfRel(),
            linkTo(methodOn(ProductoController.class).todosLosProductos()).withRel("productos"));
    }
}