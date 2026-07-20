package com.cpshalom.cpshalom.AtencionMedica;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AtencionMedicaRequest {

    @NotNull(message = "La cita es obligatoria")
    private UUID idCita;

    private String motivoConsulta;
    private String evolucion;
    private String recomendaciones;

    private String antecedentes;
    private String diagnostico;
    private String tratamiento;
    private String observaciones;
}
