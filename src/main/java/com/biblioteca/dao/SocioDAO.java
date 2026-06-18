package com.biblioteca.dao;

import com.biblioteca.conexion.ConexionDB;
import com.biblioteca.modelo.Socio;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class SocioDAO {

    /**
     * Crea un nuevo socio llamando al procedimiento almacenado sp_crear_socio.
     */
    public boolean crear(Socio socio) throws SQLException {
        String sql = "CALL sp_crear_socio(?, ?, ?)";
        try (Connection conn = ConexionDB.getConexion();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            
            cstmt.setString(1, socio.getNombre());
            cstmt.setString(2, socio.getEmail());
            cstmt.registerOutParameter(3, Types.INTEGER);
            
            cstmt.execute();
            
            int idGenerado = cstmt.getInt(3);
            socio.setIdSocio(idGenerado);
            return true;
        }
    }

    /**
     * Lee un socio por su ID llamando al procedimiento almacenado sp_leer_socio.
     */
    public Socio obtenerPorId(int idSocio) throws SQLException {
        String sql = "CALL sp_leer_socio(?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConexion();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            
            cstmt.setInt(1, idSocio);
            cstmt.registerOutParameter(2, Types.VARCHAR); // nombre
            cstmt.registerOutParameter(3, Types.VARCHAR); // email
            cstmt.registerOutParameter(4, Types.DATE);    // fecha_registro
            cstmt.registerOutParameter(5, Types.VARCHAR); // estado
            
            cstmt.execute();
            
            Socio socio = new Socio();
            socio.setIdSocio(idSocio);
            socio.setNombre(cstmt.getString(2));
            socio.setEmail(cstmt.getString(3));
            socio.setFechaRegistro(cstmt.getDate(4));
            socio.setEstado(cstmt.getString(5));
            return socio;
        }
    }

    /**
     * Actualiza un socio llamando al procedimiento almacenado sp_actualizar_socio.
     */
    public boolean actualizar(Socio socio) throws SQLException {
        String sql = "CALL sp_actualizar_socio(?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConexion();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            
            cstmt.setInt(1, socio.getIdSocio());
            cstmt.setString(2, socio.getNombre());
            cstmt.setString(3, socio.getEmail());
            cstmt.setString(4, socio.getEstado());
            
            cstmt.execute();
            return true;
        }
    }

    /**
     * Elimina un socio por su ID llamando al procedimiento almacenado sp_eliminar_socio.
     */
    public boolean eliminar(int idSocio) throws SQLException {
        String sql = "CALL sp_eliminar_socio(?)";
        try (Connection conn = ConexionDB.getConexion();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            
            cstmt.setInt(1, idSocio);
            cstmt.execute();
            return true;
        }
    }

    /**
     * Lista todos los socios llamando a la función fn_listar_socios().
     */
    public List<Socio> listarTodos() throws SQLException {
        List<Socio> socios = new ArrayList<>();
        String sql = "SELECT * FROM fn_listar_socios()";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                Socio socio = new Socio(
                    rs.getInt("id_socio"),
                    rs.getString("nombre"),
                    rs.getString("email"),
                    rs.getDate("fecha_registro"),
                    rs.getString("estado")
                );
                socios.add(socio);
            }
        }
        return socios;
    }
}
