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

    @NotNull(message = "La historia clínica es obligatoria")
    private UUID idHistoria;

    private UUID idServicio;
    private String motivoConsulta;
    private String evolucion;
    private String recomendaciones;
}

