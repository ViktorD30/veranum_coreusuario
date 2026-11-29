
package com.veranum.coreusuario.controller;

import com.veranum.coreusuario.dto.ApiResponse;
import com.veranum.coreusuario.dto.UsuarioRequest;
import com.veranum.coreusuario.dto.UsuarioResponse;
import com.veranum.coreusuario.service.UsuarioService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(
        name = "Gestión de Usuarios",
        description = "Operaciones de usuarios protegidas mediante JWT"
)
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    @Operation(
            summary = "Crear un usuario",
            description = "Registra un usuario con contraseña protegida "
                    + "mediante BCrypt. Disponible para ADMIN."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Usuario creado correctamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos o duplicados"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Token ausente, inválido o expirado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "Permisos insuficientes"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Rol no encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "Conflicto de datos")
    })
    public ResponseEntity<ApiResponse<Object>> crearUsuario(
            @Valid @RequestBody UsuarioRequest request) {

        UsuarioResponse usuario =
                usuarioService.crearUsuario(request);

        ApiResponse<Object> respuesta =
                new ApiResponse<>(
                        HttpStatus.CREATED.value(),
                        "Usuario creado con éxito",
                        false,
                        usuario
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(respuesta);
    }

    @GetMapping
    @Operation(
            summary = "Listar todos los usuarios",
            description = "Obtiene los usuarios registrados. "
                    + "Disponible para ADMIN y RECEPCIONISTA."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Usuarios obtenidos correctamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Token ausente, inválido o expirado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "Permisos insuficientes")
    })
    public ResponseEntity<ApiResponse<Object>> obtenerTodos() {

        ApiResponse<Object> respuesta =
                new ApiResponse<>(
                        HttpStatus.OK.value(),
                        "Lista de usuarios obtenida correctamente",
                        false,
                        usuarioService.obtenerTodos()
                );

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar usuario por ID",
            description = "Obtiene el detalle de un usuario. "
                    + "Disponible para ADMIN y RECEPCIONISTA."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Usuario encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Token ausente, inválido o expirado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "Permisos insuficientes"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Usuario no encontrado")
    })
    public ResponseEntity<ApiResponse<Object>> obtenerPorId(
            @PathVariable Long id) {

        ApiResponse<Object> respuesta =
                new ApiResponse<>(
                        HttpStatus.OK.value(),
                        "Detalle del usuario",
                        false,
                        usuarioService.obtenerPorId(id)
                );

        return ResponseEntity.ok(respuesta);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar un usuario",
            description = "Actualiza los datos de un usuario y protege "
                    + "su contraseña mediante BCrypt. Solo ADMIN."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Usuario actualizado correctamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos o duplicados"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Token ausente, inválido o expirado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "Permisos insuficientes"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Usuario o rol no encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "Conflicto de datos")
    })
    public ResponseEntity<ApiResponse<Object>> actualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioRequest request) {

        ApiResponse<Object> respuesta =
                new ApiResponse<>(
                        HttpStatus.OK.value(),
                        "Usuario actualizado correctamente",
                        false,
                        usuarioService.actualizarUsuario(id, request)
                );

        return ResponseEntity.ok(respuesta);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar un usuario",
            description = "Elimina un usuario mediante su ID. Solo ADMIN."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Usuario eliminado correctamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Token ausente, inválido o expirado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "Permisos insuficientes"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Usuario no encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "Conflicto de integridad de datos")
    })
    public ResponseEntity<ApiResponse<Object>> eliminarUsuario(
            @PathVariable Long id) {

        usuarioService.eliminarUsuario(id);

        ApiResponse<Object> respuesta =
                new ApiResponse<>(
                        HttpStatus.OK.value(),
                        "Usuario eliminado correctamente",
                        false,
                        null
                );

        return ResponseEntity.ok(respuesta);
    }

    @PutMapping("/{id}/bloquear")
    @Operation(
            summary = "Bloquear un usuario",
            description = "Bloquea la cuenta e impide nuevos inicios "
                    + "de sesión. Solo ADMIN."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Usuario bloqueado correctamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Token ausente, inválido o expirado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "Permisos insuficientes"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Usuario no encontrado")
    })
    public ResponseEntity<ApiResponse<Object>> bloquearUsuario(
            @PathVariable Long id) {

        ApiResponse<Object> respuesta =
                new ApiResponse<>(
                        HttpStatus.OK.value(),
                        "Usuario bloqueado correctamente",
                        false,
                        usuarioService.bloquearUsuario(id)
                );

        return ResponseEntity.ok(respuesta);
    }

    @PutMapping("/{id}/desbloquear")
    @Operation(
            summary = "Desbloquear un usuario",
            description = "Restablece la habilitación de una cuenta. "
                    + "Solo ADMIN."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Usuario desbloqueado correctamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Token ausente, inválido o expirado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "Permisos insuficientes"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Usuario no encontrado")
    })
    public ResponseEntity<ApiResponse<Object>> desbloquearUsuario(
            @PathVariable Long id) {

        ApiResponse<Object> respuesta =
                new ApiResponse<>(
                        HttpStatus.OK.value(),
                        "Usuario desbloqueado correctamente",
                        false,
                        usuarioService.desbloquearUsuario(id)
                );

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/existe/{rut}")
    @Operation(
            summary = "Verificar existencia de un usuario",
            description = "Comprueba si un RUT está registrado. Solo ADMIN."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Validación de existencia realizada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Token ausente, inválido o expirado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "Permisos insuficientes")
    })
    public ResponseEntity<ApiResponse<Object>> verificarSiExisteRut(
            @PathVariable String rut) {

        ApiResponse<Object> respuesta =
                new ApiResponse<>(
                        HttpStatus.OK.value(),
                        "Validación de existencia realizada",
                        false,
                        usuarioService.existePorRut(rut)
                );

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/validar-reserva/{rut}")
    @Operation(
            summary = "Validar usuario para realizar reservas",
            description = "Comprueba si un cliente está habilitado para "
                    + "reservar. CLIENTE solamente puede validar su propio "
                    + "RUT. ADMIN y RECEPCIONISTA pueden validar otros clientes."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Usuario habilitado para realizar reservas"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Usuario bloqueado o rol no permitido"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Token ausente, inválido o expirado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "Permisos insuficientes o RUT ajeno"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Usuario no encontrado")
    })

    public ResponseEntity<ApiResponse<Object>> validarUsuarioParaReserva(
            @PathVariable String rut,
            @AuthenticationPrincipal Jwt jwt) {

    
        String rutAutenticado = jwt.getSubject();
        String rol = jwt.getClaimAsString("rol");

      
        if ("CLIENTE".equals(rol)
                && !rut.equalsIgnoreCase(rutAutenticado)) {

            ApiResponse<Object> respuesta =
                    new ApiResponse<>(
                            HttpStatus.FORBIDDEN.value(),
                            "No tienes permisos para validar a otro usuario",
                            true,
                            null
                    );

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(respuesta);
        }

        // ADMIN y RECEPCIONISTA pueden validar otros clientes
        ApiResponse<Object> respuesta =
                new ApiResponse<>(
                        HttpStatus.OK.value(),
                        "Usuario habilitado para realizar reservas",
                        false,
                        usuarioService.validarUsuarioParaReserva(rut)
                );

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/roles")
    @Operation(
            summary = "Listar roles del sistema",
            description = "Obtiene los roles registrados en Veranum. Solo ADMIN."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Roles obtenidos correctamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Token ausente, inválido o expirado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "Permisos insuficientes")
    })
    
    public ResponseEntity<ApiResponse<Object>> listarRoles() {

        ApiResponse<Object> respuesta =
                new ApiResponse<>(
                        HttpStatus.OK.value(),
                        "Lista de roles obtenida correctamente",
                        false,
                        usuarioService.listarRoles()
                );

        return ResponseEntity.ok(respuesta);
    }
}
