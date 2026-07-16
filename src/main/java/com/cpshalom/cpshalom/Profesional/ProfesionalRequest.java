package com.cpshalom.cpshalom.Profesional;

import com.cpshalom.cpshalom.enums.EstadoGeneral;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfesionalRequest {

    @NotBlank(message = "Los nombres son obligatorios")
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios")
    private String apellidos;

    @NotBlank(message = "La especialidad es obligatoria")
    private String especialidad;

    private String dni;

    private String numeroColegiatura;
    private String telefono;

    @Email(message = "El correo no es válido")
    private String correo;

    private EstadoGeneral estado;
}
