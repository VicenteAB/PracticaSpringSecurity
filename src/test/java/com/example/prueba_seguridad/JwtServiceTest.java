package com.example.prueba_seguridad;

import com.example.prueba_seguridad.security.JwtService;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class JwtServiceTest {

    @Autowired
    private JwtService jwtService;

    @Test
    void generarYExtraerUsernameDebeCoincidir() {
        UserDetails usuario = User.withUsername("vendedor")
                .password("hash-simulado")
                .roles("VENDEDOR")
                .build();

        String token = jwtService.generarToken(usuario);
        System.out.println(token);
        String usernameExtraido = jwtService.extraerUsername(token);

        assertEquals("vendedor", usernameExtraido);
        assertTrue(jwtService.esTokenValido(token, usuario));
    }

    @Test
    void extraerUsernameConTokenAlteradoDebeFallar() {

        UserDetails usuario = User.withUsername("vendedor")
                .password("hash-simulado")
                .roles("VENDEDOR")
                .build();

        String token = jwtService.generarToken(usuario);

        int ultimoIndice = token.length() - 1;
        char reemplazo = token.charAt(ultimoIndice) == 'a' ? 'b' : 'a';

        String tokenAlterado = token.substring(0, ultimoIndice) + reemplazo;

        try {
            jwtService.extraerUsername(tokenAlterado);
            fail("Se esperaba SignatureException al alterar el token");
        } catch (SignatureException ex) {
            // Excepción esperada: la firma ya no coincide
        }

        assertFalse(jwtService.esTokenValido(tokenAlterado, usuario));
    }
}
