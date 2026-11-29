package com.api.TiendaVidere.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PedidoRequest(
    @NotNull(message = "Falta el usuario") Integer usuarioId,
    @NotNull(message = "Falta el método de pago") Integer metodoPagoId,
    @NotNull(message = "Falta el método de envío") Integer metodoEnvioId,
    Integer comunaId,
    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 100, message = "La dirección admite hasta 100 caracteres") String direccion,
    @NotEmpty(message = "El pedido no tiene productos") @Valid List<ItemPedidoRequest> items) {
}