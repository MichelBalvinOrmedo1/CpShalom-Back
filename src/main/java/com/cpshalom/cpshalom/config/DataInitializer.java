package com.cpshalom.cpshalom.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.cpshalom.cpshalom.Usuario.Role;
import com.cpshalom.cpshalom.Usuario.Usuario;
import com.cpshalom.cpshalom.Usuario.UsuarioRepository;

@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (usuarioRepository.findByUsername("admin").isEmpty()) {
            Usuario admin = Usuario.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("Admin123!"))
                    .correo("admin@consultorio.com")
                    .role(Role.ADMIN)
                    .estado(true)
                    .build();

            usuarioRepository.save(admin);
            log.info("Usuario ADMIN creado por defecto — username: admin / password: Admin123!");
        } else {
            log.info("Usuario ADMIN ya existe, omitiendo creación.");
        }
    }
}

