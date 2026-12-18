package com.sodaweb.service;

import com.sodaweb.domain.CierreDiario;
import com.sodaweb.repository.CierreDiarioRepository;
import com.sodaweb.repository.PedidoRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/* Investigación adicional: tareas programadas de Spring (@Scheduled).
   Todos los días a la hora de cierre se registra automáticamente el resumen de pedidos del día,
   sin que el administrador tenga que hacerlo a mano. La hora se define en application.properties. */
@Service
public class CierreDiarioService {

    private final CierreDiarioRepository cierreDiarioRepository;
    private final PedidoRepository pedidoRepository;

    public CierreDiarioService(CierreDiarioRepository cierreDiarioRepository,
            PedidoRepository pedidoRepository) {
        this.cierreDiarioRepository = cierreDiarioRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional(readOnly = true)
    public List<CierreDiario> getCierres() {
        return cierreDiarioRepository.findAllByOrderByFechaDesc();
    }

    // Se ejecuta sola según la expresión cron de application.properties (por defecto 4:30 p.m.)
    @Scheduled(cron = "${sodaweb.cierre.cron}", zone = "America/Costa_Rica")
    public void cierreAutomatico() {
        LocalDate hoy = LocalDate.now();
        if (!cierreDiarioRepository.existsByFecha(hoy)) {
            registrarCierre(hoy, "Automatico");
        }
    }

    // El administrador también puede generar el cierre del día con un botón
    @Transactional
    public CierreDiario registrarCierre(LocalDate fecha, String origen) {
        if (cierreDiarioRepository.existsByFecha(fecha)) {
            throw new IllegalStateException("El cierre del " + fecha + " ya fue registrado.");
        }
        LocalDateTime inicio = fecha.atStartOfDay();
        LocalDateTime fin = fecha.plusDays(1).atStartOfDay().minusNanos(1);

        long pedidos = pedidoRepository.countByFechaBetween(inicio, fin);
        long entregados = pedidoRepository.countByEstadoAndFechaBetween("Entregado", inicio, fin);

        var cierre = new CierreDiario();
        cierre.setFecha(fecha);
        cierre.setCantidadPedidos((int) pedidos);
        cierre.setCantidadEntregados((int) entregados);
        cierre.setCantidadPendientes((int) (pedidos - entregados));
        cierre.setTotalVendido(pedidoRepository.totalVendidoEntre(inicio, fin));
        cierre.setOrigen(origen);
        cierre.setFechaRegistro(LocalDateTime.now());
        return cierreDiarioRepository.save(cierre);
    }
}
