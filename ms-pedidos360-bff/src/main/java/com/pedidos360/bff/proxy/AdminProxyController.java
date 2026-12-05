package com.pedidos360.bff.proxy;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

/** Expone el administrador de RabbitMQ (solo rol Admin, ver SecurityConfig). */
@RestController
public class AdminProxyController {

    private final ProxyService proxyService;
    private final RestClient rabbitAdminRestClient;

    public AdminProxyController(
            ProxyService proxyService,
            @Qualifier("rabbitAdminRestClient") RestClient rabbitAdminRestClient) {
        this.proxyService = proxyService;
        this.rabbitAdminRestClient = rabbitAdminRestClient;
    }

    @RequestMapping("/api/admin/rabbit/**")
    public ResponseEntity<byte[]> proxyRabbitAdmin(HttpServletRequest request) {
        return proxyService.reenviar(rabbitAdminRestClient, request, "/api/admin/rabbit");
    }
}
