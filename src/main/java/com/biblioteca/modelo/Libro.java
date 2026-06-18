package com.biblioteca.modelo;

public class Libro {
    private int idLibro;
    private String titulo;
    private String autor;
    private String isbn;
    private int ejemplaresTotales;
    private int ejemplaresDisponibles;

    public Libro() {}

    public Libro(int idLibro, String titulo, String autor, String isbn, int ejemplaresTotales, int ejemplaresDisponibles) {
        this.idLibro = idLibro;
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.ejemplaresTotales = ejemplaresTotales;
        this.ejemplaresDisponibles = ejemplaresDisponibles;
    }

    public Libro(String titulo, String autor, String isbn, int ejemplaresTotales) {
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.ejemplaresTotales = ejemplaresTotales;
    }

    public int getIdLibro() { return idLibro; }
    public void setIdLibro(int idLibro) { this.idLibro = idLibro; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public int getEjemplaresTotales() { return ejemplaresTotales; }
    public void setEjemplaresTotales(int ejemplaresTotales) { this.ejemplaresTotales = ejemplaresTotales; }

    public int getEjemplaresDisponibles() { return ejemplaresDisponibles; }
    public void setEjemplaresDisponibles(int ejemplaresDisponibles) { this.ejemplaresDisponibles = ejemplaresDisponibles; }

    @Override
    public String toString() {
        return String.format("ID: %d | %-30s | %-20s | ISBN: %-15s | Stock: %d/%d", 
                idLibro, titulo, autor, isbn, ejemplaresDisponibles, ejemplaresTotales);
    }
}
