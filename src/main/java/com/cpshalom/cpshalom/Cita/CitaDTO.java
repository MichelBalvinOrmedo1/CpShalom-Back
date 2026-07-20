package com.cpshalom.cpshalom.Cita;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import com.cpshalom.cpshalom.enums.EstadoCita;
import com.cpshalom.cpshalom.enums.TipoCita;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CitaDTO {
    private UUID id;
    private UUID idPaciente;
    private String nombresPaciente;
    private String apellidosPaciente;
    private UUID idProfesional;
    private String nombresProfesional;
    private String apellidosProfesional;
    private UUID idServicio;
    private String nombreServicio;
    private BigDecimal costoServicio;
    private LocalDate fechaCita;
    private LocalTime horaCita;
    private EstadoCita estadoCita;
    private TipoCita tipoCita;
    private String observaciones;
}

