package com.stock.repository;

import com.stock.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ============================================
 * REPOSITORIO DE PRODUCTOS
 * ============================================
 * 
 * ¿Qué es un Repositorio?
 * Es la capa que habla DIRECTAMENTE con la base de datos.
 * Aquí van todas las operaciones de lectura/escritura.
 * 
 * ¿Por qué es una INTERFACE y no una CLASE?
 * Porque Spring Data JPA IMPLEMENTA automáticamente los métodos.
 * No tenés que escribir SQL, Spring lo hace por vos.
 * 
 * JpaRepository<Producto, Long>:
 * - Producto: La entidad con la que trabaja
 * - Long: El tipo de dato del ID
 * 
 * Métodos que vienen GRATIS (heredados de JpaRepository):
 * - findAll()        → Obtiene todos los productos
 * - findById(id)     → Busca por ID
 * - save(producto)   → Guarda o actualiza
 * - deleteById(id)   → Elimina por ID
 * - count()          → Cuenta cuántos hay
 * - existsById(id)   → Verifica si existe
 */
@Repository  // Le dice a Spring: "Soy un repositorio, registrame"
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    /**
     * Busca productos que estén ACTIVOS
     * 
     * ¿Cómo funciona la magia?
     * Spring lee el nombre del método y crea la consulta:
     * - findBy = SELECT * FROM productos WHERE
     * - Activo = activo =
     * - True = true
     * 
     * Resultado: SELECT * FROM productos WHERE activo = true
     */
    List<Producto> findByActivoTrue();

    /**
     * Busca productos con stock MENOR al valor dado
     * 
     * Ejemplo: findByStockLessThan(10)
     * SQL: SELECT * FROM productos WHERE stock < 10
     * 
     * Útil para alertas de "stock bajo"
     */
    List<Producto> findByStockLessThan(Integer stockMinimo);

    /**
     * Busca productos por nombre (búsqueda parcial)
     * 
     * Containing = LIKE '%valor%'
     * IgnoreCase = sin importar mayúsculas/minúsculas
     * 
     * Ejemplo: findByNombreContainingIgnoreCase("rem")
     * Encuentra: "Remera", "REMERA", "remera azul"
     */
    List<Producto> findByNombreContainingIgnoreCase(String nombre);

    /**
     * Consulta personalizada con JPQL
     * 
     * @Query te permite escribir consultas complejas.
     * JPQL es como SQL pero usa nombres de clases Java en vez de tablas.
     * 
     * "SELECT p FROM Producto p" significa:
     * "SELECT * FROM productos" pero en lenguaje Java
     */
    @Query("SELECT p FROM Producto p WHERE p.activo = true ORDER BY p.nombre")
    List<Producto> findProductosActivosOrdenados();
}

