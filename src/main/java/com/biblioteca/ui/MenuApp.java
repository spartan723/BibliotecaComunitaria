package com.biblioteca.ui;

import com.biblioteca.conexion.ConexionDB;
import com.biblioteca.dao.LibroDAO;
import com.biblioteca.dao.PrestamoDAO;
import com.biblioteca.dao.SocioDAO;
import com.biblioteca.modelo.Libro;
import com.biblioteca.modelo.Prestamo;
import com.biblioteca.modelo.ReporteLibro;
import com.biblioteca.modelo.Socio;

import java.sql.Date;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Scanner;

public class MenuApp {

    private static final Scanner scanner = new Scanner(System.in);
    private static final SocioDAO socioDAO = new SocioDAO();
    private static final LibroDAO libroDAO = new LibroDAO();
    private static final PrestamoDAO prestamoDAO = new PrestamoDAO();
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    public static void main(String[] args) {
        // Asegurar que el formato de fecha sea estricto
        dateFormat.setLenient(false);
        boolean salir = false;

        System.out.println("=============================================================");
        System.out.println("   BIENVENIDO AL SISTEMA DE GESTIÓN DE BIBLIOTECA COMUNITARIA ");
        System.out.println("=============================================================");

        while (!salir) {
            mostrarMenuPrincipal();
            int opcion = leerEntero("Seleccione una opción: ");
            switch (opcion) {
                case 1:
                    menuSocios();
                    break;
                case 2:
                    menuLibros();
                    break;
                case 3:
                    registrarPrestamo();
                    break;
                case 4:
                    registrarDevolucion();
                    break;
                case 5:
                    verReporteEstadistico();
                    break;
                case 6:
                    salir = true;
                    System.out.println("\n¡Gracias por utilizar el sistema! Cerrando conexión...");
                    ConexionDB.cerrarConexion();
                    break;
                default:
                    System.out.println("\n[Alerta] Opción inválida. Intente de nuevo.");
            }
        }
    }

    private static void mostrarMenuPrincipal() {
        System.out.println("\n----------------- MENÚ PRINCIPAL -----------------");
        System.out.println("1. Gestión de Socios (CRUD)");
        System.out.println("2. Gestión de Libros (CRUD)");
        System.out.println("3. Registrar Préstamo de Libro");
        System.out.println("4. Registrar Devolución de Libro");
        System.out.println("5. Ver Reporte de Demanda (Libros más prestados)");
        System.out.println("6. Salir");
        System.out.println("--------------------------------------------------");
    }

