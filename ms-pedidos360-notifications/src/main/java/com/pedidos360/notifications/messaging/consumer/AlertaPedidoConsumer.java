package com.pedidos360.notifications.messaging.consumer;

import com.pedidos360.notifications.messaging.dto.AlertaPedido;
import com.pedidos360.notifications.service.NotificacionTrackerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AlertaPedidoConsumer {

    private final NotificacionTrackerService trackerService;

    @KafkaListener(topics = "${pedidos360.kafka.topic-alertas}", groupId = "${pedidos360.kafka.group-reaccion-alertas}",
            containerFactory = "alertaKafkaListenerContainerFactory")
    public void recibirAlerta(@Payload AlertaPedido alerta) {
        if (alerta == null) {
            throw new IllegalArgumentException("Alerta Kafka nula");
        }

        trackerService.registrarEvento("ALERTA", alerta.getMensaje(), alerta.getPedidoId());
        log.info("Alerta procesada: pedidoId={} nivel={} mensaje={}",
                alerta.getPedidoId(), alerta.getNivel(), alerta.getMensaje());
    }
}
