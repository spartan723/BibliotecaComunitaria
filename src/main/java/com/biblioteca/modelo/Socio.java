package com.biblioteca.modelo;

import java.sql.Date;

public class Socio {
    private int idSocio;
    private String nombre;
    private String email;
    private Date fechaRegistro;
    private String estado; // 'Activo' o 'Bloqueado'

    public Socio() {}

    public Socio(int idSocio, String nombre, String email, Date fechaRegistro, String estado) {
        this.idSocio = idSocio;
        this.nombre = nombre;
        this.email = email;
        this.fechaRegistro = fechaRegistro;
        this.estado = estado;
    }

    public Socio(String nombre, String email) {
        this.nombre = nombre;
        this.email = email;
    }

    public int getIdSocio() { return idSocio; }
    public void setIdSocio(int idSocio) { this.idSocio = idSocio; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Date getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(Date fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String toString() {
        return String.format("ID: %d | %-20s | %-25s | Registro: %s | Estado: %s", 
                idSocio, nombre, email, fechaRegistro != null ? fechaRegistro.toString() : "N/A", estado);
    }
}
