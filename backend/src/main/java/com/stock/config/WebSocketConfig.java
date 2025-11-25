package com.stock.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * ============================================
 * CONFIGURACIÓN DE WEBSOCKET
 * ============================================
 * 
 * Esta clase configura WebSocket para comunicación en tiempo real.
 * 
 * 
 * ¿QUÉ ES WEBSOCKET?
 * ══════════════════
 * 
 * Comunicación HTTP normal:
 * ┌────────┐         ┌────────┐
 * │ Cliente│─request→│ Server │
 * │        │←response│        │
 * └────────┘         └────────┘
 * La conexión se cierra después de cada request.
 * Si querés saber si hay algo nuevo, tenés que preguntar de nuevo.
 * 
 * Comunicación WebSocket:
 * ┌────────┐═════════════════┌────────┐
 * │ Cliente│←──────────────→│ Server │
 * └────────┘ conexión abierta└────────┘
 * La conexión queda ABIERTA.
 * El servidor puede enviar mensajes CUANDO QUIERA.
 * 
 * 
 * ¿QUÉ ES STOMP?
 * ══════════════
 * 
 * STOMP = Simple Text Oriented Messaging Protocol
 * 
 * Es un protocolo SOBRE WebSocket que permite:
 * - Suscribirse a "topics" (canales)
 * - Enviar mensajes a topics específicos
 * - Formato de mensajes estructurado
 * 
 * Ejemplo:
 * - Cliente se suscribe a "/topic/pedidos"
 * - Servidor envía mensaje a "/topic/pedidos"
 * - TODOS los clientes suscritos lo reciben
 * 
 * 
 * NUESTRA CONFIGURACIÓN:
 * ══════════════════════
 * 
 * Endpoint: /ws
 *   - Los clientes se conectan a: ws://localhost:8080/ws
 * 
 * Topic: /topic/pedidos
 *   - Para notificaciones de pedidos nuevos y cambios de estado
 * 
 * Topic: /topic/stock
 *   - Para actualizaciones de stock
 * 
 * 
 * ANOTACIONES:
 * ════════════
 * 
 * @Configuration: "Esta clase contiene configuración de Spring"
 * 
 * @EnableWebSocketMessageBroker: "Activá el soporte de WebSocket con STOMP"
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    /**
     * Configura el MESSAGE BROKER
     * 
     * ¿Qué es un Message Broker?
     * Es el "intermediario" que recibe mensajes y los distribuye
     * a todos los clientes suscritos.
     * 
     * Usamos un broker "simple" en memoria (viene incluido en Spring).
     * Para apps muy grandes podrías usar RabbitMQ o ActiveMQ.
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        
        // ═══════════════════════════════════════════════════════════
        // SIMPLE BROKER
        // ═══════════════════════════════════════════════════════════
        // enableSimpleBroker("/topic"):
        // - Activa un broker en memoria
        // - "/topic" es el prefijo para canales donde el SERVIDOR envía mensajes
        // - Los clientes se suscriben a estos canales
        //
        // Ejemplos de topics:
        // - /topic/pedidos → Notificaciones de pedidos
        // - /topic/stock → Actualizaciones de stock
        
        config.enableSimpleBroker("/topic");
        
        // ═══════════════════════════════════════════════════════════
        // APPLICATION DESTINATION PREFIX
        // ═══════════════════════════════════════════════════════════
        // setApplicationDestinationPrefixes("/app"):
        // - Prefijo para mensajes del CLIENTE al servidor
        // - Si el cliente quiere enviar algo, usa /app/...
        //
        // Ejemplo:
        // - Cliente envía a: /app/chat
        // - Spring lo recibe en un @MessageMapping("/chat")
        
        config.setApplicationDestinationPrefixes("/app");
    }

    /**
     * Registra los ENDPOINTS de WebSocket
     * 
     * Endpoint = URL donde los clientes se conectan
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        
        // ═══════════════════════════════════════════════════════════
        // ENDPOINT /ws
        // ═══════════════════════════════════════════════════════════
        // addEndpoint("/ws"):
        // - Los clientes se conectan a: ws://localhost:8080/ws
        //
        // setAllowedOriginPatterns("*"):
        // - Permite conexiones desde cualquier origen
        // - En producción, limitá a tu dominio: "https://mitienda.com"
        //
        // withSockJS():
        // - Habilita fallback a SockJS
        // - SockJS simula WebSocket en navegadores que no lo soportan
        // - Usa polling, long-polling, iframe, etc. como alternativas
        
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }
}

