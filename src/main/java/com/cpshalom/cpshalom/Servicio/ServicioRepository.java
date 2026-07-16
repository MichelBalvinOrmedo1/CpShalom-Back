package com.cpshalom.cpshalom.Servicio;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cpshalom.cpshalom.enums.EstadoGeneral;

public interface ServicioRepository extends JpaRepository<Servicio, UUID> {
    List<Servicio> findByEstado(EstadoGeneral estado);
    List<Servicio> findByNombreServicioContainingIgnoreCase(String nombre);
}

