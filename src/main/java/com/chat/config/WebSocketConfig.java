package com.chat.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocket Configuration
 *
 * Architecture:
 *  Client  ──STOMP──►  /app/chat.send      ──► ChatController ──► /topic/public
 *  Client  ──STOMP──►  /app/chat.addUser   ──► ChatController ──► /topic/public
 *  Client  ◄──────────────────────────────────── Message Broker (/topic)
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Enable an in-memory message broker with destinations prefixed with /topic
        // /topic  → broadcast to all subscribers (public chat)
        // /queue  → send to a specific user (private, not used here)
        config.enableSimpleBroker("/topic", "/queue");

        // Prefix for messages bound for @MessageMapping methods in controllers
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // The WebSocket handshake endpoint clients connect to.
        // SockJS is a fallback for browsers that don't support native WebSocket.
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")  // Allow all origins (restrict in production)
                .withSockJS();

        // Also register a plain WebSocket endpoint (no SockJS fallback)
        registry.addEndpoint("/ws-native")
                .setAllowedOriginPatterns("*");
    }
}
