package com.pedidos360.orders.messaging.producer;

import com.pedidos360.orders.messaging.config.KafkaProperties;
import com.pedidos360.orders.messaging.dto.PedidoEvento;
import com.pedidos360.orders.messaging.dto.PedidoMensaje;
import com.pedidos360.orders.model.Pedido;
import com.pedidos360.orders.model.PedidoItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class PedidoKafkaProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaProperties kafkaProperties;

    public void publicarPedidoCreado(Pedido pedido) {
        publicarEvento(pedido, PedidoEvento.TipoEvento.CREADO, "Pedido creado");
    }

    public void publicarPedidoAceptado(Pedido pedido) {
        publicarEvento(pedido, PedidoEvento.TipoEvento.ACEPTADO, "Pedido aceptado");
    }

    public void publicarPedidoDespachado(Pedido pedido) {
        publicarEvento(pedido, PedidoEvento.TipoEvento.DESPACHADO, "Pedido despachado"); 
    }

    public void publicarEvento(Pedido pedido, PedidoEvento.TipoEvento tipoEvento, String detalle) {
        PedidoEvento evento = PedidoEvento.builder()
                .eventoId(java.util.UUID.randomUUID().toString())
                .tipoEvento(tipoEvento.name())
                .pedidoId(pedido.getId())
                .clienteId(pedido.getClienteId())
                .estado(pedido.getEstado().name())
                .total(pedido.calcularTotal())
                .timestamp(Instant.now())
                .detalle(detalle)
                .forzarFalloParaDlq(false)
                .items(pedido.getItems().stream().map(this::itemEvento).toList())
                .build();

        publicar(kafkaProperties.getTopicEventos(), String.valueOf(evento.getPedidoId()), evento);
    }

    private PedidoEvento.ItemEvento itemEvento(PedidoItem item) {
        return PedidoEvento.ItemEvento.builder()
                .productoId(item.getProductoId())
                .nombreProducto(item.getNombreProducto())
                .cantidad(item.getCantidad())
                .precioUnitario(item.getPrecioUnitario())
                .build();
    }

    private void publicar(String topic, String key, PedidoEvento evento) {
        kafkaTemplate.send(topic, key, evento)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("No se pudo publicar el evento Kafka del pedido id={} en topic {}",
                                evento.getPedidoId(), topic, ex);
                        return;
                    }
                    var metadata = result.getRecordMetadata();
                    log.info("Evento Kafka publicado en topic={} partition={} offset={} key={} pedidoId={}",
                            metadata.topic(), metadata.partition(), metadata.offset(), key, evento.getPedidoId());
                });
    }
}
