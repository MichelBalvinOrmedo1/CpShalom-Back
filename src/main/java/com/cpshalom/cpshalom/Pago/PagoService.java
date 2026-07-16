package com.cpshalom.cpshalom.Pago;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cpshalom.cpshalom.AtencionMedica.AtencionMedica;
import com.cpshalom.cpshalom.AtencionMedica.AtencionMedicaService;
import com.cpshalom.cpshalom.enums.EstadoPago;
import com.cpshalom.cpshalom.exception.BadRequestException;
import com.cpshalom.cpshalom.exception.NotFoundException;

@Service
@Transactional
public class PagoService {

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private AtencionMedicaService atencionMedicaService;

    @Transactional(readOnly = true)
    public List<PagoDTO> getAll() {
        return pagoRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PagoDTO getById(UUID id) {
        return toDTO(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public PagoDTO getByAtencion(UUID idAtencion) {
        return pagoRepository.findByAtencionMedicaId(idAtencion)
                .map(this::toDTO)
                .orElseThrow(() -> new NotFoundException("No existe pago para la atención: " + idAtencion));
    }

    @Transactional(readOnly = true)
    public List<PagoDTO> getByEstado(EstadoPago estadoPago) {
        return pagoRepository.findByEstadoPago(estadoPago).stream().map(this::toDTO).collect(Collectors.toList());
    }

    public PagoDTO create(PagoRequest request) {
        AtencionMedica atencion = atencionMedicaService.findOrThrow(request.getIdAtencion());

        if (pagoRepository.existsByAtencionMedicaId(request.getIdAtencion())) {
            throw new BadRequestException("Ya existe un pago registrado para esta atención médica");
        }

        Pago pago = Pago.builder()
                .atencionMedica(atencion)
                .monto(request.getMonto())
                .fechaPago(LocalDateTime.now())
                .metodoPago(request.getMetodoPago())
                .estadoPago(request.getEstadoPago() != null ? request.getEstadoPago() : EstadoPago.PAGADO)
                .build();

        return toDTO(pagoRepository.save(pago));
    }

    public PagoDTO update(UUID id, PagoRequest request) {
        Pago pago = findOrThrow(id);

        pago.setMonto(request.getMonto());
        pago.setMetodoPago(request.getMetodoPago());
        if (request.getEstadoPago() != null) pago.setEstadoPago(request.getEstadoPago());

        return toDTO(pagoRepository.save(pago));
    }

    public Pago findOrThrow(UUID id) {
        return pagoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Pago no encontrado con id: " + id));
    }

    private PagoDTO toDTO(Pago p) {
        AtencionMedica a = p.getAtencionMedica();
        return PagoDTO.builder()
                .id(p.getId())
                .idAtencion(a.getId())
                .idPaciente(a.getCita().getPaciente().getId())
                .nombresPaciente(a.getCita().getPaciente().getNombres())
                .apellidosPaciente(a.getCita().getPaciente().getApellidos())
                .nombreServicio(a.getServicio() != null ? a.getServicio().getNombreServicio() : null)
                .monto(p.getMonto())
                .fechaPago(p.getFechaPago())
                .metodoPago(p.getMetodoPago())
                .estadoPago(p.getEstadoPago())
                .build();
    }
}

