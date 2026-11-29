package com.api.TiendaVidere.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.TiendaVidere.assembler.UsuarioModelAssembler;
import com.api.TiendaVidere.dto.CambioNombreRequest;
import com.api.TiendaVidere.model.Usuario;
import com.api.TiendaVidere.service.UsuarioService;
import com.api.TiendaVidere.dto.CambioComunaRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuario", description = "Endpoints para registrar y administrar usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioModelAssembler assembler;

    @GetMapping
    @Operation(summary = "Listar todos los usuarios",
               description = "Devuelve los usuarios registrados. No incluye las contraseñas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista obtenida con éxito"),
        @ApiResponse(responseCode = "204", description = "No hay usuarios")
    })
    public ResponseEntity<CollectionModel<EntityModel<Usuario>>> todosLosUsuarios() {
        List<Usuario> usuarios = usuarioService.listarUsuarios();
        if (usuarios.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        CollectionModel<EntityModel<Usuario>> modelo = assembler.toCollectionModel(usuarios);
        modelo.add(linkTo(methodOn(UsuarioController.class).todosLosUsuarios()).withSelfRel());
        return ResponseEntity.ok(modelo);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuario por ID", description = "Devuelve los datos de un usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<EntityModel<Usuario>> buscarPorId(@PathVariable("id") Integer id) {
        try {
            return ResponseEntity.ok(assembler.toModel(usuarioService.buscarUsuarioPorId(id)));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    @Operation(summary = "Registrar un usuario",
               description = "Crea una cuenta. El rol se asigna solo: ADMIN si el correo termina en "
                           + "@tiendavidere.com, CLIENTE en otro caso")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuario registrado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "409", description = "Ya existe una cuenta con ese correo")
    })
    public ResponseEntity<EntityModel<Usuario>> registrar(@Valid @RequestBody Usuario usuario) {
        try {
            Usuario guardado = usuarioService.registrarUsuario(usuario);
            EntityModel<Usuario> modelo = assembler.toModel(guardado);
            return ResponseEntity
                .created(modelo.getRequiredLink(IanaLinkRelations.SELF).toUri())
                .body(modelo);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Cambiar el nombre de usuario",
               description = "Actualiza solo el nombre de un usuario existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Nombre actualizado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<EntityModel<Usuario>> cambiarNombre(
            @PathVariable("id") Integer id, @Valid @RequestBody CambioNombreRequest datos) {
        try {
            Usuario actualizado = usuarioService.cambiarNombre(id, datos.nombreUsuario());
            return ResponseEntity.ok(assembler.toModel(actualizado));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}/comuna")
    @Operation(summary = "Cambiar la comuna del usuario",
               description = "Guarda la comuna en la que vive el usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Comuna actualizada"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "404", description = "Usuario o comuna no encontrados")
    })
    public ResponseEntity<EntityModel<Usuario>> cambiarComuna(
            @PathVariable("id") Integer id, @Valid @RequestBody CambioComunaRequest datos) {
        try {
            Usuario actualizado = usuarioService.cambiarComuna(id, datos.comunaId());
            return ResponseEntity.ok(assembler.toModel(actualizado));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
}