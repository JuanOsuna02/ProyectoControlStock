package com.stock.config;

import com.stock.model.Producto;
import com.stock.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * ============================================
 * INICIALIZADOR DE DATOS DE PRUEBA
 * ============================================
 * 
 * Esta clase carga DATOS DE EJEMPLO cuando inicia la aplicación.
 * 
 * ¿Para qué sirve?
 * - Tener productos de prueba sin cargarlos manualmente
 * - Facilitar el testing y desarrollo
 * - Demostrar cómo funciona la aplicación
 * 
 * ¿Cuándo se ejecuta?
 * Al iniciar la aplicación, Spring detecta que implementa
 * CommandLineRunner y ejecuta el método run().
 * 
 * Solo carga datos si la base de datos está vacía.
 * 
 * @Component: Spring registra esta clase automáticamente
 * CommandLineRunner: Interface que define un método run() que se ejecuta al inicio
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private ProductoRepository productoRepository;

    /**
     * Se ejecuta automáticamente al iniciar la aplicación
     */
    @Override
    public void run(String... args) {
        
        // Solo cargar datos si no hay productos
        if (productoRepository.count() == 0) {
            
            System.out.println("📦 Cargando productos de ejemplo...");
            
            // ═══════════════════════════════════════════════════════════
            // PRODUCTOS DE EJEMPLO
            // ═══════════════════════════════════════════════════════════
            
            productoRepository.save(new Producto(
                null,                           // ID (se genera automáticamente)
                "Remera Básica",               // Nombre
                "Remera de algodón 100%, varios colores disponibles",  // Descripción
                new BigDecimal("4500.00"),     // Precio
                50,                            // Stock
                "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400",  // Imagen
                true                           // Activo
            ));
            
            productoRepository.save(new Producto(
                null,
                "Pantalón Jean",
                "Jean clásico corte recto, azul oscuro",
                new BigDecimal("12500.00"),
                30,
                "https://images.unsplash.com/photo-1542272604-787c3835535d?w=400",
                true
            ));
            
            productoRepository.save(new Producto(
                null,
                "Zapatillas Urbanas",
                "Zapatillas cómodas para uso diario",
                new BigDecimal("25000.00"),
                20,
                "https://images.unsplash.com/photo-1549298916-b41d501d3772?w=400",
                true
            ));
            
            productoRepository.save(new Producto(
                null,
                "Campera de Abrigo",
                "Campera impermeable con capucha",
                new BigDecimal("35000.00"),
                15,
                "https://images.unsplash.com/photo-1551028719-00167b16eac5?w=400",
                true
            ));
            
            productoRepository.save(new Producto(
                null,
                "Gorra Deportiva",
                "Gorra con visera curva, ajustable",
                new BigDecimal("3500.00"),
                40,
                "https://images.unsplash.com/photo-1588850561407-ed78c282e89b?w=400",
                true
            ));
            
            productoRepository.save(new Producto(
                null,
                "Mochila Escolar",
                "Mochila resistente con múltiples compartimentos",
                new BigDecimal("18000.00"),
                25,
                "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=400",
                true
            ));
            
            productoRepository.save(new Producto(
                null,
                "Buzo con Capucha",
                "Buzo canguro de algodón frisado",
                new BigDecimal("15000.00"),
                35,
                "https://images.unsplash.com/photo-1556821840-3a63f95609a7?w=400",
                true
            ));
            
            productoRepository.save(new Producto(
                null,
                "Bermuda de Verano",
                "Bermuda liviana ideal para el calor",
                new BigDecimal("8500.00"),
                45,
                "https://images.unsplash.com/photo-1591195853828-11db59a44f6b?w=400",
                true
            ));
            
            System.out.println("✅ " + productoRepository.count() + " productos cargados exitosamente!");
            System.out.println("═".repeat(50));
            System.out.println("🚀 Aplicación lista!");
            System.out.println("   API: http://localhost:8080/api/productos");
            System.out.println("   H2 Console: http://localhost:8080/h2-console");
            System.out.println("═".repeat(50));
        }
    }
}

