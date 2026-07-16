package com.cpshalom.cpshalom.Paciente;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cpshalom.cpshalom.enums.EstadoGeneral;
import com.cpshalom.cpshalom.exception.BadRequestException;
import com.cpshalom.cpshalom.exception.NotFoundException;

@Service
@Transactional
public class PacienteService {

    @Autowired
    private PacienteRepository pacienteRepository;

    @Transactional(readOnly = true)
    public List<PacienteDTO> getAll() {
        return pacienteRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PacienteDTO getById(UUID id) {
        return toDTO(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<PacienteDTO> buscar(String termino) {
        return pacienteRepository
                .findByNombresContainingIgnoreCaseOrApellidosContainingIgnoreCase(termino, termino)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public PacienteDTO create(PacienteRequest request) {
        pacienteRepository.findByDni(request.getDni()).ifPresent(p -> {
            throw new BadRequestException("Ya existe un paciente con el DNI: " + request.getDni());
        });

        Paciente paciente = Paciente.builder()
                .nombres(request.getNombres())
                .apellidos(request.getApellidos())
                .dni(request.getDni())
                .fechaNacimiento(request.getFechaNacimiento())
                .genero(request.getGenero())
                .telefono(request.getTelefono())
                .correoElectronico(request.getCorreoElectronico())
                .direccion(request.getDireccion())
                .fechaRegistro(LocalDateTime.now())
                .estado(request.getEstado() != null ? request.getEstado() : EstadoGeneral.ACTIVO)
                .build();

        return toDTO(pacienteRepository.save(paciente));
    }

    public PacienteDTO update(UUID id, PacienteRequest request) {
        Paciente paciente = findOrThrow(id);

        if (!paciente.getDni().equals(request.getDni())) {
            pacienteRepository.findByDni(request.getDni()).ifPresent(p -> {
                throw new BadRequestException("Ya existe un paciente con el DNI: " + request.getDni());
            });
        }

        paciente.setNombres(request.getNombres());
        paciente.setApellidos(request.getApellidos());
        paciente.setDni(request.getDni());
        paciente.setFechaNacimiento(request.getFechaNacimiento());
        paciente.setGenero(request.getGenero());
        paciente.setTelefono(request.getTelefono());
        paciente.setCorreoElectronico(request.getCorreoElectronico());
        paciente.setDireccion(request.getDireccion());
        if (request.getEstado() != null) paciente.setEstado(request.getEstado());

        return toDTO(pacienteRepository.save(paciente));
    }

    public void delete(UUID id) {
        Paciente paciente = findOrThrow(id);
        paciente.setEstado(EstadoGeneral.INACTIVO);
        pacienteRepository.save(paciente);
    }

    public Paciente findOrThrow(UUID id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Paciente no encontrado con id: " + id));
    }

    private PacienteDTO toDTO(Paciente p) {
        return PacienteDTO.builder()
                .id(p.getId())
                .nombres(p.getNombres())
                .apellidos(p.getApellidos())
                .dni(p.getDni())
                .fechaNacimiento(p.getFechaNacimiento())
                .genero(p.getGenero())
                .telefono(p.getTelefono())
                .correoElectronico(p.getCorreoElectronico())
                .direccion(p.getDireccion())
                .fechaRegistro(p.getFechaRegistro())
                .estado(p.getEstado())
                .build();
    }
}

