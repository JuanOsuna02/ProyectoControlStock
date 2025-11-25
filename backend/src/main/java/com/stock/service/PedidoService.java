package com.stock.service;

import com.stock.model.ItemPedido;
import com.stock.model.Pedido;
import com.stock.model.Producto;
import com.stock.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * ============================================
 * SERVICIO DE PEDIDOS
 * ============================================
 * 
 * Este es el servicio MÁS IMPORTANTE de la aplicación.
 * Contiene toda la lógica para crear y gestionar pedidos.
 * 
 * FLUJO DE CREACIÓN DE PEDIDO:
 * 
 * 1. Cliente envía pedido desde el frontend
 * 2. Controller recibe la petición y llama a este servicio
 * 3. Este servicio:
 *    a. Valida que todos los productos existan
 *    b. Valida que haya stock suficiente
 *    c. Guarda el pedido en la base de datos
 *    d. Reduce el stock de cada producto
 *    e. Envía notificación por WhatsApp
 *    f. Notifica por WebSocket a todos los conectados
 * 4. Devuelve el pedido creado al frontend
 * 
 * Si ALGO FALLA en cualquier paso, @Transactional revierte TODO.
 * Esto evita inconsistencias (ej: stock reducido pero pedido no guardado)
 */
@Service
@Transactional
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private WhatsAppService whatsAppService;

    @Autowired
    private WebSocketService webSocketService;

    /**
     * CREA UN NUEVO PEDIDO
     * 
     * Este método orquesta todo el proceso de creación.
     * 
     * @param pedido El pedido a crear (con items)
     * @return El pedido guardado (con ID asignado)
     * @throws RuntimeException si no hay stock suficiente
     */
    public Pedido crearPedido(Pedido pedido) {
        
        // ═══════════════════════════════════════════════════════════
        // PASO 1: VALIDAR STOCK DE TODOS LOS PRODUCTOS
        // ═══════════════════════════════════════════════════════════
        // Antes de hacer cualquier cosa, verificamos que haya stock
        // de TODOS los productos del pedido.
        
        for (ItemPedido item : pedido.getItems()) {
            // Buscar el producto en la BD
            Producto producto = productoService.obtenerProductoPorId(item.getProducto().getId())
                    .orElseThrow(() -> new RuntimeException(
                        "Producto no encontrado con ID: " + item.getProducto().getId()
                    ));
            
            // Verificar stock
            if (producto.getStock() < item.getCantidad()) {
                throw new RuntimeException(
                    "Stock insuficiente para '" + producto.getNombre() + "'. " +
                    "Disponible: " + producto.getStock() + ", " +
                    "Solicitado: " + item.getCantidad()
                );
            }
            
            // Guardar el precio actual del producto
            // (importante: el precio puede cambiar después)
            item.setPrecioUnitario(producto.getPrecio());
            
            // Guardar referencia completa al producto
            item.setProducto(producto);
        }

        // ═══════════════════════════════════════════════════════════
        // PASO 2: GUARDAR EL PEDIDO EN LA BASE DE DATOS
        // ═══════════════════════════════════════════════════════════
        // cascade = ALL hace que también se guarden los items
        
        Pedido pedidoGuardado = pedidoRepository.save(pedido);
        System.out.println("✅ Pedido #" + pedidoGuardado.getId() + " guardado en BD");

        // ═══════════════════════════════════════════════════════════
        // PASO 3: REDUCIR STOCK DE CADA PRODUCTO
        // ═══════════════════════════════════════════════════════════
        
        for (ItemPedido item : pedidoGuardado.getItems()) {
            productoService.reducirStock(
                item.getProducto().getId(), 
                item.getCantidad()
            );
            System.out.println("📦 Stock reducido: " + item.getProducto().getNombre() + 
                             " (-" + item.getCantidad() + ")");
        }

        // ═══════════════════════════════════════════════════════════
        // PASO 4: ENVIAR WHATSAPP
        // ═══════════════════════════════════════════════════════════
        // Si falla WhatsApp, NO cancelamos el pedido (ya está guardado)
        
        try {
            whatsAppService.enviarPedidoPorWhatsApp(pedidoGuardado);
        } catch (Exception e) {
            // Solo logueamos el error, no fallamos el pedido
            System.err.println("⚠️ Error al enviar WhatsApp (pedido guardado igualmente): " + e.getMessage());
        }

        // ═══════════════════════════════════════════════════════════
        // PASO 5: NOTIFICAR POR WEBSOCKET
        // ═══════════════════════════════════════════════════════════
        // Todos los clientes conectados reciben la notificación
        
        try {
            webSocketService.notificarNuevoPedido(pedidoGuardado);
        } catch (Exception e) {
            System.err.println("⚠️ Error al notificar WebSocket: " + e.getMessage());
        }

        return pedidoGuardado;
    }

    /**
     * Obtiene TODOS los pedidos
     * 
     * Ordenados por fecha, más recientes primero
     */
    public List<Pedido> obtenerTodosLosPedidos() {
        return pedidoRepository.findAllByOrderByFechaCreacionDesc();
    }

    /**
     * Obtiene un pedido por ID
     * 
     * @throws RuntimeException si no existe
     */
    public Pedido obtenerPedidoPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado con ID: " + id));
    }

    /**
     * Actualiza el ESTADO de un pedido
     * 
     * Estados posibles:
     * - PENDIENTE: Recién creado
     * - PREPARANDO: Se está preparando
     * - ENVIADO: Ya fue despachado
     * - ENTREGADO: Cliente lo recibió
     * - CANCELADO: Se canceló
     * 
     * También notifica por WebSocket
     */
    public Pedido actualizarEstadoPedido(Long id, Pedido.EstadoPedido nuevoEstado) {
        Pedido pedido = obtenerPedidoPorId(id);
        
        Pedido.EstadoPedido estadoAnterior = pedido.getEstado();
        pedido.setEstado(nuevoEstado);
        
        Pedido pedidoActualizado = pedidoRepository.save(pedido);
        
        System.out.println("📋 Pedido #" + id + ": " + estadoAnterior + " → " + nuevoEstado);
        
        // Notificar cambio de estado
        webSocketService.notificarCambioEstadoPedido(pedidoActualizado);
        
        return pedidoActualizado;
    }

    /**
     * Obtiene pedidos PENDIENTES
     * 
     * Útil para la vista de administrador
     */
    public List<Pedido> obtenerPedidosPendientes() {
        return pedidoRepository.findByEstadoOrderByFechaCreacionDesc(
            Pedido.EstadoPedido.PENDIENTE
        );
    }

    /**
     * Obtiene pedidos por estado específico
     */
    public List<Pedido> obtenerPedidosPorEstado(Pedido.EstadoPedido estado) {
        return pedidoRepository.findByEstadoOrderByFechaCreacionDesc(estado);
    }

    /**
     * Cancela un pedido
     * 
     * IMPORTANTE: También devuelve el stock
     */
    public Pedido cancelarPedido(Long id) {
        Pedido pedido = obtenerPedidoPorId(id);
        
        // Solo se puede cancelar si está PENDIENTE o PREPARANDO
        if (pedido.getEstado() == Pedido.EstadoPedido.ENVIADO || 
            pedido.getEstado() == Pedido.EstadoPedido.ENTREGADO) {
            throw new RuntimeException("No se puede cancelar un pedido ya enviado/entregado");
        }
        
        // Devolver stock
        for (ItemPedido item : pedido.getItems()) {
            productoService.aumentarStock(
                item.getProducto().getId(), 
                item.getCantidad()
            );
            System.out.println("📦 Stock devuelto: " + item.getProducto().getNombre() + 
                             " (+" + item.getCantidad() + ")");
        }
        
        // Cambiar estado
        pedido.setEstado(Pedido.EstadoPedido.CANCELADO);
        Pedido pedidoCancelado = pedidoRepository.save(pedido);
        
        // Notificar
        webSocketService.notificarCambioEstadoPedido(pedidoCancelado);
        
        return pedidoCancelado;
    }
}

