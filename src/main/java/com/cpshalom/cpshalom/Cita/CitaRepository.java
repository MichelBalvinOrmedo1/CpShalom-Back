package com.cpshalom.cpshalom.Cita;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cpshalom.cpshalom.enums.EstadoCita;
import java.time.LocalTime;

public interface CitaRepository extends JpaRepository<Cita, UUID> {
    List<Cita> findByPacienteId(UUID idPaciente);
    List<Cita> findByProfesionalId(UUID idProfesional);
    List<Cita> findByProfesionalIdAndFechaCitaBetween(UUID idProfesional, LocalDate inicio, LocalDate fin);
    List<Cita> findByProfesionalIdAndFechaCita(UUID idProfesional, LocalDate fechaCita);
    List<Cita> findByEstadoCita(EstadoCita estadoCita);
    boolean existsByProfesionalIdAndFechaCitaAndHoraCita(UUID idProfesional, LocalDate fechaCita, java.time.LocalTime horaCita);
    List<Cita> findByFechaCitaAndEstadoCita(LocalDate fechaCita, EstadoCita estadoCita);
    List<Cita> findByFechaCitaBetween(LocalDate inicio, LocalDate fin);
}

