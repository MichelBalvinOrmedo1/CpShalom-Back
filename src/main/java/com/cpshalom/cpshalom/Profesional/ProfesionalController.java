package com.cpshalom.cpshalom.Profesional;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
@RequestMapping(ApiPaths.Profesional.BASE)
@RequiredArgsConstructor
public class ProfesionalController {

    private final ProfesionalService profesionalService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProfesionalDTO>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(profesionalService.getAll()));
    }

    @GetMapping(ApiPaths.Profesional.BY_ID)
    public ResponseEntity<ApiResponse<ProfesionalDTO>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(profesionalService.getById(id)));
    }

    @GetMapping("/buscar")
    public ResponseEntity<ApiResponse<List<ProfesionalDTO>>> buscar(@RequestParam String termino) {
        return ResponseEntity.ok(ApiResponse.success(profesionalService.buscar(termino)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProfesionalDTO>> create(@Valid @RequestBody ProfesionalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Profesional registrado exitosamente", profesionalService.create(request)));
    }

    @PutMapping(ApiPaths.Profesional.BY_ID)
    public ResponseEntity<ApiResponse<ProfesionalDTO>> update(@PathVariable UUID id,
            @Valid @RequestBody ProfesionalRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Profesional actualizado exitosamente", profesionalService.update(id, request)));
    }

    @DeleteMapping(ApiPaths.Profesional.BY_ID)
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        profesionalService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Profesional desactivado exitosamente", null));
    }

    @PatchMapping(ApiPaths.Profesional.BY_ID + "/desactivar")
    public ResponseEntity<ApiResponse<Void>> desactivar(@PathVariable UUID id) {
        profesionalService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Profesional desactivado exitosamente", null));
    }
}
