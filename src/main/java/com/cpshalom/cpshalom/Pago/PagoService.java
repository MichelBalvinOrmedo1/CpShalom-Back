package com.cpshalom.cpshalom.Pago;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cpshalom.cpshalom.Cita.Cita;
import com.cpshalom.cpshalom.Cita.CitaService;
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
public class PagoService {

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private CitaService citaService;

    @Autowired
    private UsuarioService usuarioService;

    @Transactional(readOnly = true)
    public List<PagoDTO> getAll() {
        requireCaja();
        return pagoRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PagoDTO getById(UUID id) {
        requireCaja();
        return toDTO(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public PagoDTO getByCita(UUID idCita) {
        requireCaja();
        return pagoRepository.findByCitaId(idCita)
                .map(this::toDTO)
                .orElseThrow(() -> new NotFoundException("No existe pago para la cita: " + idCita));
    }

    @Transactional(readOnly = true)
    public List<PagoDTO> getByEstado(EstadoPago estadoPago) {
        requireCaja();
        return pagoRepository.findByEstadoPago(estadoPago).stream().map(this::toDTO).collect(Collectors.toList());
    }

    public PagoDTO create(PagoRequest request) {
        requireCaja();

        Cita cita = citaService.findOrThrow(request.getIdCita());

        if (cita.getEstadoCita() == EstadoCita.CANCELADA) {
            throw new BadRequestException("No se puede registrar un pago para una cita cancelada");
        }
        if (pagoRepository.existsByCitaId(request.getIdCita())) {
            throw new BadRequestException("Ya existe un pago registrado para esta cita");
        }

        Pago pago = Pago.builder()
                .cita(cita)
                .monto(request.getMonto() != null ? request.getMonto() : cita.getServicio().getCosto())
                .fechaPago(LocalDateTime.now())
                .metodoPago(request.getMetodoPago())
                .estadoPago(request.getEstadoPago() != null ? request.getEstadoPago() : EstadoPago.PAGADO)
                .build();

        return toDTO(pagoRepository.save(pago));
    }

    public PagoDTO update(UUID id, PagoRequest request) {
        requireCaja();

        Pago pago = findOrThrow(id);

        if (request.getMonto() != null) {
            pago.setMonto(request.getMonto());
        }
        pago.setMetodoPago(request.getMetodoPago());
        if (request.getEstadoPago() != null) pago.setEstadoPago(request.getEstadoPago());

        return toDTO(pagoRepository.save(pago));
    }

    public Pago findOrThrow(UUID id) {
        return pagoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Pago no encontrado con id: " + id));
    }

    private void requireCaja() {
        Usuario usuario = usuarioService.getAuthenticatedUser();
        if (usuario.getRole() != Role.ADMIN && usuario.getRole() != Role.ADMINISTRATIVO) {
            throw new UnauthorizedException("Solo el personal de caja (ADMIN/ADMINISTRATIVO) puede gestionar pagos");
        }
    }

    private PagoDTO toDTO(Pago p) {
        Cita c = p.getCita();
        return PagoDTO.builder()
                .id(p.getId())
                .idCita(c.getId())
                .idPaciente(c.getPaciente().getId())
                .nombresPaciente(c.getPaciente().getNombres())
                .apellidosPaciente(c.getPaciente().getApellidos())
                .idServicio(c.getServicio().getId())
                .nombreServicio(c.getServicio().getNombreServicio())
                .monto(p.getMonto())
                .fechaPago(p.getFechaPago())
                .metodoPago(p.getMetodoPago())
                .estadoPago(p.getEstadoPago())
                .build();
    }
}
