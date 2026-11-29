package com.veranum.coreusuario.dto;

public class LoginResponse {

    private String token;
    private String tipo;
    private long expiraEn;
    private String rut;
    private String rol;

    public LoginResponse() {
    }

    public LoginResponse(
            String token,
            String tipo,
            long expiraEn,
            String rut,
            String rol) {

        this.token = token;
        this.tipo = tipo;
        this.expiraEn = expiraEn;
        this.rut = rut;
        this.rol = rol;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public long getExpiraEn() {
        return expiraEn;
    }

    public void setExpiraEn(long expiraEn) {
        this.expiraEn = expiraEn;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
