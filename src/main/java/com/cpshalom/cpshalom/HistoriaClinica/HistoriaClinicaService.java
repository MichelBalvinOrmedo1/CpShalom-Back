package com.cpshalom.cpshalom.HistoriaClinica;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cpshalom.cpshalom.Paciente.Paciente;
import com.cpshalom.cpshalom.Paciente.PacienteService;
import com.cpshalom.cpshalom.exception.NotFoundException;

@Service
@Transactional
public class HistoriaClinicaService {

    @Autowired
    private HistoriaClinicaRepository historiaClinicaRepository;

    @Autowired
    private PacienteService pacienteService;

    @Transactional(readOnly = true)
    public List<HistoriaClinicaDTO> getAll() {
        return historiaClinicaRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public HistoriaClinicaDTO getById(UUID id) {
        return toDTO(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<HistoriaClinicaDTO> getByPaciente(UUID idPaciente) {
        pacienteService.findOrThrow(idPaciente);
        return historiaClinicaRepository.findByPacienteIdOrderByFechaCreacionDesc(idPaciente)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public HistoriaClinicaDTO create(HistoriaClinicaRequest request) {
        Paciente paciente = pacienteService.findOrThrow(request.getIdPaciente());

        HistoriaClinica historia = crearParaPaciente(paciente, request.getAntecedentes(),
                request.getDiagnostico(), request.getTratamiento(), request.getObservaciones());

        return toDTO(historia);
    }

    public HistoriaClinicaDTO update(UUID id, HistoriaClinicaRequest request) {
        HistoriaClinica historia = findOrThrow(id);

        historia.setAntecedentes(request.getAntecedentes());
        historia.setDiagnostico(request.getDiagnostico());
        historia.setTratamiento(request.getTratamiento());
        historia.setObservaciones(request.getObservaciones());

        return toDTO(historiaClinicaRepository.save(historia));
    }

    public HistoriaClinica crearParaPaciente(Paciente paciente, String antecedentes, String diagnostico,
            String tratamiento, String observaciones) {
        HistoriaClinica historia = HistoriaClinica.builder()
                .paciente(paciente)
                .fechaCreacion(LocalDateTime.now())
                .antecedentes(antecedentes)
                .diagnostico(diagnostico)
                .tratamiento(tratamiento)
                .observaciones(observaciones)
                .build();

        return historiaClinicaRepository.save(historia);
    }

    public HistoriaClinica findOrThrow(UUID id) {
        return historiaClinicaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Historia clínica no encontrada con id: " + id));
    }

    private HistoriaClinicaDTO toDTO(HistoriaClinica h) {
        return HistoriaClinicaDTO.builder()
                .id(h.getId())
                .idPaciente(h.getPaciente().getId())
                .nombresPaciente(h.getPaciente().getNombres())
                .apellidosPaciente(h.getPaciente().getApellidos())
                .fechaCreacion(h.getFechaCreacion())
                .antecedentes(h.getAntecedentes())
                .diagnostico(h.getDiagnostico())
                .tratamiento(h.getTratamiento())
                .observaciones(h.getObservaciones())
                .build();
    }
}
