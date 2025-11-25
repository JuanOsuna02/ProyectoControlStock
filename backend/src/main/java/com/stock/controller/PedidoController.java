package com.stock.controller;

import com.stock.dto.CrearPedidoRequest;
import com.stock.model.ItemPedido;
import com.stock.model.Pedido;
import com.stock.model.Producto;
import com.stock.service.PedidoService;
import com.stock.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * ============================================
 * CONTROLADOR REST DE PEDIDOS
 * ============================================
 * 
 * Maneja todas las operaciones relacionadas con pedidos.
 * 
 * ENDPOINTS:
 * 
 * | Método | URL                      | Acción                        |
 * |--------|--------------------------|-------------------------------|
 * | POST   | /api/pedidos             | Crear nuevo pedido            |
 * | GET    | /api/pedidos             | Obtener todos los pedidos     |
 * | GET    | /api/pedidos/5           | Obtener pedido con ID 5       |
 * | PUT    | /api/pedidos/5/estado    | Cambiar estado del pedido 5   |
 * | GET    | /api/pedidos/pendientes  | Obtener pedidos pendientes    |
 * | POST   | /api/pedidos/5/cancelar  | Cancelar pedido 5             |
 * 
 * 
 * FLUJO DE CREACIÓN DE PEDIDO:
 * 
 * 1. Frontend envía JSON con datos del pedido
 * 2. Controller valida los datos
 * 3. Controller convierte DTO a entidades
 * 4. PedidoService crea el pedido:
 *    - Valida stock
 *    - Guarda en BD
 *    - Reduce stock
 *    - Envía WhatsApp
 *    - Notifica WebSocket
 * 5. Controller devuelve el pedido creado
 */
