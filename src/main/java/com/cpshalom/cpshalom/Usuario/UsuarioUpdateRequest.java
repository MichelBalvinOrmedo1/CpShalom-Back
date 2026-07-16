package com.cpshalom.cpshalom.Usuario;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioUpdateRequest {

    @NotNull(message = "El rol es obligatorio")
    private Role role;

    private UUID idProfesional;
    private boolean estado;
}

