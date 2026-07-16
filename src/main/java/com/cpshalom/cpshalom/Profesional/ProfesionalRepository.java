package com.cpshalom.cpshalom.Profesional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cpshalom.cpshalom.enums.EstadoGeneral;

public interface ProfesionalRepository extends JpaRepository<Profesional, UUID> {
    Optional<Profesional> findByNumeroColegiatura(String numeroColegiatura);

    Optional<Profesional> findByDni(String dni);

    Optional<Profesional> findByCorreo(String correo);

    List<Profesional> findByEstado(EstadoGeneral estado);

    List<Profesional> findByNombresContainingIgnoreCaseOrApellidosContainingIgnoreCase(String nombres,
            String apellidos);
}
