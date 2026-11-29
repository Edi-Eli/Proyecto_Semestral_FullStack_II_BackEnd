package com.ferreteria.maestros.pedido.entity;

import java.util.Set;

public enum EstadoPedido {
    PENDIENTE,
    APROBADA,
    DESPACHADA,
    ENTREGADA,
    PAGADA,
    RECHAZADA;

    public Set<EstadoPedido> siguientesPermitidos() {
        return switch (this) {
            case PENDIENTE -> Set.of(APROBADA, RECHAZADA);
            case APROBADA -> Set.of(DESPACHADA, RECHAZADA);
            case DESPACHADA -> Set.of(ENTREGADA);
            case ENTREGADA -> Set.of(PAGADA);
            case PAGADA, RECHAZADA -> Set.of();
        };
    }

    public boolean puedeCambiarA(EstadoPedido nuevo) {
        return siguientesPermitidos().contains(nuevo);
    }
}
