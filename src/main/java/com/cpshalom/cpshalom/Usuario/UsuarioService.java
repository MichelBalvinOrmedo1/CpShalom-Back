package com.cpshalom.cpshalom.Usuario;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cpshalom.cpshalom.exception.BadRequestException;
import com.cpshalom.cpshalom.exception.NotFoundException;
import com.cpshalom.cpshalom.exception.UnauthorizedException;
import com.cpshalom.cpshalom.jwt.JwtService;

@Service
@Transactional
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    public Usuario getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Usuario usuario) {
            return usuario;
        }
        throw new UnauthorizedException("No hay sesión activa");
    }

    public UUID getAuthenticatedUserId() {
        return getAuthenticatedUser().getId();
    }

    public Role getAuthenticatedRole() {
        return getAuthenticatedUser().getRole();
    }

    public LoginResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        } catch (Exception e) {
            throw new UnauthorizedException("Credenciales inválidas");
        }

        Usuario usuario = usuarioRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UnauthorizedException("Usuario no encontrado"));

        if (!usuario.isEstado()) {
            throw new UnauthorizedException("El usuario está desactivado");
        }

        return LoginResponse.builder()
                .token(jwtService.generateToken(usuario))
                .usuario(toDTO(usuario))
                .build();
    }

    @Transactional(readOnly = true)
    public List<UsuarioDTO> getAll() {
        return usuarioRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UsuarioDTO getById(UUID id) {
        return toDTO(findOrThrow(id));
    }

    public UsuarioDTO create(UsuarioRequest request) {
        return create(request, false);
    }

    public UsuarioDTO create(UsuarioRequest request, boolean primerLogin) {
        usuarioRepository.findByUsername(request.getUsername()).ifPresent(u -> {
            throw new BadRequestException("Ya existe un usuario con el username: " + request.getUsername());
        });

        Usuario usuario = Usuario.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .correo(request.getCorreo())
                .role(request.getRole())
                .idProfesional(request.getIdProfesional())
                .estado(true)
                .primerLogin(primerLogin)
                .build();

        return toDTO(usuarioRepository.save(usuario));
    }

    public UsuarioDTO updateCredentials(UUID id, CredentialsUpdateRequest request) {
        Usuario usuario = findOrThrow(id);

        if (!usuario.getUsername().equals(request.getUsername())) {
            usuarioRepository.findByUsername(request.getUsername()).ifPresent(u -> {
                throw new BadRequestException("Ya existe un usuario con el username: " + request.getUsername());
            });
            usuario.setUsername(request.getUsername());
        }

        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setPrimerLogin(false);

        return toDTO(usuarioRepository.save(usuario));
    }

    public UsuarioDTO update(UUID id, UsuarioUpdateRequest request) {
        Usuario usuario = findOrThrow(id);
        usuario.setRole(request.getRole());
        usuario.setIdProfesional(request.getIdProfesional());
        usuario.setEstado(request.isEstado());
        return toDTO(usuarioRepository.save(usuario));
    }

    public void desactivar(UUID id) {
        Usuario usuario = findOrThrow(id);
        usuario.setEstado(false);
        usuarioRepository.save(usuario);
    }

    public Usuario findOrThrow(UUID id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado con id: " + id));
    }

    private UsuarioDTO toDTO(Usuario u) {
        return UsuarioDTO.builder()
                .id(u.getId())
                .username(u.getUsername())
                .correo(u.getCorreo())
                .role(u.getRole())
                .idProfesional(u.getIdProfesional())
                .estado(u.isEstado())
                .primerLogin(u.isPrimerLogin())
                .build();
    }
}
