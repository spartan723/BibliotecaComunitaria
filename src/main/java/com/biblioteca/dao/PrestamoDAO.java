package com.biblioteca.dao;

import com.biblioteca.conexion.ConexionDB;
import com.biblioteca.modelo.Prestamo;
import com.biblioteca.modelo.ReporteLibro;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PrestamoDAO {

    /**
     * Registra un nuevo préstamo en la base de datos.
     * La lógica de negocio (validar socio, validar stock, calcular fecha de vencimiento y restar stock)
     * se ejecuta automáticamente a través del trigger tr_antes_de_prestamo.
     */
    public boolean registrarPrestamo(int idSocio, int idLibro, Date fechaPrestamo) throws SQLException {
        String sql = "INSERT INTO prestamos (id_socio, id_libro, fecha_prestamo) VALUES (?, ?, ?)";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, idSocio);
            pstmt.setInt(2, idLibro);
            pstmt.setDate(3, fechaPrestamo);
            
            int filasAfectadas = pstmt.executeUpdate();
            return filasAfectadas > 0;
        }
    }

    /**
     * Registra la devolución de un libro.
     * La lógica de negocio (calcular días de retraso, calcular multas y sumar stock)
     * se ejecuta automáticamente a través del trigger tr_devolucion_libro.
     */
    public boolean registrarDevolucion(int idPrestamo, Date fechaDevolucionReal) throws SQLException {
        String sql = "UPDATE prestamos SET fecha_devolucion_real = ? WHERE id_prestamo = ? AND fecha_devolucion_real IS NULL";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDate(1, fechaDevolucionReal);
            pstmt.setInt(2, idPrestamo);
            
            int filasAfectadas = pstmt.executeUpdate();
            return filasAfectadas > 0;
        }
    }

    /**
     * Lista todos los préstamos activos (libros no devueltos aún).
     * Invoca la función fn_listar_prestamos_activos().
     */
    public List<Prestamo> listarPrestamosActivos() throws SQLException {
        List<Prestamo> prestamos = new ArrayList<>();
        String sql = "SELECT * FROM fn_listar_prestamos_activos()";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                Prestamo p = new Prestamo();
                p.setIdPrestamo(rs.getInt("id_prestamo"));
                p.setIdSocio(rs.getInt("id_socio"));
                p.setNombreSocio(rs.getString("nombre_socio"));
                p.setIdLibro(rs.getInt("id_libro"));
                p.setTituloLibro(rs.getString("titulo_libro"));
                p.setFechaPrestamo(rs.getDate("fecha_prestamo"));
                p.setFechaDevolucionEsperada(rs.getDate("fecha_devolucion_esperada"));
                p.setEstado(rs.getString("estado"));
                prestamos.add(p);
            }
        }
        return prestamos;
    }

    /**
     * Obtiene un préstamo por su ID.
     */
    public Prestamo obtenerPorId(int idPrestamo) throws SQLException {
        String sql = "SELECT p.*, s.nombre AS nombre_socio, l.titulo AS titulo_libro " +
                     "FROM prestamos p " +
                     "JOIN socios s ON p.id_socio = s.id_socio " +
                     "JOIN libros l ON p.id_libro = l.id_libro " +
                     "WHERE p.id_prestamo = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, idPrestamo);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Prestamo(
                        rs.getInt("id_prestamo"),
                        rs.getInt("id_socio"),
                        rs.getString("nombre_socio"),
                        rs.getInt("id_libro"),
                        rs.getString("titulo_libro"),
                        rs.getDate("fecha_prestamo"),
                        rs.getDate("fecha_devolucion_esperada"),
                        rs.getDate("fecha_devolucion_real"),
                        rs.getDouble("multa_acumulada"),
                        rs.getString("estado")
                    );
                }
            }
        }
        return null;
    }

    /**
     * Genera el reporte estadístico de demanda de libros.
     * Invoca la función fn_reporte_libros_mas_prestados().
     */
    public List<ReporteLibro> obtenerReporteLibrosMasPrestados() throws SQLException {
        List<ReporteLibro> reporte = new ArrayList<>();
        String sql = "SELECT * FROM fn_reporte_libros_mas_prestados()";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                ReporteLibro item = new ReporteLibro(
                    rs.getInt("id_libro"),
                    rs.getString("titulo"),
                    rs.getString("autor"),
                    rs.getLong("total_prestamos"),
                    rs.getInt("ejemplares_disponibles"),
                    rs.getString("nivel_demanda")
                );
                reporte.add(item);
            }
        }
        return reporte;
    }
}
