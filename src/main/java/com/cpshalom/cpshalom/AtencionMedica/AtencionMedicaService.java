package com.cpshalom.cpshalom.AtencionMedica;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cpshalom.cpshalom.Cita.Cita;
import com.cpshalom.cpshalom.Cita.CitaService;
import com.cpshalom.cpshalom.HistoriaClinica.HistoriaClinica;
import com.cpshalom.cpshalom.HistoriaClinica.HistoriaClinicaService;
import com.cpshalom.cpshalom.Pago.Pago;
import com.cpshalom.cpshalom.Pago.PagoRepository;
import com.cpshalom.cpshalom.Usuario.Role;
import com.cpshalom.cpshalom.Usuario.Usuario;
import com.cpshalom.cpshalom.Usuario.UsuarioService;
import com.cpshalom.cpshalom.enums.EstadoCita;
import com.cpshalom.cpshalom.enums.EstadoPago;
import com.cpshalom.cpshalom.exception.BadRequestException;
import com.cpshalom.cpshalom.exception.NotFoundException;
import com.cpshalom.cpshalom.exception.UnauthorizedException;

@Service
@Transactional
public class AtencionMedicaService {

    @Autowired
    private AtencionMedicaRepository atencionMedicaRepository;

    @Autowired
    private CitaService citaService;

    @Autowired
    private HistoriaClinicaService historiaClinicaService;

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Transactional(readOnly = true)
    public List<AtencionMedicaDTO> getAll() {
        return atencionMedicaRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AtencionMedicaDTO getById(UUID id) {
        return toDTO(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<AtencionMedicaDTO> getByHistoria(UUID idHistoria) {
        historiaClinicaService.findOrThrow(idHistoria);
        return atencionMedicaRepository.findByHistoriaClinicaId(idHistoria)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AtencionMedicaDTO getByCita(UUID idCita) {
        return atencionMedicaRepository.findByCitaId(idCita)
                .map(this::toDTO)
                .orElseThrow(() -> new NotFoundException("No existe atención médica para la cita: " + idCita));
    }

    public AtencionMedicaDTO create(AtencionMedicaRequest request) {
        Cita cita = citaService.findOrThrow(request.getIdCita());

        Usuario usuario = usuarioService.getAuthenticatedUser();
        if (usuario.getRole() == Role.PSICOLOGO) {
            if (usuario.getIdProfesional() == null ||
                    !usuario.getIdProfesional().equals(cita.getProfesional().getId())) {
                throw new UnauthorizedException("Solo puedes registrar atenciones de tus propias citas");
            }
        }

        if (cita.getEstadoCita() == EstadoCita.CANCELADA) {
            throw new BadRequestException("No se puede registrar atención para una cita cancelada");
        }
        if (atencionMedicaRepository.existsByCitaId(request.getIdCita())) {
            throw new BadRequestException("Ya existe una atención médica registrada para esta cita");
        }

        Pago pago = pagoRepository.findByCitaId(request.getIdCita())
                .orElseThrow(() -> new BadRequestException(
                        "No se puede registrar la atención: la cita no tiene un pago registrado"));
        if (pago.getEstadoPago() != EstadoPago.PAGADO) {
            throw new BadRequestException(
                    "No se puede registrar la atención: el pago de la cita debe estar en estado PAGADO (actual: "
                            + pago.getEstadoPago() + ")");
        }

        HistoriaClinica historiaClinica = historiaClinicaService.crearParaPaciente(cita.getPaciente(),
                request.getAntecedentes(), request.getDiagnostico(), request.getTratamiento(),
                request.getObservaciones());

        AtencionMedica atencion = AtencionMedica.builder()
                .cita(cita)
                .historiaClinica(historiaClinica)
                .servicio(cita.getServicio())
                .fechaAtencion(LocalDateTime.now())
                .motivoConsulta(request.getMotivoConsulta())
                .evolucion(request.getEvolucion())
                .recomendaciones(request.getRecomendaciones())
                .build();

        cita.setEstadoCita(EstadoCita.COMPLETADA);

        return toDTO(atencionMedicaRepository.save(atencion));
    }

    public AtencionMedicaDTO update(UUID id, AtencionMedicaRequest request) {
        AtencionMedica atencion = findOrThrow(id);

        atencion.setMotivoConsulta(request.getMotivoConsulta());
        atencion.setEvolucion(request.getEvolucion());
        atencion.setRecomendaciones(request.getRecomendaciones());

        return toDTO(atencionMedicaRepository.save(atencion));
    }

    public AtencionMedica findOrThrow(UUID id) {
        return atencionMedicaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Atención médica no encontrada con id: " + id));
    }

    private AtencionMedicaDTO toDTO(AtencionMedica a) {
        return AtencionMedicaDTO.builder()
                .id(a.getId())
                .idCita(a.getCita().getId())
                .idPaciente(a.getCita().getPaciente().getId())
                .nombresPaciente(a.getCita().getPaciente().getNombres())
                .apellidosPaciente(a.getCita().getPaciente().getApellidos())
                .idProfesional(a.getCita().getProfesional().getId())
                .nombresProfesional(a.getCita().getProfesional().getNombres())
                .idHistoria(a.getHistoriaClinica().getId())
                .idServicio(a.getServicio() != null ? a.getServicio().getId() : null)
                .nombreServicio(a.getServicio() != null ? a.getServicio().getNombreServicio() : null)
                .fechaAtencion(a.getFechaAtencion())
                .motivoConsulta(a.getMotivoConsulta())
                .evolucion(a.getEvolucion())
                .recomendaciones(a.getRecomendaciones())
                .build();
    }
}

