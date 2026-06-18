package com.biblioteca.gui;

import com.biblioteca.dao.LibroDAO;
import com.biblioteca.dao.PrestamoDAO;
import com.biblioteca.dao.SocioDAO;
import com.biblioteca.modelo.Libro;
import com.biblioteca.modelo.Prestamo;
import com.biblioteca.modelo.ReporteLibro;
import com.biblioteca.modelo.Socio;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.sql.Date;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class BibliotecaGui extends javax.swing.JFrame {

    private final SocioDAO socioDAO = new SocioDAO();
    private final LibroDAO libroDAO = new LibroDAO();
    private final PrestamoDAO prestamoDAO = new PrestamoDAO();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    // Listas auxiliares para asociar índices de ComboBox con IDs de objetos
    private List<Socio> listaSociosCombo = new ArrayList<>();
    private List<Libro> listaLibrosCombo = new ArrayList<>();

    public BibliotecaGui() {
        initComponents();
        dateFormat.setLenient(false);
        
        // Cargar fecha de hoy en campos correspondientes
        String hoy = dateFormat.format(new java.util.Date());
        txtPrestarFecha.setText(hoy);
        txtDevolverFecha.setText(hoy);
        
        cargarDatosIniciales();
    }

    private void cargarDatosIniciales() {
        refrescarTablasSocios();
        refrescarTablasLibros();
        refrescarTablasPrestamos();
        refrescarReporte();
    }

    // ==========================================
    // MÉTODOS DE REFRESCAR TABLAS Y COMBOS
    // ==========================================
    private void refrescarTablasSocios() {
        DefaultTableModel model = (DefaultTableModel) tblSocios.getModel();
        model.setRowCount(0);
        
        DefaultComboBoxModel<String> comboModel = new DefaultComboBoxModel<>();
        listaSociosCombo.clear();
        
        try {
            List<Socio> socios = socioDAO.listarTodos();
            for (Socio s : socios) {
                model.addRow(new Object[]{
                    s.getIdSocio(),
                    s.getNombre(),
                    s.getEmail(),
                    s.getFechaRegistro(),
                    s.getEstado()
                });
                
                // Cargar solo socios activos para realizar nuevos préstamos
                if ("Activo".equals(s.getEstado())) {
                    comboModel.addElement("[" + s.getIdSocio() + "] " + s.getNombre());
                    listaSociosCombo.add(s);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar socios: " + e.getMessage(), "Error BD", JOptionPane.ERROR_MESSAGE);
        }
        cmbPrestarSocio.setModel(comboModel);
    }

    private void refrescarTablasLibros() {
        DefaultTableModel model = (DefaultTableModel) tblLibros.getModel();
        model.setRowCount(0);
        
        DefaultComboBoxModel<String> comboModel = new DefaultComboBoxModel<>();
        listaLibrosCombo.clear();
        
        try {
            List<Libro> libros = libroDAO.listarTodos();
            for (Libro l : libros) {
                model.addRow(new Object[]{
                    l.getIdLibro(),
                    l.getTitulo(),
                    l.getAutor(),
                    l.getIsbn(),
                    l.getEjemplaresTotales(),
                    l.getEjemplaresDisponibles()
                });
                
                // Cargar libros que tengan stock disponible
                if (l.getEjemplaresDisponibles() > 0) {
                    comboModel.addElement("[" + l.getIdLibro() + "] " + l.getTitulo() + " (Disponibles: " + l.getEjemplaresDisponibles() + ")");
                    listaLibrosCombo.add(l);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar libros: " + e.getMessage(), "Error BD", JOptionPane.ERROR_MESSAGE);
        }
        cmbPrestarLibro.setModel(comboModel);
    }

    private void refrescarTablasPrestamos() {
        DefaultTableModel modelActivos = (DefaultTableModel) tblPrestamosActivos.getModel();
        DefaultTableModel modelDevolver = (DefaultTableModel) tblPrestamosParaDevolver.getModel();
        modelActivos.setRowCount(0);
        modelDevolver.setRowCount(0);
        
        try {
            List<Prestamo> activos = prestamoDAO.listarPrestamosActivos();
            for (Prestamo p : activos) {
                Object[] fila = new Object[]{
                    p.getIdPrestamo(),
                    p.getIdSocio(),
                    p.getNombreSocio(),
                    p.getIdLibro(),
                    p.getTituloLibro(),
                    p.getFechaPrestamo(),
                    p.getFechaDevolucionEsperada()
                };
                modelActivos.addRow(fila);
                modelDevolver.addRow(fila);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar préstamos activos: " + e.getMessage(), "Error BD", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refrescarReporte() {
        DefaultTableModel model = (DefaultTableModel) tblReporte.getModel();
        model.setRowCount(0);
        
        try {
            List<ReporteLibro> reporte = prestamoDAO.obtenerReporteLibrosMasPrestados();
            for (ReporteLibro r : reporte) {
                model.addRow(new Object[]{
                    r.getIdLibro(),
                    r.getTitulo(),
                    r.getAutor(),
                    r.getTotalPrestamos(),
                    r.getEjemplaresDisponibles(),
                    r.getNivelDemanda()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar reporte: " + e.getMessage(), "Error BD", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==========================================
    // CÓDIGO DE COMPATIBILIDAD CON NETBEANS FORM
    // ==========================================
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tabMain = new javax.swing.JTabbedPane();
        panelSocios = new javax.swing.JPanel();
        panelSociosForm = new javax.swing.JPanel();
        lblSocioId = new javax.swing.JLabel();
        txtSocioId = new javax.swing.JTextField();
        lblSocioNombre = new javax.swing.JLabel();
        txtSocioNombre = new javax.swing.JTextField();
        lblSocioEmail = new javax.swing.JLabel();
        txtSocioEmail = new javax.swing.JTextField();
        lblSocioEstado = new javax.swing.JLabel();
        cmbSocioEstado = new javax.swing.JComboBox<>();
        btnSocioCrear = new javax.swing.JButton();
        btnSocioActualizar = new javax.swing.JButton();
        btnSocioEliminar = new javax.swing.JButton();
        btnSocioLimpiar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblSocios = new javax.swing.JTable();
        panelLibros = new javax.swing.JPanel();
        panelLibrosForm = new javax.swing.JPanel();
        lblLibroId = new javax.swing.JLabel();
        txtLibroId = new javax.swing.JTextField();
        lblLibroTitulo = new javax.swing.JLabel();
        txtLibroTitulo = new javax.swing.JTextField();
        lblLibroAutor = new javax.swing.JLabel();
        txtLibroAutor = new javax.swing.JTextField();
        lblLibroIsbn = new javax.swing.JLabel();
        txtLibroIsbn = new javax.swing.JTextField();
        lblLibroEjemplares = new javax.swing.JLabel();
        txtLibroEjemplares = new javax.swing.JTextField();
        btnLibroCrear = new javax.swing.JButton();
        btnLibroActualizar = new javax.swing.JButton();
        btnLibroEliminar = new javax.swing.JButton();
        btnLibroLimpiar = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblLibros = new javax.swing.JTable();
        panelPrestamos = new javax.swing.JPanel();
        panelPrestamosForm = new javax.swing.JPanel();
        lblPrestarSocio = new javax.swing.JLabel();
        cmbPrestarSocio = new javax.swing.JComboBox<>();
        lblPrestarLibro = new javax.swing.JLabel();
        cmbPrestarLibro = new javax.swing.JComboBox<>();
        lblPrestarFecha = new javax.swing.JLabel();
        txtPrestarFecha = new javax.swing.JTextField();
        btnPrestarRegistrar = new javax.swing.JButton();
        panelPrestamosList = new javax.swing.JPanel();
        panelPrestamosHeader = new javax.swing.JPanel();
        lblPrestamosActivosTitulo = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblPrestamosActivos = new javax.swing.JTable();
        panelDevoluciones = new javax.swing.JPanel();
        panelDevolucionesForm = new javax.swing.JPanel();
        lblDevolverId = new javax.swing.JLabel();
        txtDevolverPrestamoId = new javax.swing.JTextField();
        lblDevolverFecha = new javax.swing.JLabel();
        txtDevolverFecha = new javax.swing.JTextField();
        btnDevolverRegistrar = new javax.swing.JButton();
        panelDevolucionesList = new javax.swing.JPanel();
        panelDevolucionesHeader = new javax.swing.JPanel();
        lblDevolucionesInstruccion = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblPrestamosParaDevolver = new javax.swing.JTable();
        panelReporte = new javax.swing.JPanel();
        panelReporteHeader = new javax.swing.JPanel();
        lblReporteInfo = new javax.swing.JLabel();
        btnReporteRefrescar = new javax.swing.JButton();
        jScrollPane5 = new javax.swing.JScrollPane();
        tblReporte = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Sistema de Gestión de Biblioteca Comunitaria");
        setMinimumSize(new java.awt.Dimension(900, 600));

        panelSocios.setLayout(new java.awt.BorderLayout());

        panelSociosForm.setBorder(javax.swing.BorderFactory.createTitledBorder("Datos del Socio"));
        panelSociosForm.setPreferredSize(new java.awt.Dimension(320, 100));

        lblSocioId.setText("ID Socio (Autogenerado al crear)");

        txtSocioId.setEditable(false);

        lblSocioNombre.setText("Nombre Completo:");

        lblSocioEmail.setText("Correo Electrónico:");

        lblSocioEstado.setText("Estado del Socio:");

        cmbSocioEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Activo", "Bloqueado" }));

        btnSocioCrear.setText("Registrar");
        btnSocioCrear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSocioCrearActionPerformed(evt);
            }
        });

        btnSocioActualizar.setText("Actualizar");
        btnSocioActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSocioActualizarActionPerformed(evt);
            }
        });

        btnSocioEliminar.setText("Eliminar");
        btnSocioEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSocioEliminarActionPerformed(evt);
            }
        });

        btnSocioLimpiar.setText("Limpiar");
        btnSocioLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSocioLimpiarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelSociosFormLayout = new javax.swing.GroupLayout(panelSociosForm);
        panelSociosForm.setLayout(panelSociosFormLayout);
        panelSociosFormLayout.setHorizontalGroup(
            panelSociosFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSociosFormLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(panelSociosFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblSocioNombre)
                    .addComponent(lblSocioId)
                    .addComponent(lblSocioEmail)
                    .addComponent(lblSocioEstado)
                    .addGroup(panelSociosFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelSociosFormLayout.createSequentialGroup()
                            .addComponent(btnSocioCrear, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnSocioActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(0, 0, Short.MAX_VALUE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelSociosFormLayout.createSequentialGroup()
                            .addComponent(btnSocioEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(btnSocioLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(0, 0, Short.MAX_VALUE))
                        .addComponent(txtSocioId, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(txtSocioNombre, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(txtSocioEmail, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(cmbSocioEstado, javax.swing.GroupLayout.Alignment.LEADING, 0, 278, Short.MAX_VALUE)))
                .addContainerGap(15, Short.MAX_VALUE))
        );
        panelSociosFormLayout.setVerticalGroup(
            panelSociosFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelSociosFormLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblSocioId)
                .addGap(5, 5, 5)
                .addComponent(txtSocioId, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(lblSocioNombre)
                .addGap(5, 5, 5)
                .addComponent(txtSocioNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(lblSocioEmail)
                .addGap(5, 5, 5)
                .addComponent(txtSocioEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(lblSocioEstado)
                .addGap(5, 5, 5)
                .addComponent(cmbSocioEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35)
                .addGroup(panelSociosFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSocioCrear, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSocioActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15)
                .addGroup(panelSociosFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSocioEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSocioLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(182, Short.MAX_VALUE))
        );

        panelSocios.add(panelSociosForm, java.awt.BorderLayout.WEST);

        tblSocios.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] { "ID Socio", "Nombre", "Email", "Fecha Registro", "Estado" }
        ) {
            Class[] types = new Class [] { java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.Object.class, java.lang.String.class };
            boolean[] canEdit = new boolean [] { false, false, false, false, false };
            public Class getColumnClass(int columnIndex) { return types [columnIndex]; }
            public boolean isCellEditable(int rowIndex, int columnIndex) { return canEdit [columnIndex]; }
        });
        tblSocios.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblSociosMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblSocios);

        panelSocios.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        tabMain.addTab("Gestión de Socios", panelSocios);

        panelLibros.setLayout(new java.awt.BorderLayout());

        panelLibrosForm.setBorder(javax.swing.BorderFactory.createTitledBorder("Datos del Libro"));
        panelLibrosForm.setPreferredSize(new java.awt.Dimension(320, 100));

        lblLibroId.setText("ID Libro (Autogenerado al crear)");

        txtLibroId.setEditable(false);

        lblLibroTitulo.setText("Título del Libro:");

        lblLibroAutor.setText("Autor:");

        lblLibroIsbn.setText("ISBN:");

        lblLibroEjemplares.setText("Ejemplares Totales:");

        btnLibroCrear.setText("Registrar");
        btnLibroCrear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLibroCrearActionPerformed(evt);
            }
        });

        btnLibroActualizar.setText("Actualizar");
        btnLibroActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLibroActualizarActionPerformed(evt);
            }
        });

        btnLibroEliminar.setText("Eliminar");
        btnLibroEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLibroEliminarActionPerformed(evt);
            }
        });

        btnLibroLimpiar.setText("Limpiar");
        btnLibroLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLibroLimpiarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelLibrosFormLayout = new javax.swing.GroupLayout(panelLibrosForm);
        panelLibrosForm.setLayout(panelLibrosFormLayout);
        panelLibrosFormLayout.setHorizontalGroup(
            panelLibrosFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelLibrosFormLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(panelLibrosFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblLibroTitulo)
                    .addComponent(lblLibroId)
                    .addComponent(lblLibroAutor)
                    .addComponent(lblLibroIsbn)
                    .addComponent(lblLibroEjemplares)
                    .addGroup(panelLibrosFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelLibrosFormLayout.createSequentialGroup()
                            .addComponent(btnLibroCrear, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnLibroActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(0, 0, Short.MAX_VALUE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelLibrosFormLayout.createSequentialGroup()
                            .addComponent(btnLibroEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(btnLibroLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(0, 0, Short.MAX_VALUE))
                        .addComponent(txtLibroId, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(txtLibroTitulo, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(txtLibroAutor, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(txtLibroIsbn, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(txtLibroEjemplares, javax.swing.GroupLayout.Alignment.LEADING, 0, 278, Short.MAX_VALUE)))
                .addContainerGap(15, Short.MAX_VALUE))
        );
        panelLibrosFormLayout.setVerticalGroup(
            panelLibrosFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelLibrosFormLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblLibroId)
                .addGap(5, 5, 5)
                .addComponent(txtLibroId, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(lblLibroTitulo)
                .addGap(5, 5, 5)
                .addComponent(txtLibroTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(lblLibroAutor)
                .addGap(5, 5, 5)
                .addComponent(txtLibroAutor, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(lblLibroIsbn)
                .addGap(5, 5, 5)
                .addComponent(txtLibroIsbn, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(lblLibroEjemplares)
                .addGap(5, 5, 5)
                .addComponent(txtLibroEjemplares, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35)
                .addGroup(panelLibrosFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnLibroCrear, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLibroActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15)
                .addGroup(panelLibrosFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnLibroEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLibroLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(107, Short.MAX_VALUE))
        );

        panelLibros.add(panelLibrosForm, java.awt.BorderLayout.WEST);

        tblLibros.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] { "ID Libro", "Título", "Autor", "ISBN", "Totales", "Disponibles" }
        ) {
            Class[] types = new Class [] { java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.Integer.class };
            boolean[] canEdit = new boolean [] { false, false, false, false, false, false };
            public Class getColumnClass(int columnIndex) { return types [columnIndex]; }
            public boolean isCellEditable(int rowIndex, int columnIndex) { return canEdit [columnIndex]; }
        });
        tblLibros.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblLibrosMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblLibros);

        panelLibros.add(jScrollPane2, java.awt.BorderLayout.CENTER);

        tabMain.addTab("Gestión de Libros", panelLibros);

        panelPrestamos.setLayout(new java.awt.BorderLayout());

        panelPrestamosForm.setBorder(javax.swing.BorderFactory.createTitledBorder("Nuevo Préstamo"));
        panelPrestamosForm.setPreferredSize(new java.awt.Dimension(320, 100));

        lblPrestarSocio.setText("Seleccionar Socio:");

        lblPrestarLibro.setText("Seleccionar Libro:");

        lblPrestarFecha.setText("Fecha Préstamo (AAAA-MM-DD):");

        btnPrestarRegistrar.setText("Registrar Préstamo");
        btnPrestarRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrestarRegistrarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelPrestamosFormLayout = new javax.swing.GroupLayout(panelPrestamosForm);
        panelPrestamosForm.setLayout(panelPrestamosFormLayout);
        panelPrestamosFormLayout.setHorizontalGroup(
            panelPrestamosFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPrestamosFormLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(panelPrestamosFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblPrestarSocio)
                    .addComponent(lblPrestarLibro)
                    .addComponent(lblPrestarFecha)
                    .addGroup(panelPrestamosFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(btnPrestarRegistrar, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 278, Short.MAX_VALUE)
                        .addComponent(cmbPrestarSocio, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(cmbPrestarLibro, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(txtPrestarFecha, javax.swing.GroupLayout.Alignment.LEADING)))
                .addContainerGap(15, Short.MAX_VALUE))
        );
        panelPrestamosFormLayout.setVerticalGroup(
            panelPrestamosFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPrestamosFormLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblPrestarSocio)
                .addGap(5, 5, 5)
                .addComponent(cmbPrestarSocio, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(lblPrestarLibro)
                .addGap(5, 5, 5)
                .addComponent(cmbPrestarLibro, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(lblPrestarFecha)
                .addGap(5, 5, 5)
                .addComponent(txtPrestarFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(40, 40, 40)
                .addComponent(btnPrestarRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(238, Short.MAX_VALUE))
        );

        panelPrestamos.add(panelPrestamosForm, java.awt.BorderLayout.WEST);

        panelPrestamosList.setLayout(new java.awt.BorderLayout());

        panelPrestamosHeader.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        panelPrestamosHeader.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblPrestamosActivosTitulo.setFont(new java.awt.Font("Segoe UI", 1, 14));
        lblPrestamosActivosTitulo.setText("Préstamos Activos (Libros en posesiones de socios)");
        panelPrestamosHeader.add(lblPrestamosActivosTitulo);

        panelPrestamosList.add(panelPrestamosHeader, java.awt.BorderLayout.NORTH);

        tblPrestamosActivos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] { "ID Préstamo", "ID Socio", "Socio", "ID Libro", "Libro", "Fecha Préstamo", "Vencimiento" }
        ) {
            Class[] types = new Class [] { java.lang.Integer.class, java.lang.Integer.class, java.lang.String.class, java.lang.Integer.class, java.lang.String.class, java.lang.Object.class, java.lang.Object.class };
            boolean[] canEdit = new boolean [] { false, false, false, false, false, false, false };
            public Class getColumnClass(int columnIndex) { return types [columnIndex]; }
            public boolean isCellEditable(int rowIndex, int columnIndex) { return canEdit [columnIndex]; }
        });
        jScrollPane3.setViewportView(tblPrestamosActivos);

        panelPrestamosList.add(jScrollPane3, java.awt.BorderLayout.CENTER);

        panelPrestamos.add(panelPrestamosList, java.awt.BorderLayout.CENTER);

        tabMain.addTab("Registrar Préstamo", panelPrestamos);

        panelDevoluciones.setLayout(new java.awt.BorderLayout());

        panelDevolucionesForm.setBorder(javax.swing.BorderFactory.createTitledBorder("Devolución"));
        panelDevolucionesForm.setPreferredSize(new java.awt.Dimension(320, 100));

        lblDevolverId.setText("ID Préstamo Seleccionado:");

        txtDevolverPrestamoId.setEditable(false);

        lblDevolverFecha.setText("Fecha Devolución (AAAA-MM-DD):");

        btnDevolverRegistrar.setText("Registrar Devolución");
        btnDevolverRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDevolverRegistrarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelDevolucionesFormLayout = new javax.swing.GroupLayout(panelDevolucionesForm);
        panelDevolucionesForm.setLayout(panelDevolucionesFormLayout);
        panelDevolucionesFormLayout.setHorizontalGroup(
            panelDevolucionesFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDevolucionesFormLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(panelDevolucionesFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDevolverId)
                    .addComponent(lblDevolverFecha)
                    .addGroup(panelDevolucionesFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(btnDevolverRegistrar, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 278, Short.MAX_VALUE)
                        .addComponent(txtDevolverPrestamoId, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(txtDevolverFecha, javax.swing.GroupLayout.Alignment.LEADING)))
                .addContainerGap(15, Short.MAX_VALUE))
        );
        panelDevolucionesFormLayout.setVerticalGroup(
            panelDevolucionesFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDevolucionesFormLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblDevolverId)
                .addGap(5, 5, 5)
                .addComponent(txtDevolverPrestamoId, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(lblDevolverFecha)
                .addGap(5, 5, 5)
                .addComponent(txtDevolverFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(45, 45, 45)
                .addComponent(btnDevolverRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(293, Short.MAX_VALUE))
        );

        panelDevoluciones.add(panelDevolucionesForm, java.awt.BorderLayout.WEST);

        panelDevolucionesList.setLayout(new java.awt.BorderLayout());

        panelDevolucionesHeader.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        panelDevolucionesHeader.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblDevolucionesInstruccion.setFont(new java.awt.Font("Segoe UI", 1, 14));
        lblDevolucionesInstruccion.setText("Seleccione un préstamo de la lista para proceder a su devolución");
        panelDevolucionesHeader.add(lblDevolucionesInstruccion);

        panelDevolucionesList.add(panelDevolucionesHeader, java.awt.BorderLayout.NORTH);

        tblPrestamosParaDevolver.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] { "ID Préstamo", "ID Socio", "Socio", "ID Libro", "Libro", "Fecha Préstamo", "Vencimiento" }
        ) {
            Class[] types = new Class [] { java.lang.Integer.class, java.lang.Integer.class, java.lang.String.class, java.lang.Integer.class, java.lang.String.class, java.lang.Object.class, java.lang.Object.class };
            boolean[] canEdit = new boolean [] { false, false, false, false, false, false, false };
            public Class getColumnClass(int columnIndex) { return types [columnIndex]; }
            public boolean isCellEditable(int rowIndex, int columnIndex) { return canEdit [columnIndex]; }
        });
        tblPrestamosParaDevolver.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPrestamosParaDevolverMouseClicked(evt);
            }
        });
        jScrollPane4.setViewportView(tblPrestamosParaDevolver);

        panelDevolucionesList.add(jScrollPane4, java.awt.BorderLayout.CENTER);

        panelDevoluciones.add(panelDevolucionesList, java.awt.BorderLayout.CENTER);

        tabMain.addTab("Registrar Devolución", panelDevoluciones);

        panelReporte.setLayout(new java.awt.BorderLayout());

        panelReporteHeader.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        panelReporteHeader.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblReporteInfo.setFont(new java.awt.Font("Segoe UI", 1, 14));
        lblReporteInfo.setText("Estadísticas de Libros: Nivel de Demanda (fn_reporte_libros_mas_prestados)");
        panelReporteHeader.add(lblReporteInfo);

        btnReporteRefrescar.setText("Actualizar Reporte");
        btnReporteRefrescar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReporteRefrescarActionPerformed(evt);
            }
        });
        panelReporteHeader.add(btnReporteRefrescar);

        panelReporte.add(panelReporteHeader, java.awt.BorderLayout.NORTH);

        tblReporte.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] { "ID Libro", "Título", "Autor", "Préstamos Totales", "Disponibles", "Nivel de Demanda" }
        ) {
            Class[] types = new Class [] { java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.Long.class, java.lang.Integer.class, java.lang.String.class };
            boolean[] canEdit = new boolean [] { false, false, false, false, false, false };
            public Class getColumnClass(int columnIndex) { return types [columnIndex]; }
            public boolean isCellEditable(int rowIndex, int columnIndex) { return canEdit [columnIndex]; }
        });
        jScrollPane5.setViewportView(tblReporte);

        panelReporte.add(jScrollPane5, java.awt.BorderLayout.CENTER);

        tabMain.addTab("Reporte de Demanda", panelReporte);

        getContentPane().add(tabMain, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // ==========================================
    // MANEJADORES DE EVENTOS (ACCIONES DE BOTÓN)
    // ==========================================
    private void btnSocioCrearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSocioCrearActionPerformed
        String nombre = txtSocioNombre.getText().trim();
        String email = txtSocioEmail.getText().trim();
        
        if (nombre.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Socio socio = new Socio(nombre, email);
        try {
            if (socioDAO.crear(socio)) {
                JOptionPane.showMessageDialog(this, "Socio registrado con éxito. ID: " + socio.getIdSocio(), "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarSocioForm();
                refrescarTablasSocios();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al registrar socio: " + e.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSocioCrearActionPerformed

    private void btnSocioActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSocioActualizarActionPerformed
        String idStr = txtSocioId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un socio de la lista para actualizar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = Integer.parseInt(idStr);
        String nombre = txtSocioNombre.getText().trim();
        String email = txtSocioEmail.getText().trim();
        String estado = (String) cmbSocioEstado.getSelectedItem();
        
        if (nombre.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            Socio socio = socioDAO.obtenerPorId(id);
            socio.setNombre(nombre);
            socio.setEmail(email);
            socio.setEstado(estado);
            
            if (socioDAO.actualizar(socio)) {
                JOptionPane.showMessageDialog(this, "Socio actualizado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarSocioForm();
                refrescarTablasSocios();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al actualizar socio: " + e.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSocioActualizarActionPerformed

    private void btnSocioEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSocioEliminarActionPerformed
        String idStr = txtSocioId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un socio de la lista para eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = Integer.parseInt(idStr);
        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar al socio con ID " + id + "?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (socioDAO.eliminar(id)) {
                    JOptionPane.showMessageDialog(this, "Socio eliminado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    limpiarSocioForm();
                    refrescarTablasSocios();
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "No se puede eliminar el socio:\n" + e.getMessage(), "Error SQL (Integridad)", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnSocioEliminarActionPerformed

    private void btnSocioLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSocioLimpiarActionPerformed
        limpiarSocioForm();
    }//GEN-LAST:event_btnSocioLimpiarActionPerformed

    private void tblSociosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblSociosMouseClicked
        int selectedRow = tblSocios.getSelectedRow();
        if (selectedRow >= 0) {
            txtSocioId.setText(tblSocios.getValueAt(selectedRow, 0).toString());
            txtSocioNombre.setText(tblSocios.getValueAt(selectedRow, 1).toString());
            txtSocioEmail.setText(tblSocios.getValueAt(selectedRow, 2).toString());
            cmbSocioEstado.setSelectedItem(tblSocios.getValueAt(selectedRow, 4).toString());
        }
    }//GEN-LAST:event_tblSociosMouseClicked

    private void btnLibroCrearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLibroCrearActionPerformed
        String titulo = txtLibroTitulo.getText().trim();
        String autor = txtLibroAutor.getText().trim();
        String isbn = txtLibroIsbn.getText().trim();
        String ejemplaresStr = txtLibroEjemplares.getText().trim();
        
        if (titulo.isEmpty() || autor.isEmpty() || isbn.isEmpty() || ejemplaresStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int ejemplares;
        try {
            ejemplares = Integer.parseInt(ejemplaresStr);
            if (ejemplares < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ingrese una cantidad válida de ejemplares (número entero positivo).", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Libro libro = new Libro(titulo, autor, isbn, ejemplares);
        try {
            if (libroDAO.crear(libro)) {
                JOptionPane.showMessageDialog(this, "Libro registrado con éxito. ID: " + libro.getIdLibro(), "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarLibroForm();
                refrescarTablasLibros();
                refrescarReporte();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al registrar libro: " + e.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnLibroCrearActionPerformed

    private void btnLibroActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLibroActualizarActionPerformed
        String idStr = txtLibroId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un libro de la lista para actualizar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = Integer.parseInt(idStr);
        String titulo = txtLibroTitulo.getText().trim();
        String autor = txtLibroAutor.getText().trim();
        String isbn = txtLibroIsbn.getText().trim();
        String ejemplaresStr = txtLibroEjemplares.getText().trim();
        
        if (titulo.isEmpty() || autor.isEmpty() || isbn.isEmpty() || ejemplaresStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int ejemplares;
        try {
            ejemplares = Integer.parseInt(ejemplaresStr);
            if (ejemplares < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ingrese una cantidad válida de ejemplares.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            Libro libro = libroDAO.obtenerPorId(id);
            libro.setTitulo(titulo);
            libro.setAutor(autor);
            libro.setIsbn(isbn);
            libro.setEjemplaresTotales(ejemplares);
            
            if (libroDAO.actualizar(libro)) {
                JOptionPane.showMessageDialog(this, "Libro actualizado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarLibroForm();
                refrescarTablasLibros();
                refrescarReporte();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al actualizar libro: " + e.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnLibroActualizarActionPerformed

    private void btnLibroEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLibroEliminarActionPerformed
        String idStr = txtLibroId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un libro de la lista para eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = Integer.parseInt(idStr);
        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar el libro con ID " + id + "?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (libroDAO.eliminar(id)) {
                    JOptionPane.showMessageDialog(this, "Libro eliminado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    limpiarLibroForm();
                    refrescarTablasLibros();
                    refrescarReporte();
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "No se puede eliminar el libro:\n" + e.getMessage(), "Error SQL (Integridad)", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnLibroEliminarActionPerformed

    private void btnLibroLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLibroLimpiarActionPerformed
        limpiarLibroForm();
    }//GEN-LAST:event_btnLibroLimpiarActionPerformed

    private void tblLibrosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblLibrosMouseClicked
        int selectedRow = tblLibros.getSelectedRow();
        if (selectedRow >= 0) {
            txtLibroId.setText(tblLibros.getValueAt(selectedRow, 0).toString());
            txtLibroTitulo.setText(tblLibros.getValueAt(selectedRow, 1).toString());
            txtLibroAutor.setText(tblLibros.getValueAt(selectedRow, 2).toString());
            txtLibroIsbn.setText(tblLibros.getValueAt(selectedRow, 3).toString());
            txtLibroEjemplares.setText(tblLibros.getValueAt(selectedRow, 4).toString());
        }
    }//GEN-LAST:event_tblLibrosMouseClicked

    private void btnPrestarRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrestarRegistrarActionPerformed
        int indexSocio = cmbPrestarSocio.getSelectedIndex();
        int indexLibro = cmbPrestarLibro.getSelectedIndex();
        String fechaStr = txtPrestarFecha.getText().trim();
        
        if (indexSocio < 0 || indexLibro < 0 || fechaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un socio, libro e ingresar una fecha.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Socio socio = listaSociosCombo.get(indexSocio);
        Libro libro = listaLibrosCombo.get(indexLibro);
        
        Date fechaPrestamo;
        try {
            java.util.Date parsed = dateFormat.parse(fechaStr);
            fechaPrestamo = new Date(parsed.getTime());
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Formato de fecha inválido. Utilice AAAA-MM-DD.", "Error Fecha", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            if (prestamoDAO.registrarPrestamo(socio.getIdSocio(), libro.getIdLibro(), fechaPrestamo)) {
                JOptionPane.showMessageDialog(this, "Préstamo registrado con éxito.\nFecha de vencimiento: se calcula a 14 días.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                refrescarTablasLibros();
                refrescarTablasPrestamos();
                refrescarReporte();
            }
        } catch (SQLException e) {
            // El trigger lanza excepciones que atrapamos aquí y mostramos al usuario de forma amigable
            JOptionPane.showMessageDialog(this, "No se pudo realizar el préstamo (Trigger):\n" + e.getMessage(), "Restricción de Negocio", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnPrestarRegistrarActionPerformed

    private void tblPrestamosParaDevolverMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPrestamosParaDevolverMouseClicked
        int selectedRow = tblPrestamosParaDevolver.getSelectedRow();
        if (selectedRow >= 0) {
            txtDevolverPrestamoId.setText(tblPrestamosParaDevolver.getValueAt(selectedRow, 0).toString());
        }
    }//GEN-LAST:event_tblPrestamosParaDevolverMouseClicked

    private void btnDevolverRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDevolverRegistrarActionPerformed
        String idStr = txtDevolverPrestamoId.getText().trim();
        String fechaStr = txtDevolverFecha.getText().trim();
        
        if (idStr.isEmpty() || fechaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un préstamo de la lista e ingrese la fecha de devolución.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int idPrestamo = Integer.parseInt(idStr);
        Date fechaDevolucion;
        try {
            java.util.Date parsed = dateFormat.parse(fechaStr);
            fechaDevolucion = new Date(parsed.getTime());
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Formato de fecha inválido. Utilice AAAA-MM-DD.", "Error Fecha", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            if (prestamoDAO.registrarDevolucion(idPrestamo, fechaDevolucion)) {
                // Obtener datos post-devolución (multas, etc) para informar al usuario
                Prestamo p = prestamoDAO.obtenerPorId(idPrestamo);
                String mensaje = "Devolución registrada con éxito.\nEl stock del libro ha sido restaurado.";
                if (p.getMultaAcumulada() > 0) {
                    mensaje += String.format("\n\n[Multa Generada por Retraso] $%.2f USD", p.getMultaAcumulada());
                } else {
                    mensaje += "\nPréstamo devuelto a tiempo (sin multas).";
                }
                
                JOptionPane.showMessageDialog(this, mensaje, "Devolución Completada", JOptionPane.INFORMATION_MESSAGE);
                txtDevolverPrestamoId.setText("");
                refrescarTablasLibros();
                refrescarTablasPrestamos();
                refrescarReporte();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "No se pudo realizar la devolución (Trigger):\n" + e.getMessage(), "Error Devolución", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnDevolverRegistrarActionPerformed

    private void btnReporteRefrescarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReporteRefrescarActionPerformed
        refrescarReporte();
    }//GEN-LAST:event_btnReporteRefrescarActionPerformed

    // ==========================================
    // MÉTODOS AUXILIARES DE LIMPIEZA
    // ==========================================
    private void limpiarSocioForm() {
        txtSocioId.setText("");
        txtSocioNombre.setText("");
        txtSocioEmail.setText("");
        cmbSocioEstado.setSelectedIndex(0);
        tblSocios.clearSelection();
    }

    private void limpiarLibroForm() {
        txtLibroId.setText("");
        txtLibroTitulo.setText("");
        txtLibroAutor.setText("");
        txtLibroIsbn.setText("");
        txtLibroEjemplares.setText("");
        tblLibros.clearSelection();
    }

    // Variables declaration - do not modify//GEN-BEGIN:initComponents
    private javax.swing.JButton btnDevolverRegistrar;
    private javax.swing.JButton btnLibroActualizar;
    private javax.swing.JButton btnLibroCrear;
    private javax.swing.JButton btnLibroEliminar;
    private javax.swing.JButton btnLibroLimpiar;
    private javax.swing.JButton btnPrestarRegistrar;
    private javax.swing.JButton btnReporteRefrescar;
    private javax.swing.JButton btnSocioActualizar;
    private javax.swing.JButton btnSocioCrear;
    private javax.swing.JButton btnSocioEliminar;
    private javax.swing.JButton btnSocioLimpiar;
    private javax.swing.JComboBox<String> cmbPrestarLibro;
    private javax.swing.JComboBox<String> cmbPrestarSocio;
    private javax.swing.JComboBox<String> cmbSocioEstado;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JLabel lblDevolverFecha;
    private javax.swing.JLabel lblDevolverId;
    private javax.swing.JLabel lblDevolucionesInstruccion;
    private javax.swing.JLabel lblLibroAutor;
    private javax.swing.JLabel lblLibroEjemplares;
    private javax.swing.JLabel lblLibroId;
    private javax.swing.JLabel lblLibroIsbn;
    private javax.swing.JLabel lblLibroTitulo;
    private javax.swing.JLabel lblPrestarFecha;
    private javax.swing.JLabel lblPrestarLibro;
    private javax.swing.JLabel lblPrestarSocio;
    private javax.swing.JLabel lblPrestamosActivosTitulo;
    private javax.swing.JLabel lblReporteInfo;
    private javax.swing.JLabel lblSocioEmail;
    private javax.swing.JLabel lblSocioEstado;
    private javax.swing.JLabel lblSocioId;
    private javax.swing.JLabel lblSocioNombre;
    private javax.swing.JPanel panelDevoluciones;
    private javax.swing.JPanel panelDevolucionesForm;
    private javax.swing.JPanel panelDevolucionesHeader;
    private javax.swing.JPanel panelDevolucionesList;
    private javax.swing.JPanel panelLibros;
    private javax.swing.JPanel panelLibrosForm;
    private javax.swing.JPanel panelPrestamos;
    private javax.swing.JPanel panelPrestamosForm;
    private javax.swing.JPanel panelPrestamosHeader;
    private javax.swing.JPanel panelPrestamosList;
    private javax.swing.JPanel panelReporte;
    private javax.swing.JPanel panelReporteHeader;
    private javax.swing.JPanel panelSocios;
    private javax.swing.JPanel panelSociosForm;
    private javax.swing.JTabbedPane tabMain;
    private javax.swing.JTable tblLibros;
    private javax.swing.JTable tblPrestamosActivos;
    private javax.swing.JTable tblPrestamosParaDevolver;
    private javax.swing.JTable tblReporte;
    private javax.swing.JTable tblSocios;
    private javax.swing.JTextField txtDevolverFecha;
    private javax.swing.JTextField txtDevolverPrestamoId;
    private javax.swing.JTextField txtLibroAutor;
    private javax.swing.JTextField txtLibroEjemplares;
    private javax.swing.JTextField txtLibroId;
    private javax.swing.JTextField txtLibroIsbn;
    private javax.swing.JTextField txtLibroTitulo;
    private javax.swing.JTextField txtPrestarFecha;
    private javax.swing.JTextField txtSocioEmail;
    private javax.swing.JTextField txtSocioId;
    private javax.swing.JTextField txtSocioNombre;
    // End of variables declaration//GEN-END:initComponents
}
