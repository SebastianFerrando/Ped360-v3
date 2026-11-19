package com.pedidos360.notifications.messaging.consumer;

import com.pedidos360.notifications.messaging.config.KafkaProperties;
import com.pedidos360.notifications.messaging.dto.PedidoEvento;
import com.pedidos360.notifications.service.AlertMonitorService;
import com.pedidos360.notifications.service.NotificacionTrackerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PedidoEventConsumer {

    private final NotificacionTrackerService trackerService;
    private final AlertMonitorService alertMonitorService;
    private final KafkaProperties kafkaProperties;

    @KafkaListener(topics = "${pedidos360.kafka.topic-eventos}", groupId = "${pedidos360.kafka.group-notificaciones}")
    public void recibirEvento(@Payload PedidoEvento evento) {
        if (evento == null) {
            throw new IllegalArgumentException("Evento Kafka nulo");
        }

        trackerService.registrarEvento(evento.getTipoEvento(), evento.getDetalle(), evento.getPedidoId());
        alertMonitorService.revisar(evento);
        log.info("Evento recibido en grupo {}: pedidoId={} tipoEvento={} total={}", 
                kafkaProperties.getGroupNotificaciones(), evento.getPedidoId(), evento.getTipoEvento(), evento.getTotal());
    }
}
