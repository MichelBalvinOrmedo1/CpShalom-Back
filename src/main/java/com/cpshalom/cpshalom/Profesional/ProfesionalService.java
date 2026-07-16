package com.cpshalom.cpshalom.Profesional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cpshalom.cpshalom.enums.EstadoGeneral;
import com.cpshalom.cpshalom.Usuario.UsuarioRequest;
import com.cpshalom.cpshalom.Usuario.UsuarioService;
import com.cpshalom.cpshalom.Usuario.Role;
import com.cpshalom.cpshalom.exception.BadRequestException;
import com.cpshalom.cpshalom.exception.NotFoundException;

@Service
@Transactional
public class ProfesionalService {

    @Autowired
    private ProfesionalRepository profesionalRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Transactional(readOnly = true)
    public List<ProfesionalDTO> getAll() {
        return profesionalRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProfesionalDTO getById(UUID id) {
        return toDTO(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<ProfesionalDTO> buscar(String termino) {
        return profesionalRepository
                .findByNombresContainingIgnoreCaseOrApellidosContainingIgnoreCase(termino, termino)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public ProfesionalDTO create(ProfesionalRequest request) {
        if (request.getDni() == null || request.getDni().isBlank()) {
            throw new BadRequestException("El dni es obligatorio para crear un profesional");
        }
        profesionalRepository.findByDni(request.getDni()).ifPresent(p -> {
            throw new BadRequestException("Ya existe un profesional con el dni: " + request.getDni());
        });
        if (request.getNumeroColegiatura() != null) {
            profesionalRepository.findByNumeroColegiatura(request.getNumeroColegiatura()).ifPresent(p -> {
                throw new BadRequestException(
                        "Ya existe un profesional con el número de colegiatura: " + request.getNumeroColegiatura());
            });
        }
        if (request.getCorreo() != null) {
            profesionalRepository.findByCorreo(request.getCorreo()).ifPresent(p -> {
                throw new BadRequestException("Ya existe un profesional con el correo: " + request.getCorreo());
            });
        }

        Profesional profesional = Profesional.builder()
                .nombres(request.getNombres())
                .apellidos(request.getApellidos())
                .especialidad(request.getEspecialidad())
                .dni(request.getDni())
                .numeroColegiatura(request.getNumeroColegiatura())
                .telefono(request.getTelefono())
                .correo(request.getCorreo())
                .estado(request.getEstado() != null ? request.getEstado() : EstadoGeneral.ACTIVO)
                .build();

        Profesional saved = profesionalRepository.save(profesional);

        // Crear usuario asociado automáticamente para primer acceso.
        // El front puede usar primerLogin=true para forzar cambio de credenciales.
        UsuarioRequest usuarioRequest = new UsuarioRequest(
                request.getDni(),
                request.getDni(),
                request.getCorreo(),
                Role.PSICOLOGO,
                saved.getId());
        usuarioService.create(usuarioRequest, true);

        return toDTO(saved);
    }

    public ProfesionalDTO update(UUID id, ProfesionalRequest request) {
        Profesional profesional = findOrThrow(id);

        if (request.getDni() != null && !request.getDni().equals(profesional.getDni())) {
            profesionalRepository.findByDni(request.getDni()).ifPresent(p -> {
                throw new BadRequestException("Ya existe un profesional con el dni: " + request.getDni());
            });
        }

        if (request.getNumeroColegiatura() != null &&
                !request.getNumeroColegiatura().equals(profesional.getNumeroColegiatura())) {
            profesionalRepository.findByNumeroColegiatura(request.getNumeroColegiatura()).ifPresent(p -> {
                throw new BadRequestException(
                        "Ya existe un profesional con el número de colegiatura: " + request.getNumeroColegiatura());
            });
        }
        if (request.getCorreo() != null && !request.getCorreo().equals(profesional.getCorreo())) {
            profesionalRepository.findByCorreo(request.getCorreo()).ifPresent(p -> {
                throw new BadRequestException("Ya existe un profesional con el correo: " + request.getCorreo());
            });
        }

        profesional.setNombres(request.getNombres());
        profesional.setApellidos(request.getApellidos());
        profesional.setEspecialidad(request.getEspecialidad());
        if (request.getDni() != null)
            profesional.setDni(request.getDni());
        profesional.setNumeroColegiatura(request.getNumeroColegiatura());
        profesional.setTelefono(request.getTelefono());
        profesional.setCorreo(request.getCorreo());
        if (request.getEstado() != null)
            profesional.setEstado(request.getEstado());

        return toDTO(profesionalRepository.save(profesional));
    }

    public void delete(UUID id) {
        Profesional profesional = findOrThrow(id);
        profesional.setEstado(EstadoGeneral.INACTIVO);
        profesionalRepository.save(profesional);
    }

    public Profesional findOrThrow(UUID id) {
        return profesionalRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Profesional no encontrado con id: " + id));
    }

    private ProfesionalDTO toDTO(Profesional p) {
        return ProfesionalDTO.builder()
                .id(p.getId())
                .nombres(p.getNombres())
                .apellidos(p.getApellidos())
                .especialidad(p.getEspecialidad())
                .dni(p.getDni())
                .numeroColegiatura(p.getNumeroColegiatura())
                .telefono(p.getTelefono())
                .correo(p.getCorreo())
                .estado(p.getEstado())
                .build();
    }
}
