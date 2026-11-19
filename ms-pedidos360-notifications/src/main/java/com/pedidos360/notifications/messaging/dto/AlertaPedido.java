package com.pedidos360.notifications.messaging.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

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
}
