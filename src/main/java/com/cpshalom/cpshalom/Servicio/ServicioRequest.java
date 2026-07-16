package com.cpshalom.cpshalom.Servicio;

import java.math.BigDecimal;

import com.cpshalom.cpshalom.enums.EstadoGeneral;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServicioRequest {

    @NotBlank(message = "El nombre del servicio es obligatorio")
    private String nombreServicio;

    private String descripcion;

    @NotNull(message = "El costo es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El costo debe ser mayor a 0")
    private BigDecimal costo;

    private EstadoGeneral estado;
}

