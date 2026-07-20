package com.cpshalom.cpshalom.HistoriaClinica;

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
import org.springframework.web.bind.annotation.RestController;

import com.cpshalom.cpshalom.ApiResponse.ApiPaths;
import com.cpshalom.cpshalom.ApiResponse.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiPaths.HistoriaClinica.BASE)
@RequiredArgsConstructor
public class HistoriaClinicaController {

    private final HistoriaClinicaService historiaClinicaService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<HistoriaClinicaDTO>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(historiaClinicaService.getAll()));
    }

    @GetMapping(ApiPaths.HistoriaClinica.BY_ID)
    public ResponseEntity<ApiResponse<HistoriaClinicaDTO>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(historiaClinicaService.getById(id)));
    }

    @GetMapping(ApiPaths.HistoriaClinica.BY_PACIENTE)
    public ResponseEntity<ApiResponse<List<HistoriaClinicaDTO>>> getByPaciente(@PathVariable UUID idPaciente) {
        return ResponseEntity.ok(ApiResponse.success(historiaClinicaService.getByPaciente(idPaciente)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<HistoriaClinicaDTO>> create(@Valid @RequestBody HistoriaClinicaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Historia clínica creada exitosamente", historiaClinicaService.create(request)));
    }

    @PutMapping(ApiPaths.HistoriaClinica.BY_ID)
    public ResponseEntity<ApiResponse<HistoriaClinicaDTO>> update(@PathVariable UUID id,
            @Valid @RequestBody HistoriaClinicaRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Historia clínica actualizada exitosamente", historiaClinicaService.update(id, request)));
    }
}

