package com.stock.repository;

import com.stock.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ============================================
 * REPOSITORIO DE PEDIDOS
 * ============================================
 * 
 * Maneja todas las operaciones de base de datos
 * relacionadas con PEDIDOS.
 */
@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    /**
     * Busca pedidos por estado
     * 
     * Ejemplo: findByEstado(EstadoPedido.PENDIENTE)
     * SQL: SELECT * FROM pedidos WHERE estado = 'PENDIENTE'
     */
    List<Pedido> findByEstado(Pedido.EstadoPedido estado);

    /**
     * Busca pedidos por estado, ordenados por fecha (más recientes primero)
     * 
     * OrderByFechaCreacionDesc = ORDER BY fecha_creacion DESC
     */
    List<Pedido> findByEstadoOrderByFechaCreacionDesc(Pedido.EstadoPedido estado);

    /**
     * Busca pedidos creados DESPUÉS de una fecha
     * 
     * Útil para: "Pedidos de las últimas 24 horas"
     * 
     * Ejemplo: findByFechaCreacionAfter(LocalDateTime.now().minusDays(1))
     */
    List<Pedido> findByFechaCreacionAfter(LocalDateTime fecha);

    /**
     * Pedidos del día actual
     * 
     * Consulta JPQL personalizada
     */
    @Query("SELECT p FROM Pedido p WHERE CAST(p.fechaCreacion AS date) = CURRENT_DATE ORDER BY p.fechaCreacion DESC")
    List<Pedido> findPedidosDelDia();

    /**
     * Todos los pedidos ordenados por fecha (más recientes primero)
     */
    List<Pedido> findAllByOrderByFechaCreacionDesc();
}

