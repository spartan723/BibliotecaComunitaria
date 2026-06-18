package com.biblioteca.modelo;

public class ReporteLibro {
    private int idLibro;
    private String titulo;
    private String autor;
    private long totalPrestamos;
    private int ejemplaresDisponibles;
    private String nivelDemanda;

    public ReporteLibro() {}

    public ReporteLibro(int idLibro, String titulo, String autor, long totalPrestamos, int ejemplaresDisponibles, String nivelDemanda) {
        this.idLibro = idLibro;
        this.titulo = titulo;
        this.autor = autor;
        this.totalPrestamos = totalPrestamos;
        this.ejemplaresDisponibles = ejemplaresDisponibles;
        this.nivelDemanda = nivelDemanda;
    }

    public int getIdLibro() { return idLibro; }
    public void setIdLibro(int idLibro) { this.idLibro = idLibro; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public long getTotalPrestamos() { return totalPrestamos; }
    public void setTotalPrestamos(long totalPrestamos) { this.totalPrestamos = totalPrestamos; }

    public int getEjemplaresDisponibles() { return ejemplaresDisponibles; }
    public void setEjemplaresDisponibles(int ejemplaresDisponibles) { this.ejemplaresDisponibles = ejemplaresDisponibles; }

    public String getNivelDemanda() { return nivelDemanda; }
    public void setNivelDemanda(String nivelDemanda) { this.nivelDemanda = nivelDemanda; }

    @Override
    public String toString() {
        return String.format("ID: %d | %-28s | %-18s | Préstamos Totales: %-2d | Disp: %-2d | Demanda: %s",
                idLibro, titulo, autor, totalPrestamos, ejemplaresDisponibles, nivelDemanda);
    }
}
