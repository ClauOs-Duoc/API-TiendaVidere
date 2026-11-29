package com.api.TiendaVidere.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NombreRequest(
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 30, message = "El nombre admite hasta 30 caracteres") String nombre) {
}