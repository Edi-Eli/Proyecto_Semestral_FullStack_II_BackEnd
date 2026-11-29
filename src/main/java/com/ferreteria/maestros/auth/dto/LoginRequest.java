package com.ferreteria.maestros.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Cuerpo de {@code POST /api/v1/auth/login}.
 * El front envía {@code { correo, password }}.
 */
public record LoginRequest(

        @NotBlank(message = "El correo es obligatorio.")
        @Email(message = "El correo no tiene un formato válido.")
        @Schema(example = "cliente@correo.cl")
        String correo,

        @NotBlank(message = "La contraseña es obligatoria.")
        @Schema(example = "********")
        String password
) {
}