@RestController
@RequestMapping("/api/pedidos")
@CrossOrigin(origins = "*")
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private ProductoService productoService;

    /**
     * POST /api/pedidos
     * 
     * CREA UN NUEVO PEDIDO
     * 
     * Este es el endpoint más importante de la aplicación.
     * 
     * Ejemplo de request (JSON):
     * {
     *   "nombreCliente": "Juan Pérez",
     *   "telefonoCliente": "+5491123456789",
     *   "direccionEntrega": "Av. Corrientes 1234",
     *   "items": [
     *     { "productoId": 1, "cantidad": 2 },
     *     { "productoId": 5, "cantidad": 1 }
     *   ]
     * }
     * 
     * Lo que pasa internamente:
     * 1. Spring convierte el JSON a CrearPedidoRequest (DTO)
     * 2. @Valid valida los datos (nombre obligatorio, items no vacíos, etc.)
     * 3. Convertimos el DTO a entidad Pedido
     * 4. PedidoService crea el pedido (valida stock, guarda, reduce stock, etc.)
     * 5. Devolvemos el pedido creado
     * 
     * Respuestas:
     * - Éxito: HTTP 201 + pedido creado
     * - Error de validación: HTTP 400 + mensaje de error
     * - Stock insuficiente: HTTP 400 + mensaje de error
     */
    @PostMapping
    public ResponseEntity<?> crearPedido(@Valid @RequestBody CrearPedidoRequest request) {
        try {
            // ═══════════════════════════════════════════════════════════
            // CONVERTIR DTO A ENTIDAD
            // ═══════════════════════════════════════════════════════════
            // El DTO solo tiene IDs de productos y cantidades.
            // Necesitamos crear los objetos Pedido y ItemPedido completos.
            
            Pedido pedido = new Pedido();
            pedido.setNombreCliente(request.getNombreCliente());
            pedido.setTelefonoCliente(request.getTelefonoCliente());
            pedido.setDireccionEntrega(request.getDireccionEntrega());
            pedido.setEstado(Pedido.EstadoPedido.PENDIENTE);

            // Convertir cada item del DTO a ItemPedido
            for (CrearPedidoRequest.ItemPedidoRequest itemRequest : request.getItems()) {
                
                // Buscar el producto en la BD
                Producto producto = productoService.obtenerProductoPorId(itemRequest.getProductoId())
                        .orElseThrow(() -> new RuntimeException(
                            "Producto no encontrado con ID: " + itemRequest.getProductoId()
                        ));

                // Crear el ItemPedido
                ItemPedido item = new ItemPedido();
                item.setProducto(producto);
                item.setCantidad(itemRequest.getCantidad());
                item.setPrecioUnitario(producto.getPrecio());  // Precio actual del producto

                // Agregar al pedido (mantiene la relación bidireccional)
                pedido.agregarItem(item);
            }

            // ═══════════════════════════════════════════════════════════
            // CREAR EL PEDIDO
            // ═══════════════════════════════════════════════════════════
            // El servicio hace: validar stock, guardar, reducir stock, 
            // enviar WhatsApp, notificar WebSocket
            
            Pedido pedidoCreado = pedidoService.crearPedido(pedido);
            
            // HTTP 201 Created
            return ResponseEntity.status(HttpStatus.CREATED).body(pedidoCreado);

        } catch (RuntimeException e) {
            // Si hay error (ej: stock insuficiente), devolver HTTP 400
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * GET /api/pedidos
     * 
     * Obtiene TODOS los pedidos.
     * Ordenados por fecha, más recientes primero.
     * 
     * Respuesta: HTTP 200 + lista de pedidos
     */
    @GetMapping
    public ResponseEntity<List<Pedido>> obtenerTodosLosPedidos() {
        List<Pedido> pedidos = pedidoService.obtenerTodosLosPedidos();
        return ResponseEntity.ok(pedidos);
    }

    /**
     * GET /api/pedidos/{id}
     * 
     * Obtiene UN pedido por ID.
     * 
     * Respuestas:
     * - Encontrado: HTTP 200 + pedido
     * - No encontrado: HTTP 404
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPedidoPorId(@PathVariable Long id) {
        try {
            Pedido pedido = pedidoService.obtenerPedidoPorId(id);
            return ResponseEntity.ok(pedido);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    /**
     * PUT /api/pedidos/{id}/estado
     * 
     * Actualiza el ESTADO de un pedido.
     * 
     * Ejemplo de request (JSON):
     * { "estado": "PREPARANDO" }
     * 
     * Estados válidos:
     * - PENDIENTE
     * - PREPARANDO
     * - ENVIADO
     * - ENTREGADO
     * - CANCELADO
     * 
     * También notifica por WebSocket para que todos vean el cambio.
     */
    @PutMapping("/{id}/estado")
    public ResponseEntity<?> actualizarEstadoPedido(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            // Obtener el estado del JSON
            String estadoStr = request.get("estado");
            
            if (estadoStr == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "El campo 'estado' es obligatorio");
                return ResponseEntity.badRequest().body(error);
            }
            
            // Convertir String a Enum
            Pedido.EstadoPedido nuevoEstado;
            try {
                nuevoEstado = Pedido.EstadoPedido.valueOf(estadoStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Estado inválido: " + estadoStr + 
                         ". Válidos: PENDIENTE, PREPARANDO, ENVIADO, ENTREGADO, CANCELADO");
                return ResponseEntity.badRequest().body(error);
            }
            
            // Actualizar estado
            Pedido pedido = pedidoService.actualizarEstadoPedido(id, nuevoEstado);
            return ResponseEntity.ok(pedido);
            
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    /**
     * GET /api/pedidos/pendientes
     * 
     * Obtiene todos los pedidos con estado PENDIENTE.
     * Útil para el panel de administración.
     */
    @GetMapping("/pendientes")
    public ResponseEntity<List<Pedido>> obtenerPedidosPendientes() {
        List<Pedido> pedidos = pedidoService.obtenerPedidosPendientes();
        return ResponseEntity.ok(pedidos);
    }

    /**
     * GET /api/pedidos/estado/{estado}
     * 
     * Obtiene pedidos por estado específico.
     * 
     * Ejemplos:
     * - /api/pedidos/estado/PREPARANDO
     * - /api/pedidos/estado/ENVIADO
     */
    @GetMapping("/estado/{estado}")
    public ResponseEntity<?> obtenerPedidosPorEstado(@PathVariable String estado) {
        try {
            Pedido.EstadoPedido estadoEnum = Pedido.EstadoPedido.valueOf(estado.toUpperCase());
            List<Pedido> pedidos = pedidoService.obtenerPedidosPorEstado(estadoEnum);
            return ResponseEntity.ok(pedidos);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Estado inválido: " + estado);
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * POST /api/pedidos/{id}/cancelar
     * 
     * Cancela un pedido.
     * 
     * IMPORTANTE: También devuelve el stock de los productos.
     * 
     * Solo se puede cancelar si está PENDIENTE o PREPARANDO.
     * No se puede cancelar un pedido ya ENVIADO o ENTREGADO.
     */
    @PostMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelarPedido(@PathVariable Long id) {
        try {
            Pedido pedido = pedidoService.cancelarPedido(id);
            return ResponseEntity.ok(pedido);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}

