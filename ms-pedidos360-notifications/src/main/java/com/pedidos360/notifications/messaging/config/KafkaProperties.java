package com.pedidos360.notifications.messaging.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "pedidos360.kafka")
public class KafkaProperties {
    private String topicEventos;
    private String topicAlertas;
    private String groupNotificaciones;
    private String groupMonitorAlertas;
    private String groupReaccionAlertas;
    private String alertThresholdTotal;
    private String alertThresholdItems;
}
