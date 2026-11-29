package com.api.TiendaVidere.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ComunaRequest(
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 50, message = "El nombre admite hasta 50 caracteres") String nombre,
    @NotNull(message = "Falta la región") Integer regionId) {
}