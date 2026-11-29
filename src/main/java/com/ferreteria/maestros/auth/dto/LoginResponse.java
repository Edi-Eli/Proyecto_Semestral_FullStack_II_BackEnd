package com.ferreteria.maestros.auth.dto;

/**
 * Respuesta de {@code POST /api/v1/auth/login} y {@code POST /api/v1/auth/registro}.
 * Formato esperado por el front: {@code { token, tipo, usuario }}.
 */
public record LoginResponse(
        String token,
        String tipo,
        UsuarioSesionDTO usuario
) {
}
