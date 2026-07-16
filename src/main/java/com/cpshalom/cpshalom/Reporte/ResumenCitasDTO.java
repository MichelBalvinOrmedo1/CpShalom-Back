package com.cpshalom.cpshalom.Reporte;

import java.util.Map;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResumenCitasDTO {
    private int totalCitas;
    private Map<String, Long> porEstado;
    private Map<String, Long> porTipo;
    private String periodoInicio;
    private String periodoFin;
}

