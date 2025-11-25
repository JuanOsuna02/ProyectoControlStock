package com.stock.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * ============================================
 * DTO - DATA TRANSFER OBJECT
 * ============================================
 * 
 * ¿Qué es un DTO?
 * Es un objeto que usamos SOLO para transferir datos.
 * NO es una entidad de base de datos.
 * 
 * ¿Por qué usar DTOs en vez de las entidades directamente?
 * 
 * 1. SEGURIDAD:
 *    - Controlás exactamente qué datos acepta la API
 *    - Evitás que envíen datos que no deberían (ej: id, fechaCreacion)
 * 
 * 2. VALIDACIÓN:
 *    - Podés validar los datos antes de procesarlos
 *    - Errores claros si algo está mal
 * 
 * 3. DESACOPLAMIENTO:
 *    - Si cambiás la entidad, no afecta la API
 *    - El frontend no necesita conocer la estructura interna
 * 
 * 
 * EJEMPLO DE USO:
 * 
 * El frontend envía este JSON:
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
 * Spring lo convierte automáticamente a este objeto DTO.
 * Luego en el Controller/Service, convertimos el DTO a entidades.
 */
@Data  // Lombok: genera getters, setters, toString, equals, hashCode
public class CrearPedidoRequest {

    /**
     * Nombre del cliente
     * 
     * @NotBlank: No puede ser null, vacío, ni solo espacios
     * 
     * Ejemplos:
     * - null → ❌ Error
     * - "" → ❌ Error
     * - "   " → ❌ Error (solo espacios)
     * - "Juan" → ✅ OK
     */
    @NotBlank(message = "El nombre del cliente es obligatorio")
    private String nombreCliente;

    /**
     * Teléfono del cliente
     */
    @NotBlank(message = "El teléfono es obligatorio")
    private String telefonoCliente;

    /**
     * Dirección de entrega (opcional)
     * 
     * No tiene @NotBlank, entonces puede ser null o vacío
     */
    private String direccionEntrega;

    /**
     * Lista de productos del pedido
     * 
     * @NotEmpty: La lista no puede estar vacía
     *   (tiene que tener al menos 1 item)
     * 
     * @Valid: Valida también los objetos DENTRO de la lista
     *   Cada ItemPedidoRequest también se valida
     */
    @NotEmpty(message = "El pedido debe tener al menos un producto")
    @Valid
    private List<ItemPedidoRequest> items;

    /**
     * ============================================
     * CLASE INTERNA: ItemPedidoRequest
     * ============================================
     * 
     * Representa UN producto dentro del pedido.
     * Solo necesitamos el ID del producto y la cantidad.
     * 
     * El precio lo obtenemos del producto en la BD
     * (no confiamos en el precio que envía el frontend)
     */
    @Data
    public static class ItemPedidoRequest {
        
        /**
         * ID del producto a pedir
         * 
         * @NotNull: Debe estar presente
         */
        @NotNull(message = "El ID del producto es obligatorio")
        private Long productoId;
        
        /**
         * Cantidad a pedir
         * 
         * @Min(1): Debe ser al menos 1
         */
        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser al menos 1")
        private Integer cantidad;
    }
}

