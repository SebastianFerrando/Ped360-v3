package com.pedidos360.orders.messaging.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertaPedido {
    private String alertaId;
    private Long pedidoId;
    private String tipoEvento;
    private String clienteId;
    private String nivel;
    private String mensaje;
    private Instant timestamp;

    public static AlertaPedido fromEvento(PedidoEvento evento, String nivel, String mensaje) {
        return AlertaPedido.builder()
                .alertaId(UUID.randomUUID().toString())
                .pedidoId(evento.getPedidoId())
                .tipoEvento(evento.getTipoEvento())
                .clienteId(evento.getClienteId())
                .nivel(nivel)
                .mensaje(mensaje)
                .timestamp(Instant.now())
                .build();
    }
}
