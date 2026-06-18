package com.biblioteca.modelo;

import java.sql.Date;

public class Prestamo {
    private int idPrestamo;
    private int idSocio;
    private String nombreSocio; // Campo de conveniencia para mostrar resultados
    private int idLibro;
    private String tituloLibro; // Campo de conveniencia para mostrar resultados
    private Date fechaPrestamo;
    private Date fechaDevolucionEsperada;
    private Date fechaDevolucionReal;
    private double multaAcumulada;
    private String estado; // 'Prestado', 'Devuelto', 'Vencido'

    public Prestamo() {}

    public Prestamo(int idPrestamo, int idSocio, String nombreSocio, int idLibro, String tituloLibro, 
                    Date fechaPrestamo, Date fechaDevolucionEsperada, Date fechaDevolucionReal, 
                    double multaAcumulada, String estado) {
        this.idPrestamo = idPrestamo;
        this.idSocio = idSocio;
        this.nombreSocio = nombreSocio;
        this.idLibro = idLibro;
        this.tituloLibro = tituloLibro;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucionEsperada = fechaDevolucionEsperada;
        this.fechaDevolucionReal = fechaDevolucionReal;
        this.multaAcumulada = multaAcumulada;
        this.estado = estado;
    }

    public int getIdPrestamo() { return idPrestamo; }
    public void setIdPrestamo(int idPrestamo) { this.idPrestamo = idPrestamo; }

    public int getIdSocio() { return idSocio; }
    public void setIdSocio(int idSocio) { this.idSocio = idSocio; }

    public String getNombreSocio() { return nombreSocio; }
    public void setNombreSocio(String nombreSocio) { this.nombreSocio = nombreSocio; }

    public int getIdLibro() { return idLibro; }
    public void setIdLibro(int idLibro) { this.idLibro = idLibro; }

    public String getTituloLibro() { return tituloLibro; }
    public void setTituloLibro(String tituloLibro) { this.tituloLibro = tituloLibro; }

    public Date getFechaPrestamo() { return fechaPrestamo; }
    public void setFechaPrestamo(Date fechaPrestamo) { this.fechaPrestamo = fechaPrestamo; }

    public Date getFechaDevolucionEsperada() { return fechaDevolucionEsperada; }
    public void setFechaDevolucionEsperada(Date fechaDevolucionEsperada) { this.fechaDevolucionEsperada = fechaDevolucionEsperada; }

    public Date getFechaDevolucionReal() { return fechaDevolucionReal; }
    public void setFechaDevolucionReal(Date fechaDevolucionReal) { this.fechaDevolucionReal = fechaDevolucionReal; }

    public double getMultaAcumulada() { return multaAcumulada; }
    public void setMultaAcumulada(double multaAcumulada) { this.multaAcumulada = multaAcumulada; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String toString() {
        return String.format("ID: %d | Socio: [%d] %-15s | Libro: [%d] %-20s | Prestado: %s | Vence: %s | Devuelto: %s | Multa: $%.2f | Estado: %s",
                idPrestamo, idSocio, nombreSocio, idLibro, tituloLibro, 
                fechaPrestamo, fechaDevolucionEsperada, 
                fechaDevolucionReal != null ? fechaDevolucionReal.toString() : "Pendiente", 
                multaAcumulada, estado);
    }
}
