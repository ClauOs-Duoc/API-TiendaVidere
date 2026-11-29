package com.api.TiendaVidere.controller;

import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.TiendaVidere.assembler.UsuarioModelAssembler;
import com.api.TiendaVidere.dto.LoginRequest;
import com.api.TiendaVidere.model.Usuario;
import com.api.TiendaVidere.service.UsuarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Inicio de sesión de usuarios")
public class AuthController {

    private final UsuarioService usuarioService;
    private final UsuarioModelAssembler assembler;

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión",
               description = "Verifica correo y contraseña. Devuelve los datos del usuario, incluido su rol")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Credenciales correctas"),
        @ApiResponse(responseCode = "400", description = "Faltan datos"),
        @ApiResponse(responseCode = "401", description = "Correo o contraseña incorrectos")
    })
    public ResponseEntity<EntityModel<Usuario>> login(@Valid @RequestBody LoginRequest datos) {
        return usuarioService.autenticar(datos.correo(), datos.contrasena())
            .map(usuario -> ResponseEntity.ok(assembler.toModel(usuario)))
            .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }
}