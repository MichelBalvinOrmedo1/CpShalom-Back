package com.cpshalom.cpshalom.Cita;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cpshalom.cpshalom.Paciente.Paciente;
import com.cpshalom.cpshalom.Paciente.PacienteService;
import com.cpshalom.cpshalom.Pago.PagoRepository;
import com.cpshalom.cpshalom.Profesional.Profesional;
import com.cpshalom.cpshalom.Profesional.ProfesionalService;
import com.cpshalom.cpshalom.Servicio.Servicio;
import com.cpshalom.cpshalom.Servicio.ServicioService;
import com.cpshalom.cpshalom.Usuario.Role;
import com.cpshalom.cpshalom.Usuario.Usuario;
import com.cpshalom.cpshalom.Usuario.UsuarioService;
import com.cpshalom.cpshalom.enums.EstadoCita;
import com.cpshalom.cpshalom.exception.BadRequestException;
import com.cpshalom.cpshalom.exception.NotFoundException;
import com.cpshalom.cpshalom.exception.UnauthorizedException;

@Service
@Transactional
public class CitaService {

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private PacienteService pacienteService;

    @Autowired
    private ProfesionalService profesionalService;

    @Autowired
    private ServicioService servicioService;

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Transactional(readOnly = true)
    public List<CitaDTO> getAll(EstadoCita estado) {
        if (estado != null) {
            return citaRepository.findByEstadoCita(estado).stream().map(this::toDTO).collect(Collectors.toList());
        }
        return citaRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CitaDTO getById(UUID id) {
        return toDTO(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<CitaDTO> getByPaciente(UUID idPaciente) {
        pacienteService.findOrThrow(idPaciente);
        return citaRepository.findByPacienteId(idPaciente).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CitaDTO> getByProfesional(UUID idProfesional) {
        profesionalService.findOrThrow(idProfesional);
        return citaRepository.findByProfesionalId(idProfesional).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CitaDTO> getMiAgenda(LocalDate inicio, LocalDate fin) {
        Usuario usuario = usuarioService.getAuthenticatedUser();

        if (usuario.getRole() != Role.PSICOLOGO) {
            throw new UnauthorizedException("Solo los psicólogos pueden acceder a su propia agenda");
        }
        if (usuario.getIdProfesional() == null) {
            throw new BadRequestException("El usuario no tiene un profesional vinculado");
        }

        return getAgenda(usuario.getIdProfesional(), inicio, fin);
    }

    @Transactional(readOnly = true)
    public List<CitaDTO> getAgenda(UUID idProfesional, LocalDate inicio, LocalDate fin) {
        profesionalService.findOrThrow(idProfesional);
        if (inicio != null && fin != null) {
            return citaRepository.findByProfesionalIdAndFechaCitaBetween(idProfesional, inicio, fin)
                    .stream().map(this::toDTO).collect(Collectors.toList());
        }
        return citaRepository.findByProfesionalId(idProfesional).stream().map(this::toDTO).collect(Collectors.toList());
    }

    public CitaDTO create(CitaRequest request) {
        Paciente paciente = pacienteService.findOrThrow(request.getIdPaciente());
        Profesional profesional = profesionalService.findOrThrow(request.getIdProfesional());
        Servicio servicio = servicioService.findOrThrow(request.getIdServicio());

        boolean conflicto = citaRepository.existsByProfesionalIdAndFechaCitaAndHoraCita(
                request.getIdProfesional(), request.getFechaCita(), request.getHoraCita());
        if (conflicto) {
            throw new BadRequestException("El profesional ya tiene una cita en esa fecha y hora");
        }

        Cita cita = Cita.builder()
                .paciente(paciente)
                .profesional(profesional)
                .servicio(servicio)
                .fechaCita(request.getFechaCita())
                .horaCita(request.getHoraCita())
                .tipoCita(request.getTipoCita())
                .observaciones(request.getObservaciones())
                .estadoCita(EstadoCita.PROGRAMADA)
                .build();

        return toDTO(citaRepository.save(cita));
    }

    public CitaDTO update(UUID id, CitaRequest request) {
        Cita cita = findOrThrow(id);

        if (cita.getEstadoCita() == EstadoCita.CANCELADA) {
            throw new BadRequestException("No se puede modificar una cita cancelada");
        }

        boolean cambiaServicio = !cita.getServicio().getId().equals(request.getIdServicio());
        if (cambiaServicio && pagoRepository.existsByCitaId(id)) {
            throw new BadRequestException(
                    "No se puede cambiar el servicio de una cita que ya tiene un pago registrado");
        }

        cita.setPaciente(pacienteService.findOrThrow(request.getIdPaciente()));
        cita.setProfesional(profesionalService.findOrThrow(request.getIdProfesional()));
        cita.setServicio(servicioService.findOrThrow(request.getIdServicio()));
        cita.setFechaCita(request.getFechaCita());
        cita.setHoraCita(request.getHoraCita());
        cita.setTipoCita(request.getTipoCita());
        cita.setObservaciones(request.getObservaciones());

        return toDTO(citaRepository.save(cita));
    }

    public CitaDTO reprogramar(UUID id, ReprogramarRequest request) {
        Cita cita = findOrThrow(id);

        if (cita.getEstadoCita() == EstadoCita.CANCELADA || cita.getEstadoCita() == EstadoCita.COMPLETADA) {
            throw new BadRequestException(
                    "No se puede reprogramar una cita " + cita.getEstadoCita().name().toLowerCase());
        }

        boolean conflicto = citaRepository.existsByProfesionalIdAndFechaCitaAndHoraCita(
                cita.getProfesional().getId(), request.getFechaCita(), request.getHoraCita());
        if (conflicto) {
            throw new BadRequestException("El profesional ya tiene una cita en esa fecha y hora");
        }

        cita.setFechaCita(request.getFechaCita());
        cita.setHoraCita(request.getHoraCita());
        cita.setEstadoCita(EstadoCita.REPROGRAMADA);
        if (request.getObservaciones() != null)
            cita.setObservaciones(request.getObservaciones());

        return toDTO(citaRepository.save(cita));
    }

    public CitaDTO cancelar(UUID id) {
        Cita cita = findOrThrow(id);

        if (cita.getEstadoCita() == EstadoCita.CANCELADA) {
            throw new BadRequestException("La cita ya está cancelada");
        }
        if (cita.getEstadoCita() == EstadoCita.COMPLETADA) {
            throw new BadRequestException("No se puede cancelar una cita completada");
        }

        cita.setEstadoCita(EstadoCita.CANCELADA);
        return toDTO(citaRepository.save(cita));
    }

    public Cita findOrThrow(UUID id) {
        return citaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cita no encontrada con id: " + id));
    }

    private CitaDTO toDTO(Cita c) {
        return CitaDTO.builder()
                .id(c.getId())
                .idPaciente(c.getPaciente().getId())
                .nombresPaciente(c.getPaciente().getNombres())
                .apellidosPaciente(c.getPaciente().getApellidos())
                .idProfesional(c.getProfesional().getId())
                .nombresProfesional(c.getProfesional().getNombres())
                .apellidosProfesional(c.getProfesional().getApellidos())
                .idServicio(c.getServicio().getId())
                .nombreServicio(c.getServicio().getNombreServicio())
                .costoServicio(c.getServicio().getCosto())
                .fechaCita(c.getFechaCita())
                .horaCita(c.getHoraCita())
                .estadoCita(c.getEstadoCita())
                .tipoCita(c.getTipoCita())
                .observaciones(c.getObservaciones())
                .build();
    }
}