    // ==========================================
    // MENÚ Y CRUD DE SOCIOS
    // ==========================================
    private static void menuSocios() {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- GESTIÓN DE SOCIOS ---");
            System.out.println("1. Registrar Nuevo Socio (Crear)");
            System.out.println("2. Listar Todos los Socios (Leer todos)");
            System.out.println("3. Buscar Socio por ID (Leer uno)");
            System.out.println("4. Actualizar Datos de Socio (Actualizar)");
            System.out.println("5. Eliminar Socio (Eliminar)");
            System.out.println("6. Volver al Menú Principal");
            System.out.println("-------------------------");
            
            int opcion = leerEntero("Seleccione una opción: ");
            switch (opcion) {
                case 1:
                    crearSocio();
                    break;
                case 2:
                    listarSocios();
                    break;
                case 3:
                    buscarSocio();
                    break;
                case 4:
                    actualizarSocio();
                    break;
                case 5:
                    eliminarSocio();
                    break;
                case 6:
                    volver = true;
                    break;
                default:
                    System.out.println("\n[Alerta] Opción inválida.");
            }
        }
    }

    private static void crearSocio() {
        System.out.println("\n--- Registrar Nuevo Socio ---");
        System.out.print("Nombre completo: ");
        String nombre = scanner.nextLine().trim();
        System.out.print("Correo electrónico (email): ");
        String email = scanner.nextLine().trim();

        if (nombre.isEmpty() || email.isEmpty()) {
            System.out.println("[Error] Los campos no pueden estar vacíos.");
            return;
        }

        Socio socio = new Socio(nombre, email);
        try {
            if (socioDAO.crear(socio)) {
                System.out.println("\n[Éxito] Socio registrado exitosamente.");
                System.out.println("ID generado automáticamente: " + socio.getIdSocio());
            }
        } catch (SQLException e) {
            System.out.println("\n[Error al crear socio] " + e.getMessage());
        }
    }

    private static void listarSocios() {
        System.out.println("\n--- Lista de Socios ---");
        try {
            List<Socio> socios = socioDAO.listarTodos();
            if (socios.isEmpty()) {
                System.out.println("No hay socios registrados en el sistema.");
            } else {
                for (Socio s : socios) {
                    System.out.println(s);
                }
            }
        } catch (SQLException e) {
            System.out.println("\n[Error al listar socios] " + e.getMessage());
        }
    }

    private static void buscarSocio() {
        System.out.println("\n--- Buscar Socio por ID ---");
        int id = leerEntero("Ingrese el ID del Socio: ");
        try {
            Socio socio = socioDAO.obtenerPorId(id);
            System.out.println("\nSocio encontrado:");
            System.out.println(socio);
        } catch (SQLException e) {
            System.out.println("\n[Error al buscar socio] " + e.getMessage());
        }
    }

    private static void actualizarSocio() {
        System.out.println("\n--- Actualizar Datos de Socio ---");
        int id = leerEntero("Ingrese el ID del Socio a modificar: ");
        try {
            Socio socioExistente = socioDAO.obtenerPorId(id);
            System.out.println("\nDatos actuales del socio:");
            System.out.println(socioExistente);

            System.out.print("\nNuevo Nombre (deje en blanco para mantener '" + socioExistente.getNombre() + "'): ");
            String nombre = scanner.nextLine().trim();
            if (nombre.isEmpty()) {
                nombre = socioExistente.getNombre();
            }

            System.out.print("Nuevo Correo (deje en blanco para mantener '" + socioExistente.getEmail() + "'): ");
            String email = scanner.nextLine().trim();
            if (email.isEmpty()) {
                email = socioExistente.getEmail();
            }

            System.out.print("Nuevo Estado (Activo/Bloqueado, deje en blanco para mantener '" + socioExistente.getEstado() + "'): ");
            String estado = scanner.nextLine().trim();
            if (estado.isEmpty()) {
                estado = socioExistente.getEstado();
            }

            socioExistente.setNombre(nombre);
            socioExistente.setEmail(email);
            socioExistente.setEstado(estado);

            if (socioDAO.actualizar(socioExistente)) {
                System.out.println("\n[Éxito] Socio actualizado exitosamente.");
            }
        } catch (SQLException e) {
            System.out.println("\n[Error al actualizar socio] " + e.getMessage());
        }
    }

    private static void eliminarSocio() {
        System.out.println("\n--- Eliminar Socio ---");
        int id = leerEntero("Ingrese el ID del Socio a eliminar: ");
        try {
            // Confirmación
            System.out.print("¿Está seguro de que desea eliminar al socio con ID " + id + "? (S/N): ");
            String confirmacion = scanner.nextLine().trim().toLowerCase();
            if (confirmacion.equals("s")) {
                if (socioDAO.eliminar(id)) {
                    System.out.println("\n[Éxito] Socio eliminado del sistema.");
                }
            } else {
                System.out.println("\nOperación cancelada.");
            }
        } catch (SQLException e) {
            System.out.println("\n[Error al eliminar socio] " + e.getMessage());
        }
    }


    // ==========================================
    // MENÚ Y CRUD DE LIBROS
    // ==========================================
    private static void menuLibros() {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- GESTIÓN DE LIBROS ---");
            System.out.println("1. Registrar Nuevo Libro (Crear)");
            System.out.println("2. Listar Todos los Libros (Leer todos)");
            System.out.println("3. Buscar Libro por ID (Leer uno)");
            System.out.println("4. Actualizar Datos de Libro (Actualizar)");
            System.out.println("5. Eliminar Libro (Eliminar)");
            System.out.println("6. Volver al Menú Principal");
            System.out.println("-------------------------");
            
            int opcion = leerEntero("Seleccione una opción: ");
            switch (opcion) {
                case 1:
                    crearLibro();
                    break;
                case 2:
                    listarLibros();
                    break;
                case 3:
                    buscarLibro();
                    break;
                case 4:
                    actualizarLibro();
                    break;
                case 5:
                    eliminarLibro();
                    break;
                case 6:
                    volver = true;
                    break;
                default:
                    System.out.println("\n[Alerta] Opción inválida.");
            }
        }
    }

    private static void crearLibro() {
        System.out.println("\n--- Registrar Nuevo Libro ---");
        System.out.print("Título: ");
        String titulo = scanner.nextLine().trim();
        System.out.print("Autor: ");
        String autor = scanner.nextLine().trim();
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine().trim();
        int ejemplares = leerEntero("Cantidad de ejemplares totales: ");

        if (titulo.isEmpty() || autor.isEmpty() || isbn.isEmpty()) {
            System.out.println("[Error] Los campos no pueden estar vacíos.");
            return;
        }

        Libro libro = new Libro(titulo, autor, isbn, ejemplares);
        try {
            if (libroDAO.crear(libro)) {
                System.out.println("\n[Éxito] Libro registrado exitosamente.");
                System.out.println("ID generado automáticamente: " + libro.getIdLibro());
            }
        } catch (SQLException e) {
            System.out.println("\n[Error al registrar libro] " + e.getMessage());
        }
    }

    private static void listarLibros() {
        System.out.println("\n--- Lista de Libros ---");
        try {
            List<Libro> libros = libroDAO.listarTodos();
            if (libros.isEmpty()) {
                System.out.println("No hay libros registrados en el catálogo.");
            } else {
                for (Libro l : libros) {
                    System.out.println(l);
                }
            }
        } catch (SQLException e) {
            System.out.println("\n[Error al listar libros] " + e.getMessage());
        }
    }

    private static void buscarLibro() {
        System.out.println("\n--- Buscar Libro por ID ---");
        int id = leerEntero("Ingrese el ID del Libro: ");
        try {
            Libro libro = libroDAO.obtenerPorId(id);
            System.out.println("\nLibro encontrado:");
            System.out.println(libro);
        } catch (SQLException e) {
            System.out.println("\n[Error al buscar libro] " + e.getMessage());
        }
    }

    private static void actualizarLibro() {
        System.out.println("\n--- Actualizar Datos de Libro ---");
        int id = leerEntero("Ingrese el ID del Libro a modificar: ");
        try {
            Libro libroExistente = libroDAO.obtenerPorId(id);
            System.out.println("\nDatos actuales del libro:");
            System.out.println(libroExistente);

            System.out.print("\nNuevo Título (deje en blanco para mantener '" + libroExistente.getTitulo() + "'): ");
            String titulo = scanner.nextLine().trim();
            if (titulo.isEmpty()) {
                titulo = libroExistente.getTitulo();
            }

            System.out.print("Nuevo Autor (deje en blanco para mantener '" + libroExistente.getAutor() + "'): ");
            String autor = scanner.nextLine().trim();
            if (autor.isEmpty()) {
                autor = libroExistente.getAutor();
            }

            System.out.print("Nuevo ISBN (deje en blanco para mantener '" + libroExistente.getIsbn() + "'): ");
            String isbn = scanner.nextLine().trim();
            if (isbn.isEmpty()) {
                isbn = libroExistente.getIsbn();
            }

            int ejemplares = leerEnteroOpcional("Nuevo total de ejemplares (deje en blanco para mantener " + libroExistente.getEjemplaresTotales() + "): ", libroExistente.getEjemplaresTotales());

            libroExistente.setTitulo(titulo);
            libroExistente.setAutor(autor);
            libroExistente.setIsbn(isbn);
            libroExistente.setEjemplaresTotales(ejemplares);

            if (libroDAO.actualizar(libroExistente)) {
                System.out.println("\n[Éxito] Libro actualizado exitosamente.");
            }
        } catch (SQLException e) {
            System.out.println("\n[Error al actualizar libro] " + e.getMessage());
        }
    }

    private static void eliminarLibro() {
        System.out.println("\n--- Eliminar Libro ---");
        int id = leerEntero("Ingrese el ID del Libro a eliminar: ");
        try {
            System.out.print("¿Está seguro de que desea eliminar el libro con ID " + id + "? (S/N): ");
            String confirmacion = scanner.nextLine().trim().toLowerCase();
            if (confirmacion.equals("s")) {
                if (libroDAO.eliminar(id)) {
                    System.out.println("\n[Éxito] Libro eliminado del catálogo.");
                }
            } else {
                System.out.println("\nOperación cancelada.");
            }
        } catch (SQLException e) {
            System.out.println("\n[Error al eliminar libro] " + e.getMessage());
        }
    }


    // ==========================================
    // OPERACIÓN: REGISTRAR PRÉSTAMO
    // ==========================================
    private static void registrarPrestamo() {
        System.out.println("\n--- REGISTRAR PRÉSTAMO ---");
        int idSocio = leerEntero("Ingrese el ID del Socio: ");
        int idLibro = leerEntero("Ingrese el ID del Libro: ");

        System.out.print("Ingrese fecha del préstamo (AAAA-MM-DD) [Presione Enter para usar la fecha de hoy]: ");
        String fechaStr = scanner.nextLine().trim();
        Date fechaPrestamo;

        if (fechaStr.isEmpty()) {
            fechaPrestamo = new Date(System.currentTimeMillis());
        } else {
            try {
                java.util.Date parsed = dateFormat.parse(fechaStr);
                fechaPrestamo = new Date(parsed.getTime());
            } catch (ParseException e) {
                System.out.println("[Error] Formato de fecha inválido. Debe ser AAAA-MM-DD.");
                return;
            }
        }

        try {
            if (prestamoDAO.registrarPrestamo(idSocio, idLibro, fechaPrestamo)) {
                System.out.println("\n[Éxito] Préstamo registrado correctamente.");
                System.out.println("La fecha esperada de devolución se ha establecido automáticamente a 14 días.");
                System.out.println("El stock del libro ha disminuido en 1 unidad.");
            }
        } catch (SQLException e) {
            System.out.println("\n[Error al registrar préstamo (Trigger)] " + e.getMessage());
        }
    }

    // ==========================================
    // OPERACIÓN: REGISTRAR DEVOLUCIÓN
    // ==========================================
    private static void registrarDevolucion() {
        System.out.println("\n--- REGISTRAR DEVOLUCIÓN DE LIBRO ---");
        try {
            List<Prestamo> activos = prestamoDAO.listarPrestamosActivos();
            if (activos.isEmpty()) {
                System.out.println("No hay préstamos activos registrados en el sistema.");
                return;
            }

            System.out.println("\nPréstamos Activos actualmente:");
            for (Prestamo p : activos) {
                System.out.println(p);
            }

            int idPrestamo = leerEntero("\nIngrese el ID del Préstamo a devolver: ");
            
            // Verificar que exista
            Prestamo prestamo = prestamoDAO.obtenerPorId(idPrestamo);
            if (prestamo == null) {
                System.out.println("[Error] El ID de préstamo ingresado no existe.");
                return;
            }
            if (prestamo.getFechaDevolucionReal() != null) {
                System.out.println("[Alerta] Este préstamo ya fue devuelto anteriormente.");
                return;
            }

            System.out.print("Ingrese fecha de devolución real (AAAA-MM-DD) [Presione Enter para usar la fecha de hoy]: ");
            String fechaStr = scanner.nextLine().trim();
            Date fechaDevolucion;

            if (fechaStr.isEmpty()) {
                fechaDevolucion = new Date(System.currentTimeMillis());
            } else {
                try {
                    java.util.Date parsed = dateFormat.parse(fechaStr);
                    fechaDevolucion = new Date(parsed.getTime());
                } catch (ParseException e) {
                    System.out.println("[Error] Formato de fecha inválido. Debe ser AAAA-MM-DD.");
                    return;
                }
            }

            if (prestamoDAO.registrarDevolucion(idPrestamo, fechaDevolucion)) {
                // Obtener datos actualizados del préstamo devuelto para mostrar las multas calculadas
                Prestamo devuelto = prestamoDAO.obtenerPorId(idPrestamo);
                System.out.println("\n[Éxito] Libro devuelto correctamente.");
                System.out.println("El stock del libro ha aumentado en 1 unidad.");
                System.out.println("Fecha de vencimiento esperada: " + devuelto.getFechaDevolucionEsperada());
                System.out.println("Fecha de devolución real: " + devuelto.getFechaDevolucionReal());
                
                if (devuelto.getMultaAcumulada() > 0) {
                    System.out.printf("[Multa Aplicada por Retraso] $%.2f USD (Estado: %s)\n", devuelto.getMultaAcumulada(), devuelto.getEstado());
                } else {
                    System.out.println("Devolución a tiempo. No se generaron multas.");
                }
            }
        } catch (SQLException e) {
            System.out.println("\n[Error al registrar devolución (Trigger)] " + e.getMessage());
        }
    }

    // ==========================================
    // OPERACIÓN: VER REPORTE ESTADÍSTICO
    // ==========================================
    private static void verReporteEstadistico() {
        System.out.println("\n=================================== REPORTE DE DEMANDA DE LIBROS ===================================");
        System.out.println("Muestra estadísticas sobre los libros más prestados y clasifica su nivel de demanda (Uso de CASE/TABLE)");
        System.out.println("====================================================================================================");
        try {
            List<ReporteLibro> reporte = prestamoDAO.obtenerReporteLibrosMasPrestados();
            if (reporte.isEmpty()) {
                System.out.println("No hay suficientes datos para generar el reporte.");
            } else {
                for (ReporteLibro item : reporte) {
                    System.out.println(item);
                }
            }
        } catch (SQLException e) {
            System.out.println("\n[Error al obtener reporte] " + e.getMessage());
        }
        System.out.println("====================================================================================================");
    }

    // ==========================================
    // MÉTODOS AUXILIARES DE LECTURA E INPUT
    // ==========================================
    private static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("[Error] Debe ingresar un número entero válido.");
            }
        }
    }

    private static int leerEnteroOpcional(String mensaje, int valorPredeterminado) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim();
            if (entrada.isEmpty()) {
                return valorPredeterminado;
            }
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("[Error] Debe ingresar un número entero o dejar vacío.");
            }
        }
    }
}
