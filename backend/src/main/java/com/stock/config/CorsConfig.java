package com.stock.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;

/**
 * ============================================
 * CONFIGURACIÓN DE CORS
 * ============================================
 * 
 * ¿QUÉ ES CORS?
 * ═════════════
 * 
 * CORS = Cross-Origin Resource Sharing
 * (Compartir recursos entre diferentes orígenes)
 * 
 * 
 * EL PROBLEMA:
 * ════════════
 * 
 * Por seguridad, los navegadores BLOQUEAN peticiones a otros dominios.
 * 
 * Ejemplo:
 * - Tu frontend corre en: http://localhost:5173 (React/Vite)
 * - Tu backend corre en: http://localhost:8080 (Spring Boot)
 * 
 * Son DIFERENTES ORÍGENES (diferente puerto).
 * El navegador bloquea las peticiones del frontend al backend.
 * 
 * Error típico en consola:
 * "Access to fetch at 'http://localhost:8080/api/productos' 
 *  from origin 'http://localhost:5173' has been blocked by CORS policy"
 * 
 * 
 * LA SOLUCIÓN:
 * ════════════
 * 
 * El servidor (backend) debe PERMITIR explícitamente las conexiones
 * desde ciertos orígenes.
 * 
 * Esto se hace con headers HTTP especiales:
 * - Access-Control-Allow-Origin: http://localhost:5173
 * - Access-Control-Allow-Methods: GET, POST, PUT, DELETE
 * - Access-Control-Allow-Headers: Content-Type, Authorization
 * 
 * 
 * CÓMO FUNCIONA CORS:
 * ═══════════════════
 * 
 * 1. Navegador quiere hacer request a otro origen
 * 2. Primero envía un "preflight" (OPTIONS) preguntando si puede
 * 3. Servidor responde con los headers CORS
 * 4. Si está permitido, navegador hace el request real
 * 
 * ┌──────────┐              ┌──────────┐
 * │ Browser  │──OPTIONS───→│  Server  │
 * │          │←─CORS OK────│          │
 * │          │──GET/POST──→│          │
 * │          │←─Response───│          │
 * └──────────┘              └──────────┘
 * 
 * 
 * ESTA CONFIGURACIÓN:
 * ═══════════════════
 * 
 * Permite:
 * - Cualquier origen (en desarrollo)
 * - Todos los métodos HTTP
 * - Todos los headers
 * - Credenciales (cookies, auth headers)
 * 
 * ⚠️ EN PRODUCCIÓN:
 * Deberías limitar a tu dominio específico:
 * config.setAllowedOrigins(Arrays.asList("https://mitienda.com"));
 */
@Configuration
public class CorsConfig {

    /**
     * Crea un filtro CORS
     * 
     * @Bean: Spring registra este método y usa el objeto que devuelve
     * El CorsFilter se ejecuta ANTES de cada request
     */
    @Bean
    public CorsFilter corsFilter() {
        
        // ═══════════════════════════════════════════════════════════
        // CONFIGURACIÓN CORS
        // ═══════════════════════════════════════════════════════════
        
        CorsConfiguration config = new CorsConfiguration();

        // ─────────────────────────────────────────────────────────
        // ORÍGENES PERMITIDOS
        // ─────────────────────────────────────────────────────────
        // Qué dominios/puertos pueden hacer requests
        //
        // setAllowCredentials(true) + addAllowedOriginPattern("*"):
        // - Permite cualquier origen
        // - Necesario para desarrollo local
        //
        // EN PRODUCCIÓN cambiar a:
        // config.setAllowedOrigins(Arrays.asList(
        //     "https://mitienda.com",
        //     "https://www.mitienda.com"
        // ));
        
        config.setAllowCredentials(true);
        config.addAllowedOriginPattern("*");
        
        // ─────────────────────────────────────────────────────────
        // HEADERS PERMITIDOS
        // ─────────────────────────────────────────────────────────
        // Qué headers puede enviar el frontend
        //
        // "*" = todos los headers
        // O específicos: Arrays.asList("Content-Type", "Authorization")
        
        config.addAllowedHeader("*");
        
        // ─────────────────────────────────────────────────────────
        // MÉTODOS HTTP PERMITIDOS
        // ─────────────────────────────────────────────────────────
        // Qué métodos HTTP están permitidos
        //
        // "*" = todos
        // O específicos: Arrays.asList("GET", "POST", "PUT", "DELETE")
        
        config.addAllowedMethod("*");
        
        // ─────────────────────────────────────────────────────────
        // HEADERS EXPUESTOS
        // ─────────────────────────────────────────────────────────
        // Qué headers del response puede leer el frontend
        // Por defecto solo puede leer algunos básicos
        
        config.setExposedHeaders(Arrays.asList(
            "Authorization",
            "Content-Type",
            "X-Total-Count"  // Útil para paginación
        ));

        // ═══════════════════════════════════════════════════════════
        // APLICAR A TODAS LAS URLS
        // ═══════════════════════════════════════════════════════════
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        
        // "/**" = todas las URLs
        source.registerCorsConfiguration("/**", config);
        
        return new CorsFilter(source);
    }
}

