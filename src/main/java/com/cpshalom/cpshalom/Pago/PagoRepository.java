package com.cpshalom.cpshalom.Pago;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cpshalom.cpshalom.enums.EstadoPago;

public interface PagoRepository extends JpaRepository<Pago, UUID> {
    Optional<Pago> findByAtencionMedicaId(UUID idAtencion);
    boolean existsByAtencionMedicaId(UUID idAtencion);
    List<Pago> findByEstadoPago(EstadoPago estadoPago);
    List<Pago> findByFechaPagoBetween(java.time.LocalDateTime inicio, java.time.LocalDateTime fin);
    List<Pago> findByFechaPagoBetweenAndEstadoPago(java.time.LocalDateTime inicio, java.time.LocalDateTime fin, EstadoPago estado);
}

