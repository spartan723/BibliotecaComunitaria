package com.biblioteca.dao;

import com.biblioteca.conexion.ConexionDB;
import com.biblioteca.modelo.Libro;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class LibroDAO {

    /**
     * Crea un nuevo libro llamando al procedimiento almacenado sp_crear_libro.
     */
    public boolean crear(Libro libro) throws SQLException {
        String sql = "CALL sp_crear_libro(?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConexion();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            
            cstmt.setString(1, libro.getTitulo());
            cstmt.setString(2, libro.getAutor());
            cstmt.setString(3, libro.getIsbn());
            cstmt.setInt(4, libro.getEjemplaresTotales());
            cstmt.registerOutParameter(5, Types.INTEGER);
            
            cstmt.execute();
            
            int idGenerado = cstmt.getInt(5);
            libro.setIdLibro(idGenerado);
            libro.setEjemplaresDisponibles(libro.getEjemplaresTotales()); // Al crear, todos están disponibles
            return true;
        }
    }

    /**
     * Lee un libro por su ID llamando al procedimiento almacenado sp_leer_libro.
     */
    public Libro obtenerPorId(int idLibro) throws SQLException {
        String sql = "CALL sp_leer_libro(?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConexion();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            
            cstmt.setInt(1, idLibro);
            cstmt.registerOutParameter(2, Types.VARCHAR); // titulo
            cstmt.registerOutParameter(3, Types.VARCHAR); // autor
            cstmt.registerOutParameter(4, Types.VARCHAR); // isbn
            cstmt.registerOutParameter(5, Types.INTEGER); // ejemplares_totales
            cstmt.registerOutParameter(6, Types.INTEGER); // ejemplares_disponibles
            
            cstmt.execute();
            
            Libro libro = new Libro();
            libro.setIdLibro(idLibro);
            libro.setTitulo(cstmt.getString(2));
            libro.setAutor(cstmt.getString(3));
            libro.setIsbn(cstmt.getString(4));
            libro.setEjemplaresTotales(cstmt.getInt(5));
            libro.setEjemplaresDisponibles(cstmt.getInt(6));
            return libro;
        }
    }

    /**
     * Actualiza un libro llamando al procedimiento almacenado sp_actualizar_libro.
     */
    public boolean actualizar(Libro libro) throws SQLException {
        String sql = "CALL sp_actualizar_libro(?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConexion();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            
            cstmt.setInt(1, libro.getIdLibro());
            cstmt.setString(2, libro.getTitulo());
            cstmt.setString(3, libro.getAutor());
            cstmt.setString(4, libro.getIsbn());
            cstmt.setInt(5, libro.getEjemplaresTotales());
            
            cstmt.execute();
            return true;
        }
    }

    /**
     * Elimina un libro por su ID llamando al procedimiento almacenado sp_eliminar_libro.
     */
    public boolean eliminar(int idLibro) throws SQLException {
        String sql = "CALL sp_eliminar_libro(?)";
        try (Connection conn = ConexionDB.getConexion();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            
            cstmt.setInt(1, idLibro);
            cstmt.execute();
            return true;
        }
    }

    /**
     * Lista todos los libros llamando a la función fn_listar_libros().
     */
    public List<Libro> listarTodos() throws SQLException {
        List<Libro> libros = new ArrayList<>();
        String sql = "SELECT * FROM fn_listar_libros()";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                Libro libro = new Libro(
                    rs.getInt("id_libro"),
                    rs.getString("titulo"),
                    rs.getString("autor"),
                    rs.getString("isbn"),
                    rs.getInt("ejemplares_totales"),
                    rs.getInt("ejemplares_disponibles")
                );
                libros.add(libro);
            }
        }
        return libros;
    }
}
