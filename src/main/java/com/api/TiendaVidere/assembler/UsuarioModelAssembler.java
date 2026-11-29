package com.api.TiendaVidere.assembler;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import com.api.TiendaVidere.controller.UsuarioController;
import com.api.TiendaVidere.model.Usuario;
import com.api.TiendaVidere.repository.PedidoRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UsuarioModelAssembler
        implements RepresentationModelAssembler<Usuario, EntityModel<Usuario>> {

    private final PedidoRepository pedidoRepository;

    @Override
    public EntityModel<Usuario> toModel(Usuario usuario) {
        usuario.setCompras((int) pedidoRepository.countByUsuarioIdUsuario(usuario.getIdUsuario()));
        return EntityModel.of(usuario,
            linkTo(methodOn(UsuarioController.class).buscarPorId(usuario.getIdUsuario())).withSelfRel(),
            linkTo(methodOn(UsuarioController.class).todosLosUsuarios()).withRel("usuarios"));
    }
}