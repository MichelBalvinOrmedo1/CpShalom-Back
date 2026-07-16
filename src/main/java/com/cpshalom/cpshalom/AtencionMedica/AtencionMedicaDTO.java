package com.cpshalom.cpshalom.AtencionMedica;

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
public class AtencionMedicaDTO {
    private UUID id;
    private UUID idCita;
    private UUID idPaciente;
    private String nombresPaciente;
    private String apellidosPaciente;
    private UUID idProfesional;
    private String nombresProfesional;
    private UUID idHistoria;
    private UUID idServicio;
    private String nombreServicio;
    private LocalDateTime fechaAtencion;
    private String motivoConsulta;
    private String evolucion;
    private String recomendaciones;
}

