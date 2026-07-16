package com.cpshalom.cpshalom.Paciente;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.cpshalom.cpshalom.enums.EstadoGeneral;
import com.cpshalom.cpshalom.enums.Genero;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PacienteDTO {
    private UUID id;
    private String nombres;
    private String apellidos;
    private String dni;
    private LocalDate fechaNacimiento;
    private Genero genero;
    private String telefono;
    private String correoElectronico;
    private String direccion;
    private LocalDateTime fechaRegistro;
    private EstadoGeneral estado;
}

