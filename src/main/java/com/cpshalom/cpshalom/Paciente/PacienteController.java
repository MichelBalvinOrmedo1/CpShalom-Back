package com.cpshalom.cpshalom.Paciente;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cpshalom.cpshalom.ApiResponse.ApiPaths;
import com.cpshalom.cpshalom.ApiResponse.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiPaths.Paciente.BASE)
@RequiredArgsConstructor
public class PacienteController {

    private final PacienteService pacienteService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<PacienteDTO>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(pacienteService.getAll()));
    }

    @GetMapping(ApiPaths.Paciente.BY_ID)
    public ResponseEntity<ApiResponse<PacienteDTO>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(pacienteService.getById(id)));
    }

    @GetMapping(ApiPaths.Paciente.BUSCAR)
    public ResponseEntity<ApiResponse<List<PacienteDTO>>> buscar(@RequestParam String termino) {
        return ResponseEntity.ok(ApiResponse.success(pacienteService.buscar(termino)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PacienteDTO>> create(@Valid @RequestBody PacienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Paciente registrado exitosamente", pacienteService.create(request)));
    }

    @PutMapping(ApiPaths.Paciente.BY_ID)
    public ResponseEntity<ApiResponse<PacienteDTO>> update(@PathVariable UUID id,
            @Valid @RequestBody PacienteRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Paciente actualizado exitosamente", pacienteService.update(id, request)));
    }

    @DeleteMapping(ApiPaths.Paciente.BY_ID)
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        pacienteService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Paciente desactivado exitosamente", null));
    }
}

