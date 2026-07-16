package com.cpshalom.cpshalom.Paciente;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cpshalom.cpshalom.enums.EstadoGeneral;

public interface PacienteRepository extends JpaRepository<Paciente, UUID> {
    Optional<Paciente> findByDni(String dni);
    List<Paciente> findByEstado(EstadoGeneral estado);
    List<Paciente> findByNombresContainingIgnoreCaseOrApellidosContainingIgnoreCase(String nombres, String apellidos);
}

