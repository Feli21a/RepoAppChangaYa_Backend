package com.changaya.changaya_backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // 🔹 /topic → canales de salida (suscripciones)
        // 🔹 /app → destinos de entrada (mensajes que envía el cliente)
        config.enableSimpleBroker("/topic");
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // ✅ Endpoint principal usado por Flutter: WebSocket nativo
        registry.addEndpoint("/ws/websocket")
                .setAllowedOriginPatterns("*");

        // ✅ Endpoint alternativo (solo para debug web o Postman)
        registry.addEndpoint("/ws/websocket")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }
}
