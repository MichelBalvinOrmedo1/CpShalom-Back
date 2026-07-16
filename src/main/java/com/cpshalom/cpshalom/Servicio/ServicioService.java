package com.cpshalom.cpshalom.Servicio;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cpshalom.cpshalom.enums.EstadoGeneral;
import com.cpshalom.cpshalom.exception.NotFoundException;

@Service
@Transactional
public class ServicioService {

    @Autowired
    private ServicioRepository servicioRepository;

    @Transactional(readOnly = true)
    public List<ServicioDTO> getAll() {
        return servicioRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ServicioDTO getById(UUID id) {
        return toDTO(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<ServicioDTO> getActivos() {
        return servicioRepository.findByEstado(EstadoGeneral.ACTIVO).stream().map(this::toDTO).collect(Collectors.toList());
    }

    public ServicioDTO create(ServicioRequest request) {
        Servicio servicio = Servicio.builder()
                .nombreServicio(request.getNombreServicio())
                .descripcion(request.getDescripcion())
                .costo(request.getCosto())
                .estado(request.getEstado() != null ? request.getEstado() : EstadoGeneral.ACTIVO)
                .build();

        return toDTO(servicioRepository.save(servicio));
    }

    public ServicioDTO update(UUID id, ServicioRequest request) {
        Servicio servicio = findOrThrow(id);

        servicio.setNombreServicio(request.getNombreServicio());
        servicio.setDescripcion(request.getDescripcion());
        servicio.setCosto(request.getCosto());
        if (request.getEstado() != null) servicio.setEstado(request.getEstado());

        return toDTO(servicioRepository.save(servicio));
    }

    public void delete(UUID id) {
        Servicio servicio = findOrThrow(id);
        servicio.setEstado(EstadoGeneral.INACTIVO);
        servicioRepository.save(servicio);
    }

    public Servicio findOrThrow(UUID id) {
        return servicioRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Servicio no encontrado con id: " + id));
    }

    private ServicioDTO toDTO(Servicio s) {
        return ServicioDTO.builder()
                .id(s.getId())
                .nombreServicio(s.getNombreServicio())
                .descripcion(s.getDescripcion())
                .costo(s.getCosto())
                .estado(s.getEstado())
                .build();
    }
}

