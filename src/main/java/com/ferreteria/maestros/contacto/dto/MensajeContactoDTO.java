package com.ferreteria.maestros.contacto.dto;

import java.time.LocalDateTime;

public record MensajeContactoDTO(
        Long id,
        String nombre,
        String correo,
        String mensaje,
        String estado,
        LocalDateTime fechaCreacion
) {
}
