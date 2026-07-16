package com.cpshalom.cpshalom.Servicio;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cpshalom.cpshalom.ApiResponse.ApiPaths;
import com.cpshalom.cpshalom.ApiResponse.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiPaths.Servicio.BASE)
@RequiredArgsConstructor
public class ServicioController {

    private final ServicioService servicioService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ServicioDTO>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(servicioService.getAll()));
    }

    @GetMapping("/activos")
    public ResponseEntity<ApiResponse<List<ServicioDTO>>> getActivos() {
        return ResponseEntity.ok(ApiResponse.success(servicioService.getActivos()));
    }

    @GetMapping(ApiPaths.Servicio.BY_ID)
    public ResponseEntity<ApiResponse<ServicioDTO>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(servicioService.getById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ServicioDTO>> create(@Valid @RequestBody ServicioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Servicio registrado exitosamente", servicioService.create(request)));
    }

    @PutMapping(ApiPaths.Servicio.BY_ID)
    public ResponseEntity<ApiResponse<ServicioDTO>> update(@PathVariable UUID id,
            @Valid @RequestBody ServicioRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Servicio actualizado exitosamente", servicioService.update(id, request)));
    }

    @DeleteMapping(ApiPaths.Servicio.BY_ID)
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        servicioService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Servicio desactivado exitosamente", null));
    }
}

