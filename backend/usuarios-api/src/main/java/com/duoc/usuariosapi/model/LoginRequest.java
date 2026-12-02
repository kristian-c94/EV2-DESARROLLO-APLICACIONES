package com.duoc.usuariosapi.model;

// Datos que envía la app para iniciar sesión (no es una tabla)
public class LoginRequest {

    private String user;
    private String contrasenia;

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getContrasenia() {
        return contrasenia;
    }

    public void setContrasenia(String contrasenia) {
        this.contrasenia = contrasenia;
    }
}
