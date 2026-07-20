package com.cpshalom.cpshalom.Pago;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.cpshalom.cpshalom.enums.EstadoPago;
import com.cpshalom.cpshalom.enums.MetodoPago;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PagoDTO {
    private UUID id;
    private UUID idCita;
    private UUID idPaciente;
    private String nombresPaciente;
    private String apellidosPaciente;
    private UUID idServicio;
    private String nombreServicio;
    private BigDecimal monto;
    private LocalDateTime fechaPago;
    private MetodoPago metodoPago;
    private EstadoPago estadoPago;
}
