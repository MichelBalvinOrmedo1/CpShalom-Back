package com.cpshalom.cpshalom.HistoriaClinica;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface HistoriaClinicaRepository extends JpaRepository<HistoriaClinica, UUID> {
    List<HistoriaClinica> findByPacienteIdOrderByFechaCreacionDesc(UUID idPaciente);
}
