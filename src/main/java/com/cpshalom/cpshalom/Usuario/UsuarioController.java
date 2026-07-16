package com.cpshalom.cpshalom.Usuario;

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
@RequestMapping(ApiPaths.Usuario.BASE)
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<UsuarioDTO>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(usuarioService.getAll()));
    }

    @GetMapping(ApiPaths.Usuario.BY_ID)
    public ResponseEntity<ApiResponse<UsuarioDTO>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(usuarioService.getById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UsuarioDTO>> create(@Valid @RequestBody UsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Usuario creado exitosamente", usuarioService.create(request)));
    }

    @PutMapping(ApiPaths.Usuario.BY_ID)
    public ResponseEntity<ApiResponse<UsuarioDTO>> update(@PathVariable UUID id,
            @Valid @RequestBody UsuarioUpdateRequest request) {
        return ResponseEntity
                .ok(ApiResponse.success("Usuario actualizado exitosamente", usuarioService.update(id, request)));
    }

    @PutMapping(ApiPaths.Usuario.BY_ID + "/credentials")
    public ResponseEntity<ApiResponse<UsuarioDTO>> updateCredentials(@PathVariable UUID id,
            @Valid @RequestBody CredentialsUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Credenciales actualizadas exitosamente",
                usuarioService.updateCredentials(id, request)));
    }

    @DeleteMapping(ApiPaths.Usuario.BY_ID)
    public ResponseEntity<ApiResponse<Void>> desactivar(@PathVariable UUID id) {
        usuarioService.desactivar(id);
        return ResponseEntity.ok(ApiResponse.success("Usuario desactivado exitosamente", null));
    }
}
