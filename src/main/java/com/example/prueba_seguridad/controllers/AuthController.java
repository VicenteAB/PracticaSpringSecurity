package com.example.prueba_seguridad.controllers;

import com.example.prueba_seguridad.dtos.RegistroRequest;
import com.example.prueba_seguridad.models.Usuario;
import com.example.prueba_seguridad.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/registro")
    public ResponseEntity<String> registro(@RequestBody RegistroRequest registroRequest) {

        if (usuarioRepository.existsByUsername(registroRequest.getUsername())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("El nombre de usuario ya existe");
        }

        Usuario nuevoUsuario = new Usuario(
                registroRequest.getUsername(),
                passwordEncoder.encode(registroRequest.getPassword()),
                "VENDEDOR",
                true
        );

        usuarioRepository.save(nuevoUsuario);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Usuario registrado");
    }

}
