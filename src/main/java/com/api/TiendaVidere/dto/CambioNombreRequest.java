package com.api.TiendaVidere.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CambioNombreRequest(
    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(max = 30, message = "El nombre de usuario admite hasta 30 caracteres")
    String nombreUsuario) {
}