package com.sodaweb.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.*;

// Resumen de los pedidos de un día. Lo genera la tarea programada de CierreDiarioService al cerrar la soda.
@Data
@Entity
@Table(name = "cierre_diario")
public class CierreDiario implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cierre")
    private Integer idCierre;

    @Column(nullable = false, unique = true)
    private LocalDate fecha;

    @Column(name = "cantidad_pedidos", nullable = false)
    private Integer cantidadPedidos;

    @Column(name = "cantidad_entregados", nullable = false)
    private Integer cantidadEntregados;

    @Column(name = "cantidad_pendientes", nullable = false)
    private Integer cantidadPendientes;

    @Column(name = "total_vendido", precision = 12, scale = 2, nullable = false)
    private BigDecimal totalVendido;

    // Automatico (tarea programada) o Manual (botón del administrador)
    @Column(nullable = false, length = 15)
    private String origen;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;
}
