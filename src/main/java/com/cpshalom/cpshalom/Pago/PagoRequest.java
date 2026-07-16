package com.cpshalom.cpshalom.Pago;

import java.math.BigDecimal;
import java.util.UUID;

import com.cpshalom.cpshalom.enums.EstadoPago;
import com.cpshalom.cpshalom.enums.MetodoPago;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PagoRequest {

    @NotNull(message = "La atención médica es obligatoria")
    private UUID idAtencion;

    @NotNull(message = "El monto es obligatorio")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0")
    private BigDecimal monto;

    @NotNull(message = "El método de pago es obligatorio")
    private MetodoPago metodoPago;

    private EstadoPago estadoPago;
}

