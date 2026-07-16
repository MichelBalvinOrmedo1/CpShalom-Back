package com.cpshalom.cpshalom.Reporte;

import java.math.BigDecimal;
import java.util.Map;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResumenFinancieroDTO {
    private BigDecimal totalIngresos;
    private int totalPagos;
    private int pagosCompletados;
    private int pagosPendientes;
    private Map<String, BigDecimal> ingresosPorMetodoPago;
    private String periodoInicio;
    private String periodoFin;
}

