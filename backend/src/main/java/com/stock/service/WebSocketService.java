package com.stock.service;

import com.stock.model.Pedido;
import com.stock.model.Producto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * ============================================
 * SERVICIO DE WEBSOCKET (TIEMPO REAL)
 * ============================================
 * 
 * ¿QUÉ ES WEBSOCKET?
 * 
 * Normalmente en HTTP:
 * 1. Cliente pregunta → Servidor responde
 * 2. Conexión se cierra
 * 3. Para nueva info, cliente debe preguntar de nuevo
 * 
 * Con WebSocket:
 * 1. Cliente se conecta → Conexión queda ABIERTA
 * 2. Servidor puede enviar mensajes CUANDO QUIERA
 * 3. Cliente recibe al instante (sin preguntar)
 * 
 * 
 * EJEMPLO PRÁCTICO:
 * 
 * Sin WebSocket (polling):
 * - Cada 5 segundos: "¿Hay pedidos nuevos?"
 * - Servidor: "No" / "Sí, acá está"
 * - Ineficiente, lento, gasta recursos
 * 
 * Con WebSocket:
 * - Cliente: "Avisame si hay pedidos nuevos"
 * - Servidor: (cuando llega pedido) "¡Nuevo pedido!"
 * - Cliente lo muestra AL INSTANTE
 * 
 * 
 * ¿CÓMO FUNCIONA AQUÍ?
 * 
 * Usamos STOMP (Simple Text Oriented Messaging Protocol):
 * - Es un protocolo sobre WebSocket
 * - Permite suscribirse a "topics" (canales)
 * 
 * Topics de nuestra app:
 * - /topic/pedidos → Notificaciones de pedidos
 * - /topic/stock → Actualizaciones de stock
 * 
 * El frontend se suscribe a estos topics y recibe
 * los mensajes automáticamente.
 */
@Service
public class WebSocketService {

    /**
     * SimpMessagingTemplate: Clase de Spring para enviar mensajes WebSocket
     * 
     * "Simp" = Simple Messaging
     */
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * Notifica a todos los clientes conectados sobre un NUEVO PEDIDO
     * 
     * Uso:
     * 1. Cliente hace pedido
     * 2. Se guarda en BD
     * 3. Llamamos a este método
     * 4. Todos los navegadores conectados reciben la notificación
     * 
     * @param pedido El pedido recién creado
     */
    public void notificarNuevoPedido(Pedido pedido) {
        // convertAndSend():
        // - Convierte el objeto a JSON
        // - Lo envía al topic especificado
        // - Todos los suscritos lo reciben
        
        messagingTemplate.convertAndSend("/topic/pedidos", new PedidoNotificacion(
            "NUEVO_PEDIDO",
            pedido.getId(),
            "Nuevo pedido de " + pedido.getNombreCliente(),
            pedido
        ));
        
        System.out.println("📡 WebSocket: Notificado nuevo pedido #" + pedido.getId());
    }

    /**
     * Notifica cambio de ESTADO de un pedido
     * 
     * Ejemplo: Pedido #5 pasó de PENDIENTE a PREPARANDO
     */
    public void notificarCambioEstadoPedido(Pedido pedido) {
        messagingTemplate.convertAndSend("/topic/pedidos", new PedidoNotificacion(
            "CAMBIO_ESTADO",
            pedido.getId(),
            "Pedido #" + pedido.getId() + " ahora está: " + pedido.getEstado(),
            pedido
        ));
        
        System.out.println("📡 WebSocket: Pedido #" + pedido.getId() + " → " + pedido.getEstado());
    }

    /**
     * Notifica actualización de STOCK
     * 
     * Cuando cambia el stock de un producto,
     * todos los clientes ven el nuevo valor.
     */
    public void notificarActualizacionStock(Producto producto) {
        messagingTemplate.convertAndSend("/topic/stock", new StockNotificacion(
            producto.getId(),
            producto.getNombre(),
            producto.getStock()
        ));
        
        System.out.println("📡 WebSocket: Stock de '" + producto.getNombre() + "' → " + producto.getStock());
    }

    /**
     * Clase interna para notificaciones de pedidos
     * 
     * Se convierte a JSON así:
     * {
     *   "tipo": "NUEVO_PEDIDO",
     *   "pedidoId": 5,
     *   "mensaje": "Nuevo pedido de Juan",
     *   "pedido": { ... }
     * }
     */
    public static class PedidoNotificacion {
        private String tipo;
        private Long pedidoId;
        private String mensaje;
        private Pedido pedido;

        public PedidoNotificacion(String tipo, Long pedidoId, String mensaje, Pedido pedido) {
            this.tipo = tipo;
            this.pedidoId = pedidoId;
            this.mensaje = mensaje;
            this.pedido = pedido;
        }

        // Getters (necesarios para que Jackson convierta a JSON)
        public String getTipo() { return tipo; }
        public Long getPedidoId() { return pedidoId; }
        public String getMensaje() { return mensaje; }
        public Pedido getPedido() { return pedido; }
    }

    /**
     * Clase interna para notificaciones de stock
     */
    public static class StockNotificacion {
        private Long productoId;
        private String nombreProducto;
        private Integer nuevoStock;

        public StockNotificacion(Long productoId, String nombreProducto, Integer nuevoStock) {
            this.productoId = productoId;
            this.nombreProducto = nombreProducto;
            this.nuevoStock = nuevoStock;
        }

        public Long getProductoId() { return productoId; }
        public String getNombreProducto() { return nombreProducto; }
        public Integer getNuevoStock() { return nuevoStock; }
    }
}

