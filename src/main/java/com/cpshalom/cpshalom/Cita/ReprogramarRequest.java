package com.cpshalom.cpshalom.Cita;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReprogramarRequest {

    @NotNull(message = "La nueva fecha es obligatoria")
    private LocalDate fechaCita;

    @NotNull(message = "La nueva hora es obligatoria")
    private LocalTime horaCita;

    private String observaciones;
}

