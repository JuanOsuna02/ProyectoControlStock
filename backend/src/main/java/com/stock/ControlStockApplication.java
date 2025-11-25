package com.stock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ============================================
 * CLASE PRINCIPAL - El "encendido" de la aplicación
 * ============================================
 * 
 * Esta es la clase que inicia TODO el proyecto.
 * Cuando ejecutas "mvn spring-boot:run" o el botón "Run",
 * Java busca el método main() y empieza aquí.
 * 
 * ¿Qué hace @SpringBootApplication?
 * Es una anotación "mágica" que combina 3 cosas:
 * 
 * 1. @Configuration: "Esta clase tiene configuración"
 * 2. @EnableAutoConfiguration: "Configura todo automáticamente"
 * 3. @ComponentScan: "Busca todas las clases con @ en este paquete"
 * 
 * Spring Boot automáticamente:
 * - Encuentra tus @Controller, @Service, @Repository
 * - Los registra y conecta entre sí
 * - Inicia un servidor web (Tomcat) en puerto 8080
 * - Conecta a la base de datos
 * - ¡Todo listo para recibir peticiones!
 */
@SpringBootApplication
public class ControlStockApplication {

    /**
     * Método main - Punto de entrada
     * 
     * args: Son parámetros que puedes pasar al iniciar
     *       (normalmente no los usamos)
     * 
     * SpringApplication.run(): Este método hace toda la magia
     * - Escanea el proyecto buscando clases con anotaciones
     * - Configura la base de datos
     * - Inicia el servidor web
     * - Deja la aplicación corriendo esperando peticiones
     */
    public static void main(String[] args) {
        SpringApplication.run(ControlStockApplication.class, args);
        
        // Cuando veas en la consola:
        // "Started ControlStockApplication in X seconds"
        // ¡Tu aplicación está corriendo!
        // 
        // Puedes acceder a:
        // http://localhost:8080/api/productos
        // http://localhost:8080/h2-console (para ver la base de datos)
    }
}

