package com.cpshalom.cpshalom.Paciente;

import java.time.LocalDate;

import com.cpshalom.cpshalom.enums.EstadoGeneral;
import com.cpshalom.cpshalom.enums.Genero;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PacienteRequest {

    @NotBlank(message = "Los nombres son obligatorios")
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios")
    private String apellidos;

    @NotBlank(message = "El DNI es obligatorio")
    @Size(min = 8, max = 8, message = "El DNI debe tener 8 dígitos")
    private String dni;

    private LocalDate fechaNacimiento;
    private Genero genero;

    private String telefono;

    @Email(message = "El correo electrónico no es válido")
    private String correoElectronico;

    private String direccion;
    private EstadoGeneral estado;
}

