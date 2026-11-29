
package com.veranum.coreusuario.controller;

import com.veranum.coreusuario.dto.ApiResponse;
import com.veranum.coreusuario.dto.LoginRequest;
import com.veranum.coreusuario.dto.LoginResponse;
import com.veranum.coreusuario.service.AuthService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(
        name = "Autenticación",
        description = "Inicio de sesión y generación de tokens JWT"
)
public class AuthController {

    private final AuthService authService;

    public AuthController(
            AuthService authService) {

        this.authService = authService;
    }

    // ========================================================
    // INICIO DE SESIÓN Y GENERACIÓN JWT
    // ========================================================

    @PostMapping("/login")
    @Operation(
            summary = "Iniciar sesión",
            description = "Autentica al usuario mediante su RUT "
                    + "y contraseña. Si las credenciales son correctas, "
                    + "genera un token JWT con su identidad, rol "
                    + "y tiempo de expiración. Este endpoint es público."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Autenticación exitosa y JWT generado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Datos de entrada inválidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Credenciales incorrectas o cuenta bloqueada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor")
    })
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response =
                authService.login(request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        200,
                        "Autenticación exitosa",
                        false,
                        response
                )
        );
    }
}
