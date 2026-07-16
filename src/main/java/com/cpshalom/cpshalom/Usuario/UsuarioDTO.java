package com.cpshalom.cpshalom.Usuario;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioDTO {
    private UUID id;
    private String username;
    private String correo;
    private Role role;
    private UUID idProfesional;
    private boolean estado;
    private boolean primerLogin;
}
