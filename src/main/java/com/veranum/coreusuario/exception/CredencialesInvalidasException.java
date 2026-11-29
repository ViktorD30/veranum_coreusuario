package com.veranum.coreusuario.exception;

public class CredencialesInvalidasException
        extends RuntimeException {

    public CredencialesInvalidasException() {
        super("RUT o contraseña incorrectos");
    }
}