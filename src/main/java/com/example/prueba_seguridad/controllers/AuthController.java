package com.example.prueba_seguridad.controllers;

import com.example.prueba_seguridad.dtos.LoginRequest;
import com.example.prueba_seguridad.dtos.LoginResponse;
import com.example.prueba_seguridad.dtos.RegistroRequest;
import com.example.prueba_seguridad.models.Usuario;
import com.example.prueba_seguridad.repository.UsuarioRepository;
import com.example.prueba_seguridad.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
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
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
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

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            UsernamePasswordAuthenticationToken credenciales =
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    );

            Authentication autenticacion = authenticationManager.authenticate(credenciales);
            UserDetails usuario = (UserDetails) autenticacion.getPrincipal();

            String token = jwtService.generarToken(usuario);
            LoginResponse respuesta = new LoginResponse(token);

            return ResponseEntity.ok(respuesta);
        } catch (AuthenticationException ex) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Credenciales inválidas");
        }
    }

}
