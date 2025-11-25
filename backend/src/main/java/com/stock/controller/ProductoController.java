package com.stock.controller;

import com.stock.model.Producto;
import com.stock.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ============================================
 * CONTROLADOR REST DE PRODUCTOS
 * ============================================
 * 
 * ¿Qué es un Controller?
 * Es la "puerta de entrada" a tu aplicación.
 * Recibe peticiones HTTP y devuelve respuestas.
 * 
 * 
 * ¿Qué es REST?
 * REST (Representational State Transfer) es un estilo para diseñar APIs.
 * 
 * Usa los métodos HTTP para diferentes acciones:
 * - GET    → Obtener datos (leer)
 * - POST   → Crear datos nuevos
 * - PUT    → Actualizar datos existentes
 * - DELETE → Eliminar datos
 * 
 * 
 * ENDPOINTS DE ESTE CONTROLADOR:
 * 
 * | Método | URL                        | Acción                      |
 * |--------|----------------------------|-----------------------------|
 * | GET    | /api/productos             | Obtener todos los productos |
 * | GET    | /api/productos/5           | Obtener producto con ID 5   |
 * | POST   | /api/productos             | Crear nuevo producto        |
 * | PUT    | /api/productos/5           | Actualizar producto ID 5    |
 * | DELETE | /api/productos/5           | Eliminar producto ID 5      |
 * | GET    | /api/productos/stock-bajo  | Productos con stock bajo    |
 * | GET    | /api/productos/buscar?q=x  | Buscar por nombre           |
 * 
 * 
 * ANOTACIONES IMPORTANTES:
 * 
 * @RestController = @Controller + @ResponseBody
 * - @Controller: "Soy un controlador que maneja requests HTTP"
 * - @ResponseBody: "Mis respuestas se convierten a JSON automáticamente"
 * 
 * @RequestMapping("/api/productos")
 * - Todas las URLs de este controller empiezan con /api/productos
 * 
 * @CrossOrigin(origins = "*")
 * - Permite que cualquier origen (frontend) se conecte
 * - En producción, especificá solo tu dominio
 */
@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*")
public class ProductoController {

    /**
     * Inyección del servicio
     * Spring conecta automáticamente ProductoService aquí
     */
    @Autowired
    private ProductoService productoService;

    /**
     * GET /api/productos
     * 
     * Obtiene TODOS los productos activos.
     * 
     * Ejemplo de respuesta (JSON):
     * [
     *   { "id": 1, "nombre": "Remera", "precio": 5000, "stock": 25 },
     *   { "id": 2, "nombre": "Pantalón", "precio": 12000, "stock": 10 }
     * ]
     * 
     * @return Lista de productos con código HTTP 200 (OK)
     */
    @GetMapping
    public ResponseEntity<List<Producto>> obtenerTodosLosProductos() {
        List<Producto> productos = productoService.obtenerTodosLosProductos();
        
        // ResponseEntity.ok() = HTTP 200 + el contenido
        return ResponseEntity.ok(productos);
    }

    /**
     * GET /api/productos/{id}
     * 
     * Obtiene UN producto por su ID.
     * 
     * @PathVariable: Extrae el valor de la URL
     * Ejemplo: /api/productos/5 → id = 5
     * 
     * Respuestas:
     * - Encontrado: HTTP 200 + producto
     * - No encontrado: HTTP 404
     */
    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtenerProductoPorId(@PathVariable Long id) {
        return productoService.obtenerProductoPorId(id)
                .map(producto -> ResponseEntity.ok(producto))      // Si existe → 200
                .orElse(ResponseEntity.notFound().build());        // Si no → 404
    }

    /**
     * POST /api/productos
     * 
     * Crea un NUEVO producto.
     * 
     * @RequestBody: Convierte el JSON del request al objeto Java
     * @Valid: Valida el objeto usando las anotaciones (@NotBlank, etc.)
     * 
     * Ejemplo de request (JSON):
     * {
     *   "nombre": "Remera",
     *   "descripcion": "Remera de algodón",
     *   "precio": 5000,
     *   "stock": 25,
     *   "imagenUrl": "https://..."
     * }
     * 
     * Respuesta: HTTP 201 (Created) + producto creado (con ID asignado)
     */
    @PostMapping
    public ResponseEntity<Producto> crearProducto(@Valid @RequestBody Producto producto) {
        Producto productoCreado = productoService.crearProducto(producto);
        
        // HTTP 201 Created = "Se creó exitosamente"
        return ResponseEntity.status(HttpStatus.CREATED).body(productoCreado);
    }

    /**
     * PUT /api/productos/{id}
     * 
     * Actualiza un producto EXISTENTE.
     * 
     * Solo se actualizan los campos que envíes.
     * Los campos null no modifican el valor actual.
     * 
     * Ejemplo: Actualizar solo el precio
     * PUT /api/productos/5
     * { "precio": 6000 }
     * 
     * Respuestas:
     * - Actualizado: HTTP 200 + producto actualizado
     * - No encontrado: HTTP 404
     */
    @PutMapping("/{id}")
    public ResponseEntity<Producto> actualizarProducto(
            @PathVariable Long id,
            @Valid @RequestBody Producto producto) {
        try {
            Producto productoActualizado = productoService.actualizarProducto(id, producto);
            return ResponseEntity.ok(productoActualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * DELETE /api/productos/{id}
     * 
     * Elimina un producto (soft delete: lo marca como inactivo).
     * 
     * Respuestas:
     * - Eliminado: HTTP 204 (No Content)
     * - No encontrado: HTTP 404
     * 
     * HTTP 204 significa: "OK, hecho, no hay nada que devolver"
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long id) {
        try {
            productoService.eliminarProducto(id);
            return ResponseEntity.noContent().build();  // HTTP 204
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();   // HTTP 404
        }
    }

    /**
     * GET /api/productos/stock-bajo?minimo=10
     * 
     * Obtiene productos con stock MENOR al mínimo especificado.
     * 
     * @RequestParam: Extrae parámetros de la query string
     * Ejemplo: /api/productos/stock-bajo?minimo=10 → minimo = 10
     * 
     * defaultValue = "5": Si no envían el parámetro, usa 5
     * 
     * Útil para alertas: "Hay 3 productos con menos de 5 unidades"
     */
    @GetMapping("/stock-bajo")
    public ResponseEntity<List<Producto>> obtenerProductosConStockBajo(
            @RequestParam(defaultValue = "5") Integer minimo) {
        List<Producto> productos = productoService.obtenerProductosConStockBajo(minimo);
        return ResponseEntity.ok(productos);
    }

    /**
     * GET /api/productos/buscar?q=remera
     * 
     * Busca productos por nombre (búsqueda parcial).
     * 
     * Ejemplo: /api/productos/buscar?q=rem
     * Encuentra: "Remera", "Remera azul", "REMERA"
     */
    @GetMapping("/buscar")
    public ResponseEntity<List<Producto>> buscarProductos(@RequestParam String q) {
        List<Producto> productos = productoService.buscarPorNombre(q);
        return ResponseEntity.ok(productos);
    }
}

