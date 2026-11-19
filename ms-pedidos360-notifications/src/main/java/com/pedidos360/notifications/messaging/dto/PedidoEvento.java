package com.pedidos360.notifications.messaging.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PedidoEvento {
    private String eventoId;
    private String tipoEvento;
    private Long pedidoId;
    private String clienteId;
    private String estado;
    private BigDecimal total;
    private Instant timestamp;
    private String detalle;
    private boolean forzarFalloParaDlq;
    private List<ItemEvento> items;

    public enum TipoEvento {
        CREADO,
        ACEPTADO,
        DESPACHADO
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ItemEvento {
        private Long productoId;
        private String nombreProducto;
        private Integer cantidad;
        private BigDecimal precioUnitario;
    }
}
