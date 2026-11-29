
package com.veranum.coreusuario.service;

import com.veranum.coreusuario.dto.LoginRequest;
import com.veranum.coreusuario.dto.LoginResponse;
import com.veranum.coreusuario.exception.CredencialesInvalidasException;
import com.veranum.coreusuario.model.Usuario;
import com.veranum.coreusuario.repository.UsuarioRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {

        // Buscar usuario por RUT
        Usuario usuario = usuarioRepository
                .findByRut(request.getRut())
                .orElseThrow(
                        CredencialesInvalidasException::new
                );

        // Impedir el acceso de usuarios bloqueados
        if (usuario.isBloqueado()) {
            throw new CredencialesInvalidasException();
        }

        // Validar contraseña
        if (!validarPassword(
                request.getPassword(),
                usuario
        )) {
            throw new CredencialesInvalidasException();
        }

        // Obtener rol del usuario
        String rol = usuario
                .getRol()
                .getNombre();

        // Generar JWT
        String token = jwtService.generarToken(
                usuario.getRut(),
                rol
        );

        return new LoginResponse(
                token,
                "Bearer",
                jwtService.getExpirationSeconds(),
                usuario.getRut(),
                rol
        );
    }

    private boolean validarPassword(
            String passwordIngresada,
            Usuario usuario) {

        String passwordGuardada =
                usuario.getPassword();

        if (passwordGuardada == null
                || passwordGuardada.isBlank()) {

            return false;
        }

        // Validar contraseñas protegidas con BCrypt
        if (passwordGuardada.startsWith("$2a$")
                || passwordGuardada.startsWith("$2b$")
                || passwordGuardada.startsWith("$2y$")) {

            return passwordEncoder.matches(
                    passwordIngresada,
                    passwordGuardada
            );
        }

        // Compatibilidad temporal con usuarios antiguos
        if (passwordIngresada.equals(passwordGuardada)) {

            usuario.setPassword(
                    passwordEncoder.encode(passwordIngresada)
            );

            usuarioRepository.save(usuario);

            return true;
        }

        return false;
    }
}
