package com.cpshalom.cpshalom.Cita;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import com.cpshalom.cpshalom.enums.TipoCita;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CitaRequest {

    @NotNull(message = "El paciente es obligatorio")
    private UUID idPaciente;

    @NotNull(message = "El profesional es obligatorio")
    private UUID idProfesional;

    @NotNull(message = "El servicio es obligatorio")
    private UUID idServicio;

    @NotNull(message = "La fecha de la cita es obligatoria")
    private LocalDate fechaCita;

    @NotNull(message = "La hora de la cita es obligatoria")
    private LocalTime horaCita;

    private TipoCita tipoCita;
    private String observaciones;
}

