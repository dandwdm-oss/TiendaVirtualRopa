package Modelo;

import java.util.Date;

public class Usuario {
    int id;
    String nombre;
    String apellidos;
    String email;
    String password;
    String rol;
    Date fecha_registro;

    public Usuario(Date fecha_registro, String rol, String password, String email, String apellidos, String nombre, int id) {
        this.fecha_registro = fecha_registro;
        this.rol = rol.toLowerCase().trim();
        this.password = password;
        this.email = email;
        this.apellidos = apellidos;
        this.nombre = nombre;
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public Date getFecha_registro() {
        return fecha_registro;
    }

    public void setFecha_registro(Date fecha_registro) {
        this.fecha_registro = fecha_registro;
    }
}
