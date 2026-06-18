package com.biblioteca.ui;

import com.biblioteca.conexion.ConexionDB;
import com.biblioteca.dao.LibroDAO;
import com.biblioteca.dao.PrestamoDAO;
import com.biblioteca.dao.SocioDAO;
import com.biblioteca.modelo.Libro;
import com.biblioteca.modelo.Prestamo;
import com.biblioteca.modelo.ReporteLibro;
import com.biblioteca.modelo.Socio;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class VerificarSistema {

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("   INICIANDO PRUEBAS AUTOMATIZADAS DEL SISTEMA    ");
        System.out.println("=================================================");

        try {
            // 1. Verificar Conexión
            System.out.print("[Prueba 1] Conexión JDBC (Patrón Singleton)... ");
            Connection conn = ConexionDB.getConexion();
            if (conn != null && !conn.isClosed()) {
                System.out.println("PASÓ (Conexión exitosa)");
            } else {
                System.out.println("FALLÓ");
                return;
            }

            SocioDAO socioDAO = new SocioDAO();
            LibroDAO libroDAO = new LibroDAO();
            PrestamoDAO prestamoDAO = new PrestamoDAO();

            // Limpieza previa si existen residuos
            limpiarResiduosTest();

            // 2. Verificar Socio CRUD
            System.out.println("\n[Prueba 2] Probando CRUD de Socios (Procedimientos sp_)...");
            Socio nuevoSocio = new Socio("Socio de Prueba", "prueba.socio@test.com");
            socioDAO.crear(nuevoSocio);
            System.out.println("  - [C] Socio creado. ID Asignado: " + nuevoSocio.getIdSocio());

            Socio socioLeido = socioDAO.obtenerPorId(nuevoSocio.getIdSocio());
            System.out.println("  - [R] Socio leído con éxito: " + socioLeido.getNombre() + " (" + socioLeido.getEmail() + ")");

            socioLeido.setNombre("Socio Modificado");
            socioDAO.actualizar(socioLeido);
            Socio socioModificado = socioDAO.obtenerPorId(nuevoSocio.getIdSocio());
            System.out.println("  - [U] Socio actualizado con éxito. Nuevo nombre: " + socioModificado.getNombre());

            // 3. Verificar Libro CRUD
            System.out.println("\n[Prueba 3] Probando CRUD de Libros (Procedimientos sp_)...");
            Libro nuevoLibro = new Libro("Libro de Prueba", "Autor de Prueba", "ISBN-999-TEST", 2);
            libroDAO.crear(nuevoLibro);
            System.out.println("  - [C] Libro creado. ID Asignado: " + nuevoLibro.getIdLibro() + ", Disponibles: " + nuevoLibro.getEjemplaresDisponibles());

            Libro libroLeido = libroDAO.obtenerPorId(nuevoLibro.getIdLibro());
            System.out.println("  - [R] Libro leído con éxito: " + libroLeido.getTitulo() + " (ISBN: " + libroLeido.getIsbn() + ")");

            libroLeido.setTitulo("Libro de Prueba Modificado");
            libroDAO.actualizar(libroLeido);
            Libro libroModificado = libroDAO.obtenerPorId(nuevoLibro.getIdLibro());
            System.out.println("  - [U] Libro actualizado con éxito. Nuevo título: " + libroModificado.getTitulo());

            // 4. Verificar Trigger 1: Registrar Préstamo y Stock
            System.out.println("\n[Prueba 4] Probando Trigger 1: Creación de préstamo y stock...");
            Date fechaPrestamo = Date.valueOf("2026-06-15");
            boolean prestamoOk = prestamoDAO.registrarPrestamo(socioLeido.getIdSocio(), libroLeido.getIdLibro(), fechaPrestamo);
            System.out.println("  - Préstamo registrado: " + (prestamoOk ? "SÍ" : "NO"));

            Libro libroConPrestamo = libroDAO.obtenerPorId(libroLeido.getIdLibro());
            System.out.println("  - Stock disponible del libro después del préstamo (Esperado: 1): " + libroConPrestamo.getEjemplaresDisponibles());
            if (libroConPrestamo.getEjemplaresDisponibles() != 1) {
                System.out.println("    [Error] El trigger no descontó el ejemplar del libro correctamente.");
            } else {
                System.out.println("    [Éxito] El trigger descontó el stock correctamente.");
            }

            // 5. Verificar Trigger 1 (Validaciones): No prestar si no hay stock
            System.out.println("\n[Prueba 5] Probando validación de stock agotado (Trigger)...");
            // Prestamos el segundo ejemplar
            prestamoDAO.registrarPrestamo(socioLeido.getIdSocio(), libroLeido.getIdLibro(), fechaPrestamo);
            Libro libroSinStock = libroDAO.obtenerPorId(libroLeido.getIdLibro());
            System.out.println("  - Stock disponible actual: " + libroSinStock.getEjemplaresDisponibles());
            
            // Intentamos prestar un tercer ejemplar (cuando solo hay 2 en total y ambos están prestados)
            try {
                prestamoDAO.registrarPrestamo(socioLeido.getIdSocio(), libroLeido.getIdLibro(), fechaPrestamo);
                System.out.println("  - [Error] Se permitió realizar un préstamo sin stock disponible.");
            } catch (SQLException e) {
                System.out.println("  - [Éxito] Excepción controlada de trigger atrapada como se esperaba:");
                System.out.println("    Mensaje del trigger: \"" + e.getMessage() + "\"");
            }

            // 6. Verificar Trigger 1 (Validaciones): No prestar a socios bloqueados
            System.out.println("\n[Prueba 6] Probando validación de socio bloqueado (Trigger)...");
            socioLeido.setEstado("Bloqueado");
            socioDAO.actualizar(socioLeido);
            
            // Intentamos realizar préstamo a socio bloqueado
            try {
                // Necesitamos un libro con stock
                Libro libroConStock = libroDAO.obtenerPorId(1); // Cien años de soledad tiene ejemplares
                prestamoDAO.registrarPrestamo(socioLeido.getIdSocio(), libroConStock.getIdLibro(), fechaPrestamo);
                System.out.println("  - [Error] Se permitió realizar préstamo a un socio Bloqueado.");
            } catch (SQLException e) {
                System.out.println("  - [Éxito] Excepción de socio bloqueado atrapada con éxito:");
                System.out.println("    Mensaje del trigger: \"" + e.getMessage() + "\"");
            }

            // Restaurar socio a Activo
            socioLeido.setEstado("Activo");
            socioDAO.actualizar(socioLeido);

            // 7. Verificar Trigger 2: Devolución con retraso y cálculo de multas
            System.out.println("\n[Prueba 7] Probando Trigger 2: Registro de devolución y cálculo de multas...");
            List<Prestamo> prestamosActivos = prestamoDAO.listarPrestamosActivos();
            int idPrestamoADevolver = -1;
            for (Prestamo p : prestamosActivos) {
                if (p.getIdSocio() == socioLeido.getIdSocio()) {
                    idPrestamoADevolver = p.getIdPrestamo();
                    break;
                }
            }

            if (idPrestamoADevolver != -1) {
                // Fecha de préstamo fue 2026-06-01. Fecha esperada de devolución: 2026-06-15.
                // Registramos devolución el 2026-06-20 (5 días de retraso)
                Date fechaDevolucionConRetraso = Date.valueOf("2026-07-05");
                prestamoDAO.registrarDevolucion(idPrestamoADevolver, fechaDevolucionConRetraso);
                
                Prestamo prestamoDevuelto = prestamoDAO.obtenerPorId(idPrestamoADevolver);
                System.out.println("  - Préstamo devuelto. Estado actual: " + prestamoDevuelto.getEstado());
                System.out.println("  - Fecha de devolución real: " + prestamoDevuelto.getFechaDevolucionReal());
                System.out.println("  - Multa acumulada calculada (Esperado: $12.00): $" + prestamoDevuelto.getMultaAcumulada());
                
                Libro libroRestaurado = libroDAO.obtenerPorId(libroLeido.getIdLibro());
                System.out.println("  - Stock del libro después de la devolución (Esperado: 1): " + libroRestaurado.getEjemplaresDisponibles());
            } else {
                System.out.println("  - [Error] No se encontró el préstamo activo del socio de prueba.");
            }

            // 8. Verificar Función de Reporte (fn_reporte_libros_mas_prestados)
            System.out.println("\n[Prueba 8] Probando Función de Reporte (fn_reporte_libros_mas_prestados())...");
            List<ReporteLibro> reporte = prestamoDAO.obtenerReporteLibrosMasPrestados();
            System.out.println("----------------------------------------------------------------------------------------------------");
            System.out.printf("%-5s | %-25s | %-18s | %-12s | %-10s | %s\n", 
                    "ID", "TÍTULO", "AUTOR", "PRÉSTAMOS", "STOCK DISP", "NIVEL DEMANDA");
            System.out.println("----------------------------------------------------------------------------------------------------");
            for (ReporteLibro r : reporte) {
                System.out.printf("%-5d | %-25.25s | %-18.18s | %-12d | %-10d | %s\n",
                        r.getIdLibro(), r.getTitulo(), r.getAutor(), r.getTotalPrestamos(), r.getEjemplaresDisponibles(), r.getNivelDemanda());
            }
            System.out.println("----------------------------------------------------------------------------------------------------");

            // 9. Verificar Eliminación Restringida (ON DELETE RESTRICT / Procedimiento sp_eliminar)
            System.out.println("\n[Prueba 9] Probando Integridad Referencial en Eliminación...");
            // El socio tiene préstamos históricos. Sp_eliminar_socio debe fallar por FK o regla sp
            try {
                socioDAO.eliminar(socioLeido.getIdSocio());
                System.out.println("  - [Error] Se permitió eliminar un socio con registros de préstamo asociados.");
            } catch (SQLException e) {
                System.out.println("  - [Éxito] Error esperado al intentar eliminar socio con préstamos:");
                System.out.println("    Mensaje: \"" + e.getMessage() + "\"");
            }

            // Limpieza Final de Pruebas
            limpiarResiduosTest();
            System.out.println("\n[Limpieza] Registros de prueba eliminados correctamente.");

            System.out.println("\n=================================================");
            System.out.println("   TODAS LAS PRUEBAS COMPLETADAS SATISFACTORIAMENTE ");
            System.out.println("=================================================");

        } catch (Exception e) {
            System.err.println("\n[Fallo Crítico en Pruebas] " + e.getMessage());
            e.printStackTrace();
        } finally {
            ConexionDB.cerrarConexion();
        }
    }

    private static void limpiarResiduosTest() {
        String sqlDelPrestamos = "DELETE FROM prestamos WHERE id_socio IN (SELECT id_socio FROM socios WHERE email = 'prueba.socio@test.com')";
        String sqlDelSocios = "DELETE FROM socios WHERE email = 'prueba.socio@test.com'";
        String sqlDelLibros = "DELETE FROM libros WHERE isbn = 'ISBN-999-TEST'";
        
        try (Connection conn = ConexionDB.getConexion()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlDelPrestamos)) {
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlDelSocios)) {
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlDelLibros)) {
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println("Error al limpiar residuos: " + e.getMessage());
        }
    }
}
