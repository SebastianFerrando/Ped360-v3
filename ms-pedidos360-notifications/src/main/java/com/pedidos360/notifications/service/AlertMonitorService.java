package com.pedidos360.notifications.service;

import com.pedidos360.notifications.messaging.config.KafkaProperties;
import com.pedidos360.notifications.messaging.dto.AlertaPedido;
import com.pedidos360.notifications.messaging.dto.PedidoEvento;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertMonitorService {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaProperties kafkaProperties;

    public void revisar(PedidoEvento evento) {
        if (evento == null || evento.getTotal() == null) {
            return;
        }

        BigDecimal umbralTotal = new BigDecimal(kafkaProperties.getAlertThresholdTotal());
        int umbralItems = Integer.parseInt(kafkaProperties.getAlertThresholdItems());

        boolean superaTotal = evento.getTotal().compareTo(umbralTotal) > 0;
        boolean superaItems = evento.getItems() != null && evento.getItems().size() > umbralItems;

        if (superaTotal || superaItems) {
            AlertaPedido alerta = AlertaPedido.builder()
                    .alertaId(UUID.randomUUID().toString())
                    .pedidoId(evento.getPedidoId())
                    .tipoEvento(evento.getTipoEvento())
                    .clienteId(evento.getClienteId())
                    .nivel(superaTotal ? "ALTA" : "MEDIA")
                    .mensaje("Pedido con umbral superado: total=" + evento.getTotal() + ", items=" + (evento.getItems() == null ? 0 : evento.getItems().size()))
                    .timestamp(Instant.now())
                    .build();

            kafkaTemplate.send(kafkaProperties.getTopicAlertas(), String.valueOf(evento.getPedidoId()), alerta)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Error publicando alerta para pedidoId={}", evento.getPedidoId(), ex);
                            return;
                        }
                        log.info("Alerta publicada para pedidoId={} en topic={}", evento.getPedidoId(), kafkaProperties.getTopicAlertas());
                    });
        }
    }
}
