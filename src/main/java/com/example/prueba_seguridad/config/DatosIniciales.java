package com.example.prueba_seguridad.config;

import com.example.prueba_seguridad.models.Usuario;
import com.example.prueba_seguridad.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DatosIniciales {

    @Bean
    public CommandLineRunner commandLineRunner(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {

        return new CommandLineRunner() {
            @Override
            public void run(String... args) {
                if (usuarioRepository.count() == 0) {
                    Usuario admin = new Usuario(
                            "admin",
                            passwordEncoder.encode("admin123"),
                            "ADMIN",
                            true
                    );

                    Usuario vendedor = new Usuario(
                            "vendedor",
                            passwordEncoder.encode("vendedor123"),
                            "VENDEDOR",
                            true
                    );

                    Usuario bodega = new Usuario(
                            "bodega",
                            passwordEncoder.encode("bodega123"),
                            "BODEGA",
                            true
                    );

                    usuarioRepository.save(admin);
                    usuarioRepository.save(vendedor);
                    usuarioRepository.save(bodega);
                }
            }
        };
    }
}