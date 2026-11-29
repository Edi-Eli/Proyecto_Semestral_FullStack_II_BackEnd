package com.ferreteria.maestros.auth.dto;

/**
 * Respuesta de {@code GET /api/v1/auth/sesion} (y su alias {@code /api/v1/auth/validar}).
 * El front acepta {@code { usuario: ... }}.
 */
public record SesionResponse(UsuarioSesionDTO usuario) {
}
