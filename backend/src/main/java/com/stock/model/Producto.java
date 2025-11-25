package com.stock.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * ============================================
 * ENTIDAD PRODUCTO
 * ============================================
 * 
 * Esta clase representa un PRODUCTO en tu tienda.
 * Spring la convierte automáticamente en una TABLA en la base de datos.
 * 
 * Tabla resultante en la BD:
 * +----+----------+-------------+--------+-------+------------+--------+
 * | id | nombre   | descripcion | precio | stock | imagen_url | activo |
 * +----+----------+-------------+--------+-------+------------+--------+
 * | 1  | Remera   | Algodón     | 5000   | 25    | http://... | true   |
 * | 2  | Pantalón | Jean azul   | 12000  | 10    | http://... | true   |
 * +----+----------+-------------+--------+-------+------------+--------+
 * 
 * 
 * ¿QUÉ SIGNIFICAN LAS ANOTACIONES?
 * 
 * @Entity: "Esta clase es una tabla en la base de datos"
 * @Table: "La tabla se llama 'productos'"
 * @Data: Lombok genera automáticamente getters, setters, toString, equals, hashCode
 * @NoArgsConstructor: Lombok crea un constructor vacío (requerido por JPA)
 * @AllArgsConstructor: Lombok crea un constructor con todos los campos
 */
@Entity
@Table(name = "productos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    /**
     * ID del producto - Clave primaria
     * 
     * @Id: "Este campo es la clave primaria (identificador único)"
     * @GeneratedValue: "El ID se genera automáticamente"
     * GenerationType.IDENTITY: "Usa auto-increment de la BD (1, 2, 3...)"
     * 
     * Nunca asignas el ID manualmente, la BD lo hace sola.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre del producto
     * 
     * @Column: Configuración de la columna en la BD
     *   - nullable = false: No puede ser NULL (obligatorio)
     *   - length = 100: Máximo 100 caracteres
     * 
     * @NotBlank: Validación - No puede estar vacío ni ser solo espacios
     * @Size: Validación - Entre 2 y 100 caracteres
     * 
     * Si alguien intenta guardar un producto sin nombre,
     * Spring rechaza la operación con un mensaje de error.
     */
    @Column(nullable = false, length = 100)
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String nombre;

    /**
     * Descripción del producto (opcional)
     */
    @Column(length = 500)
    @Size(max = 500, message = "La descripción no puede exceder 500 caracteres")
    private String descripcion;

    /**
     * Precio del producto
     * 
     * BigDecimal: Tipo especial para dinero
     * ¿Por qué no double? Porque double tiene errores de precisión
     * Ejemplo: 0.1 + 0.2 = 0.30000000000000004 con double
     * BigDecimal es exacto: 0.1 + 0.2 = 0.3
     * 
     * @DecimalMin: El precio debe ser mayor a 0.01
     */
    @Column(nullable = false, precision = 10, scale = 2)
    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
    private BigDecimal precio;

    /**
     * Stock disponible (cantidad en inventario)
     * 
     * @Min(0): No puede ser negativo
     */
    @Column(nullable = false)
    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stock;

    /**
     * URL de la imagen del producto (opcional)
     * Puede ser una URL de internet o de tu servidor
     */
    @Column(length = 500)
    private String imagenUrl;

    /**
     * ¿El producto está activo/disponible?
     * 
     * En vez de borrar productos, los marcamos como inactivos.
     * Esto se llama "soft delete" y evita problemas con pedidos históricos.
     * 
     * true = Visible en la tienda
     * false = Oculto (pero existe en la BD)
     */
    @Column(nullable = false)
    private Boolean activo = true;
}

