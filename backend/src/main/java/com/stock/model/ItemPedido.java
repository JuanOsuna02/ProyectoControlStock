package com.stock.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * ============================================
 * ENTIDAD ITEM_PEDIDO
 * ============================================
 * 
 * Representa UN PRODUCTO dentro de un pedido.
 * Es la "línea" de un pedido.
 * 
 * ¿Por qué existe esta entidad?
 * Porque un pedido puede tener VARIOS productos,
 * y necesitamos guardar la CANTIDAD y el PRECIO de cada uno.
 * 
 * Ejemplo:
 * +----+-----------+-------------+----------+-----------------+
 * | id | pedido_id | producto_id | cantidad | precio_unitario |
 * +----+-----------+-------------+----------+-----------------+
 * | 1  | 1         | 5           | 2        | 5000.00         |
 * | 2  | 1         | 8           | 1        | 12000.00        |
 * | 3  | 1         | 3           | 3        | 800.00          |
 * +----+-----------+-------------+----------+-----------------+
 * 
 * Esto significa: El pedido 1 tiene:
 * - 2 unidades del producto 5 a $5000 c/u
 * - 1 unidad del producto 8 a $12000
 * - 3 unidades del producto 3 a $800 c/u
 * 
 * 
 * RELACIONES:
 * - Muchos ItemPedido pertenecen a UN Pedido (Many-to-One)
 * - Muchos ItemPedido referencian UN Producto (Many-to-One)
 */
@Entity
@Table(name = "items_pedido")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Pedido al que pertenece este item
     * 
     * @ManyToOne: Muchos items pueden pertenecer a un pedido
     * 
     * FetchType.LAZY: "Carga perezosa"
     *   No carga el Pedido hasta que lo necesites
     *   Mejora el rendimiento
     * 
     * @JoinColumn: Crea la columna "pedido_id" en esta tabla
     *   Es la clave foránea que conecta con la tabla pedidos
     * 
     * @JsonBackReference: Evita el loop infinito en JSON
     *   (ItemPedido -> Pedido -> Items -> ItemPedido -> ...)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", nullable = false)
    @JsonBackReference
    private Pedido pedido;

    /**
     * Producto que se está pidiendo
     * 
     * @ManyToOne: Muchos items pueden referenciar el mismo producto
     *   (Varios pedidos pueden pedir el mismo producto)
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    /**
     * Cantidad del producto pedido
     */
    @Column(nullable = false)
    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private Integer cantidad;

    /**
     * Precio unitario AL MOMENTO del pedido
     * 
     * ¿Por qué guardamos el precio aquí?
     * Porque el precio del producto puede CAMBIAR después.
     * 
     * Ejemplo:
     * - Hoy: Remera a $5000
     * - Cliente hace pedido (guardamos $5000 en precio_unitario)
     * - Mañana: Subo el precio a $6000
     * - El pedido de ayer sigue con $5000 (correcto!)
     * 
     * Si solo guardáramos el producto_id, el total cambiaría
     * cada vez que cambies los precios. ¡Un desastre contable!
     */
    @Column(nullable = false, precision = 10, scale = 2)
    @NotNull(message = "El precio unitario es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
    private BigDecimal precioUnitario;

    /**
     * Calcula el subtotal de este item
     * 
     * Subtotal = precio × cantidad
     * 
     * @Transient: No se guarda en la BD, se calcula
     */
    @Transient
    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }
}

