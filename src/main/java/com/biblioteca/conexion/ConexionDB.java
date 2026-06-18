package com.biblioteca.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {
    private static Connection conexion = null;
    private static final String URL = "jdbc:postgresql://localhost:5432/biblioteca_db";
    private static final String USUARIO = "postgres";
    private static final String CONTRASENA = "megustael723";

    private ConexionDB() {
        // Constructor privado para evitar instanciación externa (Patrón Singleton)
    }

    /**
     * Retorna la única instancia activa de la conexión a la base de datos.
     * Si no existe o está cerrada, crea una nueva.
     */
    public static synchronized Connection getConexion() throws SQLException {
        try {
            if (conexion == null || conexion.isClosed()) {
                // Registro explícito del Driver de PostgreSQL
                Class.forName("org.postgresql.Driver");
                conexion = DriverManager.getConnection(URL, USUARIO, CONTRASENA);
            }
        } catch (ClassNotFoundException e) {
            System.err.println("[Error ConexionDB] Driver de PostgreSQL no encontrado: " + e.getMessage());
            throw new SQLException("Driver JDBC no disponible.", e);
        }
        return conexion;
    }

    /**
     * Cierra de forma segura la conexión actual.
     */
    public static synchronized void cerrarConexion() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException e) {
            System.err.println("[Error ConexionDB] Error al cerrar la conexión: " + e.getMessage());
        }
    }
}
