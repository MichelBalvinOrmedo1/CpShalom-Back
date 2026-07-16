package com.cpshalom.cpshalom.HistoriaClinica;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistoriaClinicaDTO {
    private UUID id;
    private UUID idPaciente;
    private String nombresPaciente;
    private String apellidosPaciente;
    private LocalDateTime fechaCreacion;
    private String antecedentes;
    private String diagnostico;
    private String tratamiento;
    private String observaciones;
}

