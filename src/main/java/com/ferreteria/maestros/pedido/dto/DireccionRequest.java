package com.ferreteria.maestros.pedido.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

public record DireccionRequest(

        @Size(max = 300, message = "La calle no puede superar los 300 caracteres.")
        @Schema(example = "Av. Francisco de Aguirre 123")
        String calle,

        @Size(max = 100, message = "El depto no puede superar los 100 caracteres.")
        @Schema(example = "Depto 4B")
        String depto,

        @Size(max = 100, message = "La región no puede superar los 100 caracteres.")
        @Schema(example = "Región de Coquimbo")
        String region,

        @Size(max = 100, message = "La comuna no puede superar los 100 caracteres.")
        @Schema(example = "La Serena")
        String comuna,

        @Size(max = 300, message = "Las indicaciones no pueden superar los 300 caracteres.")
        @Schema(example = "Tocar timbre")
        String indicaciones
) {
}