package com.sodaweb.repository;

import com.sodaweb.domain.Pedido;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    //Consulta derivada con "After": pedidos realizados después de una fecha, los más recientes primero (HU-05)
    public List<Pedido> findByFechaAfterOrderByFechaDesc(LocalDateTime fecha);

    //Consulta derivada: pedidos de un estado realizados después de una fecha, en orden de llegada (HU-05)
    public List<Pedido> findByEstadoAndFechaAfterOrderByFechaAsc(String estado, LocalDateTime fecha);

    //Consulta derivada: cantidad de pedidos realizados entre dos fechas (cierre diario)
    public long countByFechaBetween(LocalDateTime inicio, LocalDateTime fin);

    //Consulta derivada: cantidad de pedidos de un estado entre dos fechas (cierre diario)
    public long countByEstadoAndFechaBetween(String estado, LocalDateTime inicio, LocalDateTime fin);

    //Consulta JPQL: suma de lo vendido (pedidos entregados) entre dos fechas
    @Query(value = "SELECT COALESCE(SUM(p.total), 0) FROM Pedido p "
            + "WHERE p.estado = 'Entregado' AND p.fecha BETWEEN :inicio AND :fin")
    public BigDecimal totalVendidoEntre(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);
}
