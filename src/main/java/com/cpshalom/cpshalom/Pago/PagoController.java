package com.cpshalom.cpshalom.Pago;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cpshalom.cpshalom.ApiResponse.ApiPaths;
import com.cpshalom.cpshalom.ApiResponse.ApiResponse;
import com.cpshalom.cpshalom.enums.EstadoPago;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiPaths.Pago.BASE)
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<PagoDTO>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(pagoService.getAll()));
    }

    @GetMapping(ApiPaths.Pago.BY_ID)
    public ResponseEntity<ApiResponse<PagoDTO>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(pagoService.getById(id)));
    }

    @GetMapping(ApiPaths.Pago.BY_ATENCION)
    public ResponseEntity<ApiResponse<PagoDTO>> getByAtencion(@PathVariable UUID idAtencion) {
        return ResponseEntity.ok(ApiResponse.success(pagoService.getByAtencion(idAtencion)));
    }

    @GetMapping("/estado")
    public ResponseEntity<ApiResponse<List<PagoDTO>>> getByEstado(@RequestParam EstadoPago estadoPago) {
        return ResponseEntity.ok(ApiResponse.success(pagoService.getByEstado(estadoPago)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PagoDTO>> create(@Valid @RequestBody PagoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Pago registrado exitosamente", pagoService.create(request)));
    }

    @PutMapping(ApiPaths.Pago.BY_ID)
    public ResponseEntity<ApiResponse<PagoDTO>> update(@PathVariable UUID id,
            @Valid @RequestBody PagoRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Pago actualizado exitosamente", pagoService.update(id, request)));
    }
}

