package com.cpshalom.cpshalom.Servicio;

import java.math.BigDecimal;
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
public class ServicioDTO {
    private UUID id;
    private String nombreServicio;
    private String descripcion;
    private BigDecimal costo;
    private EstadoGeneral estado;
}

