package com.api.TiendaVidere.dto;

import jakarta.validation.constraints.NotNull;

public record CambioComunaRequest(
    @NotNull(message = "Falta la comuna") Integer comunaId) {
}