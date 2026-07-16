package com.cpshalom.cpshalom.Cita;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cpshalom.cpshalom.ApiResponse.ApiPaths;
import com.cpshalom.cpshalom.ApiResponse.ApiResponse;
import com.cpshalom.cpshalom.enums.EstadoCita;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiPaths.Cita.BASE)
@RequiredArgsConstructor
public class CitaController {

    private final CitaService citaService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CitaDTO>>> getAll(
            @RequestParam(required = false) EstadoCita estado) {
        return ResponseEntity.ok(ApiResponse.success(citaService.getAll(estado)));
    }

    @GetMapping(ApiPaths.Cita.BY_ID)
    public ResponseEntity<ApiResponse<CitaDTO>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(citaService.getById(id)));
    }

    @GetMapping(ApiPaths.Cita.BY_PACIENTE)
    public ResponseEntity<ApiResponse<List<CitaDTO>>> getByPaciente(@PathVariable UUID idPaciente) {
        return ResponseEntity.ok(ApiResponse.success(citaService.getByPaciente(idPaciente)));
    }

    @GetMapping(ApiPaths.Cita.BY_PROFESIONAL)
    public ResponseEntity<ApiResponse<List<CitaDTO>>> getByProfesional(@PathVariable UUID idProfesional) {
        return ResponseEntity.ok(ApiResponse.success(citaService.getByProfesional(idProfesional)));
    }

    @GetMapping(ApiPaths.Cita.MI_AGENDA)
    public ResponseEntity<ApiResponse<List<CitaDTO>>> getMiAgenda(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(ApiResponse.success(citaService.getMiAgenda(inicio, fin)));
    }

    @GetMapping(ApiPaths.Profesional.AGENDA)
    public ResponseEntity<ApiResponse<List<CitaDTO>>> getAgenda(
            @PathVariable UUID id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(ApiResponse.success(citaService.getAgenda(id, inicio, fin)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CitaDTO>> create(@Valid @RequestBody CitaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Cita registrada exitosamente", citaService.create(request)));
    }

    @PutMapping(ApiPaths.Cita.BY_ID)
    public ResponseEntity<ApiResponse<CitaDTO>> update(@PathVariable UUID id,
            @Valid @RequestBody CitaRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Cita actualizada exitosamente", citaService.update(id, request)));
    }

    @PutMapping(ApiPaths.Cita.REPROGRAMAR)
    public ResponseEntity<ApiResponse<CitaDTO>> reprogramar(@PathVariable UUID id,
            @Valid @RequestBody ReprogramarRequest request) {
        return ResponseEntity
                .ok(ApiResponse.success("Cita reprogramada exitosamente", citaService.reprogramar(id, request)));
    }

    @PatchMapping(ApiPaths.Cita.REPROGRAMAR)
    public ResponseEntity<ApiResponse<CitaDTO>> reprogramarPatch(@PathVariable UUID id,
            @Valid @RequestBody ReprogramarRequest request) {
        return ResponseEntity
                .ok(ApiResponse.success("Cita reprogramada exitosamente", citaService.reprogramar(id, request)));
    }

    @DeleteMapping(ApiPaths.Cita.CANCELAR)
    public ResponseEntity<ApiResponse<CitaDTO>> cancelar(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Cita cancelada exitosamente", citaService.cancelar(id)));
    }

    @PatchMapping(ApiPaths.Cita.CANCELAR)
    public ResponseEntity<ApiResponse<CitaDTO>> cancelarPatch(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Cita cancelada exitosamente", citaService.cancelar(id)));
    }
}
