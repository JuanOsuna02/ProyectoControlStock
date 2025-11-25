package com.stock.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ============================================
 * ENTIDAD PEDIDO
 * ============================================
 * 
 * Representa un PEDIDO realizado por un cliente.
 * 
 * Un pedido contiene:
 * - Información del cliente (nombre, teléfono, dirección)
 * - Lista de productos pedidos (items)
 * - Estado del pedido (pendiente, preparando, enviado, etc.)
 * - Fecha de creación
 * 
 * RELACIÓN CON ITEMS:
 * Un Pedido tiene MUCHOS ItemPedido (One-to-Many)
 * 
 * Ejemplo:
 * Pedido #1 (Juan, +54911...)
 *   ├── Item: 2x Remera ($5000 c/u)
 *   ├── Item: 1x Pantalón ($12000)
 *   └── Item: 3x Medias ($800 c/u)
 *   Total: $24400
 */
@Entity
@Table(name = "pedidos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Fecha y hora cuando se creó el pedido
     * 
     * LocalDateTime: Tipo de Java para fecha + hora
     * updatable = false: Una vez creado, no se puede modificar
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    /**
     * Estado actual del pedido
     * 
     * @Enumerated(EnumType.STRING): Guarda el texto del enum en la BD
     * En vez de guardar 0, 1, 2... guarda "PENDIENTE", "PREPARANDO", etc.
     * Más fácil de entender si miras la BD directamente.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPedido estado;

    /**
     * Nombre del cliente que hace el pedido
     */
    @Column(nullable = false, length = 100)
    @NotBlank(message = "El nombre del cliente es obligatorio")
    private String nombreCliente;

    /**
     * Teléfono del cliente
     * 
     * @Pattern: Valida que sea un número de teléfono válido
     * Acepta formatos como: +5491123456789, 1123456789
     */
    @Column(nullable = false, length = 20)
    @NotBlank(message = "El teléfono es obligatorio")
    private String telefonoCliente;

    /**
     * Dirección de entrega (opcional)
     */
    @Column(length = 200)
    private String direccionEntrega;

    /**
     * Lista de items del pedido
     * 
     * @OneToMany: Un pedido tiene muchos items
     * 
     * mappedBy = "pedido": 
     *   El campo "pedido" en ItemPedido mantiene la relación
     *   (es la columna con la clave foránea)
     * 
     * cascade = CascadeType.ALL:
     *   Si guardas un Pedido, también se guardan sus Items
     *   Si borras un Pedido, también se borran sus Items
     * 
     * orphanRemoval = true:
     *   Si quitas un Item de la lista, se borra de la BD
     * 
     * @JsonManagedReference: Evita loops infinitos al convertir a JSON
     *   (Pedido -> Items -> Pedido -> Items -> ...)
     */
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<ItemPedido> items = new ArrayList<>();

    /**
     * Calcula el TOTAL del pedido
     * 
     * @Transient: Este campo NO se guarda en la BD
     * Se calcula cada vez que lo necesitas
     * 
     * Suma: (precio × cantidad) de cada item
     */
    @Transient
    public BigDecimal getTotal() {
        return items.stream()
                .map(item -> item.getPrecioUnitario().multiply(BigDecimal.valueOf(item.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Método helper para agregar un item al pedido
     * 
     * Mantiene la relación bidireccional:
     * - El pedido tiene el item en su lista
     * - El item sabe a qué pedido pertenece
     */
    public void agregarItem(ItemPedido item) {
        items.add(item);
        item.setPedido(this);
    }

    /**
     * Estados posibles de un pedido
     * 
     * Enum: Es un tipo que solo puede tener ciertos valores
     * Más seguro que usar Strings como "pendiente", "Pendiente", "PENDIENTE"
     */
    public enum EstadoPedido {
        PENDIENTE,      // Recién creado, esperando preparación
        PREPARANDO,     // El negocio está preparando el pedido
        ENVIADO,        // Ya fue despachado/enviado
        ENTREGADO,      // Cliente lo recibió
        CANCELADO       // Se canceló
    }

    /**
     * @PrePersist: Se ejecuta ANTES de guardar en la BD
     * 
     * Inicializa valores por defecto:
     * - Fecha de creación = ahora
     * - Estado = PENDIENTE
     */
    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        if (estado == null) {
            estado = EstadoPedido.PENDIENTE;
        }
    }
}

