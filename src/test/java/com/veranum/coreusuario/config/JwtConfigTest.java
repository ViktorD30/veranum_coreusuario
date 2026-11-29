
package com.veranum.coreusuario.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import javax.crypto.SecretKey;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtConfigTest {

    private JwtEncoder jwtEncoder;
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void configurarJWT() {

        JwtConfig config = new JwtConfig();

        // Clave aleatoria exclusiva para las pruebas
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);

        String secreto = Base64.getEncoder()
                .encodeToString(bytes);

        SecretKey clave = config.jwtSecretKey(secreto);

        jwtEncoder = config.jwtEncoder(clave);
        jwtDecoder = config.jwtDecoder(clave);
    }

    @Test
    void debeAceptarTokenValido() {

        Instant ahora = Instant.now();

        String token = generarToken(
                "veranum-coreusuario",
                ahora,
                ahora.plusSeconds(3600)
        );

        Jwt jwt = jwtDecoder.decode(token);

        assertEquals("11111111-1", jwt.getSubject());
        assertEquals("ADMIN", jwt.getClaimAsString("rol"));
    }

    @Test
    void debeRechazarEmisorIncorrecto() {

        Instant ahora = Instant.now();

        String token = generarToken(
                "emisor-incorrecto",
                ahora,
                ahora.plusSeconds(3600)
        );

        assertThrows(
                JwtValidationException.class,
                () -> jwtDecoder.decode(token)
        );
    }

    @Test
    void debeRechazarTokenExpirado() {

        Instant ahora = Instant.now();

        String token = generarToken(
                "veranum-coreusuario",
                ahora.minusSeconds(3600),
                ahora.minusSeconds(120)
        );

        assertThrows(
                JwtValidationException.class,
                () -> jwtDecoder.decode(token)
        );
    }

    private String generarToken(
            String emisor,
            Instant fechaEmision,
            Instant fechaExpiracion) {

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(emisor)
                .subject("11111111-1")
                .claim("rol", "ADMIN")
                .issuedAt(fechaEmision)
                .expiresAt(fechaExpiracion)
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}
