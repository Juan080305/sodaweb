package com.sodaweb.repository;

import com.sodaweb.domain.CierreDiario;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CierreDiarioRepository extends JpaRepository<CierreDiario, Integer> {

    //Consulta derivada: todos los cierres, el más reciente primero
    public List<CierreDiario> findAllByOrderByFechaDesc();

    //Consulta derivada: indica si ya existe el cierre de una fecha
    public boolean existsByFecha(LocalDate fecha);
}
