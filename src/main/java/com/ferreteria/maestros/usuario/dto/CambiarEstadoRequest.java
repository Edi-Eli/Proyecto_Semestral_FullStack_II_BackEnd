package com.ferreteria.maestros.usuario.dto;

import jakarta.validation.constraints.NotNull;

public record CambiarEstadoRequest(
        @NotNull(message = "El campo 'activo' es obligatorio.")
        Boolean activo
) {
}
