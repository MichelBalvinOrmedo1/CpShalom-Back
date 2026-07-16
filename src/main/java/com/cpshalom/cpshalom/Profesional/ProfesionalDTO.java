package com.cpshalom.cpshalom.Profesional;

import java.util.UUID;

import com.cpshalom.cpshalom.enums.EstadoGeneral;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfesionalDTO {
    private UUID id;
    private String nombres;
    private String apellidos;
    private String especialidad;
    private String dni;
    private String numeroColegiatura;
    private String telefono;
    private String correo;
    private EstadoGeneral estado;
}
