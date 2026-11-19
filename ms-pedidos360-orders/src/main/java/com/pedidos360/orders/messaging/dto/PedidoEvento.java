package com.pedidos360.orders.messaging.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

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

    public static PedidoEvento fromPedido(PedidoMensaje pedidoMensaje, TipoEvento tipoEvento) {
        return PedidoEvento.builder()
                .eventoId(UUID.randomUUID().toString())
                .tipoEvento(tipoEvento.name())
                .pedidoId(pedidoMensaje.getPedidoId())
                .clienteId(pedidoMensaje.getClienteId())
                .estado(pedidoMensaje.getEstado())
                .total(pedidoMensaje.getTotal())
                .timestamp(Instant.now())
                .detalle(pedidoMensaje.getMensaje())
                .forzarFalloParaDlq(pedidoMensaje.isForzarFalloParaDlq())
                .items(pedidoMensaje.getItems() == null ? List.of() : pedidoMensaje.getItems().stream()
                        .map(item -> PedidoEvento.ItemEvento.builder()
                                .productoId(item.getProductoId())
                                .nombreProducto(item.getNombreProducto())
                                .cantidad(item.getCantidad())
                                .precioUnitario(item.getPrecioUnitario())
                                .build())
                        .toList())
                .build();
    }
}
