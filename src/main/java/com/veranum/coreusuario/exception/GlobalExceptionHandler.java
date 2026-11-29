
package com.veranum.coreusuario.exception;

import com.veranum.coreusuario.dto.ApiResponse;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Error de autenticación - HTTP 401
    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<ApiResponse<Object>> manejarCredencialesInvalidas(
            CredencialesInvalidasException ex) {

        ApiResponse<Object> respuesta = new ApiResponse<>(
                HttpStatus.UNAUTHORIZED.value(),
                ex.getMessage(),
                true,
                null
        );

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(respuesta);
    }

    // Recurso no encontrado - HTTP 404
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> manejarNoEncontrado(
            ResourceNotFoundException ex) {

        ApiResponse<Object> respuesta = new ApiResponse<>(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage(),
                true,
                null
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(respuesta);
    }

    // Regla de negocio incumplida - HTTP 400
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Object>> manejarReglaNegocio(
            BusinessException ex) {

        ApiResponse<Object> respuesta = new ApiResponse<>(
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                true,
                null
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(respuesta);
    }

    // Errores de validación - HTTP 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> manejarValidaciones(
            MethodArgumentNotValidException ex) {

        Map<String, String> errores = new HashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errores.put(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        ApiResponse<Object> respuesta = new ApiResponse<>(
                HttpStatus.BAD_REQUEST.value(),
                "Errores de validación en los datos enviados",
                true,
                errores
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(respuesta);
    }

    // JSON inválido - HTTP 400
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Object>> manejarJsonInvalido(
            HttpMessageNotReadableException ex) {

        ApiResponse<Object> respuesta = new ApiResponse<>(
                HttpStatus.BAD_REQUEST.value(),
                "El cuerpo de la solicitud tiene un formato JSON inválido",
                true,
                null
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(respuesta);
    }

    // Conflicto de datos - HTTP 409
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Object>> manejarConflictoDatos(
            DataIntegrityViolationException ex) {

        ApiResponse<Object> respuesta = new ApiResponse<>(
                HttpStatus.CONFLICT.value(),
                "Existe un conflicto con los datos enviados. Revise campos únicos como RUT o email",
                true,
                null
        );

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(respuesta);
    }

    // Error interno del servidor - HTTP 500
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> manejarErrorGeneral(
            Exception ex) {

        ApiResponse<Object> respuesta = new ApiResponse<>(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Ocurrió un error interno en el servidor",
                true,
                null
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(respuesta);
    }
}
