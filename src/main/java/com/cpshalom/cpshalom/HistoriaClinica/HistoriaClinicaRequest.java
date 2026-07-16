package com.cpshalom.cpshalom.HistoriaClinica;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistoriaClinicaRequest {

    @NotNull(message = "El paciente es obligatorio")
    private UUID idPaciente;

    private String antecedentes;
    private String diagnostico;
    private String tratamiento;
    private String observaciones;
}

