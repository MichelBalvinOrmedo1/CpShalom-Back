package com.cpshalom.cpshalom.AtencionMedica;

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
@RequestMapping(ApiPaths.AtencionMedica.BASE)
@RequiredArgsConstructor
public class AtencionMedicaController {

    private final AtencionMedicaService atencionMedicaService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<AtencionMedicaDTO>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(atencionMedicaService.getAll()));
    }

    @GetMapping(ApiPaths.AtencionMedica.BY_ID)
    public ResponseEntity<ApiResponse<AtencionMedicaDTO>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(atencionMedicaService.getById(id)));
    }

    @GetMapping(ApiPaths.AtencionMedica.BY_HISTORIA)
    public ResponseEntity<ApiResponse<List<AtencionMedicaDTO>>> getByHistoria(@PathVariable UUID idHistoria) {
        return ResponseEntity.ok(ApiResponse.success(atencionMedicaService.getByHistoria(idHistoria)));
    }

    @GetMapping(ApiPaths.AtencionMedica.BY_CITA)
    public ResponseEntity<ApiResponse<AtencionMedicaDTO>> getByCita(@PathVariable UUID idCita) {
        return ResponseEntity.ok(ApiResponse.success(atencionMedicaService.getByCita(idCita)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AtencionMedicaDTO>> create(@Valid @RequestBody AtencionMedicaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Atención médica registrada exitosamente", atencionMedicaService.create(request)));
    }

    @PutMapping(ApiPaths.AtencionMedica.BY_ID)
    public ResponseEntity<ApiResponse<AtencionMedicaDTO>> update(@PathVariable UUID id,
            @Valid @RequestBody AtencionMedicaRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Atención médica actualizada exitosamente", atencionMedicaService.update(id, request)));
    }
}

