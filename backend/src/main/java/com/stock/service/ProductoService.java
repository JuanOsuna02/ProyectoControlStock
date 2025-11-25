package com.stock.service;

import com.stock.model.Producto;
import com.stock.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * ============================================
 * SERVICIO DE PRODUCTOS
 * ============================================
 * 
 * ¿Qué es un Servicio?
 * Es la capa de LÓGICA DE NEGOCIO.
 * Aquí van las reglas y validaciones de tu aplicación.
 * 
 * Diferencia con Repository:
 * - Repository: Solo acceso a datos (CRUD simple)
 * - Service: Lógica compleja, validaciones, reglas de negocio
 * 
 * Ejemplo de lógica de negocio:
 * - "No se puede vender más de lo que hay en stock"
 * - "Al eliminar un producto, solo lo desactivamos"
 * - "Enviar alerta si el stock baja de 5 unidades"
 * 
 * @Service: Le dice a Spring que es un servicio
 * @Transactional: Todas las operaciones son transacciones
 *   Si algo falla, se revierte todo (rollback)
 */
@Service
@Transactional
public class ProductoService {

    /**
     * @Autowired: Inyección de dependencias
     * 
     * Spring automáticamente:
     * 1. Busca una clase que implemente ProductoRepository
     * 2. Crea una instancia
     * 3. La asigna a esta variable
     * 
     * No necesitás hacer: new ProductoRepository()
     */
    @Autowired
    private ProductoRepository productoRepository;

    /**
     * Obtiene todos los productos ACTIVOS
     * 
     * @return Lista de productos activos
     */
    public List<Producto> obtenerTodosLosProductos() {
        return productoRepository.findByActivoTrue();
    }

    /**
     * Busca un producto por ID
     * 
     * @return Optional<Producto>: Puede contener el producto o estar vacío
     * 
     * ¿Qué es Optional?
     * Es un "contenedor" que puede tener un valor o no.
     * Evita NullPointerException.
     * 
     * Uso:
     * Optional<Producto> resultado = obtenerProductoPorId(5);
     * if (resultado.isPresent()) {
     *     Producto p = resultado.get();
     * }
     * 
     * O más elegante:
     * resultado.ifPresent(p -> System.out.println(p.getNombre()));
     */
    public Optional<Producto> obtenerProductoPorId(Long id) {
        return productoRepository.findById(id);
    }

    /**
     * Crea un nuevo producto
     * 
     * Incluye validaciones y valores por defecto
     */
    public Producto crearProducto(Producto producto) {
        // Valores por defecto
        if (producto.getStock() == null) {
            producto.setStock(0);
        }
        if (producto.getActivo() == null) {
            producto.setActivo(true);
        }
        
        // Guardar en la base de datos
        return productoRepository.save(producto);
    }

    /**
     * Actualiza un producto existente
     * 
     * Solo actualiza los campos que vienen con valor.
     * Los campos null no se modifican.
     */
    public Producto actualizarProducto(Long id, Producto productoActualizado) {
        return productoRepository.findById(id)
                .map(producto -> {
                    // Actualizar solo campos que tienen valor
                    if (productoActualizado.getNombre() != null) {
                        producto.setNombre(productoActualizado.getNombre());
                    }
                    if (productoActualizado.getDescripcion() != null) {
                        producto.setDescripcion(productoActualizado.getDescripcion());
                    }
                    if (productoActualizado.getPrecio() != null) {
                        producto.setPrecio(productoActualizado.getPrecio());
                    }
                    if (productoActualizado.getStock() != null) {
                        producto.setStock(productoActualizado.getStock());
                    }
                    if (productoActualizado.getImagenUrl() != null) {
                        producto.setImagenUrl(productoActualizado.getImagenUrl());
                    }
                    if (productoActualizado.getActivo() != null) {
                        producto.setActivo(productoActualizado.getActivo());
                    }
                    
                    return productoRepository.save(producto);
                })
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));
    }

    /**
     * Elimina un producto (SOFT DELETE)
     * 
     * ¿Qué es Soft Delete?
     * En vez de BORRAR el registro de la BD,
     * lo marcamos como "inactivo" (activo = false).
     * 
     * ¿Por qué?
     * - Los pedidos históricos siguen teniendo referencia al producto
     * - Podés "recuperar" productos eliminados
     * - Mantenés historial para reportes
     */
    public void eliminarProducto(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));
        
        producto.setActivo(false);
        productoRepository.save(producto);
    }

    /**
     * Reduce el stock de un producto
     * 
     * Se usa cuando se crea un pedido.
     * 
     * @throws RuntimeException si no hay suficiente stock
     */
    public void reducirStock(Long productoId, Integer cantidad) {
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + productoId));
        
        // REGLA DE NEGOCIO: No se puede vender más de lo disponible
        if (producto.getStock() < cantidad) {
            throw new RuntimeException(
                "Stock insuficiente para " + producto.getNombre() + 
                ". Disponible: " + producto.getStock() + 
                ", Solicitado: " + cantidad
            );
        }
        
        producto.setStock(producto.getStock() - cantidad);
        productoRepository.save(producto);
    }

    /**
     * Aumenta el stock de un producto
     * 
     * Se usa cuando llega mercadería nueva.
     */
    public void aumentarStock(Long productoId, Integer cantidad) {
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + productoId));
        
        producto.setStock(producto.getStock() + cantidad);
        productoRepository.save(producto);
    }

    /**
     * Obtiene productos con stock bajo
     * 
     * Útil para alertas: "¡Hay 3 productos con menos de 5 unidades!"
     */
    public List<Producto> obtenerProductosConStockBajo(Integer stockMinimo) {
        return productoRepository.findByStockLessThan(stockMinimo);
    }

    /**
     * Busca productos por nombre
     */
    public List<Producto> buscarPorNombre(String nombre) {
        return productoRepository.findByNombreContainingIgnoreCase(nombre);
    }
}

