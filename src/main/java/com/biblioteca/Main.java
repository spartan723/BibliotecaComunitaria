package com.biblioteca;

import com.biblioteca.gui.BibliotecaGui;
import com.biblioteca.ui.MenuApp;
import com.formdev.flatlaf.FlatDarkLaf;

public class Main {
    public static void main(String[] args) {
        // Habilitar consola si se pasa parámetro -c o --console
        if (args.length > 0 && (args[0].equalsIgnoreCase("--console") || args[0].equalsIgnoreCase("-c"))) {
            MenuApp.main(args);
        } else {
            // Iniciar interfaz gráfica con look and feel FlatLaf Dark
            try {
                FlatDarkLaf.setup();
                java.awt.EventQueue.invokeLater(() -> {
                    new BibliotecaGui().setVisible(true);
                });
            } catch (Exception e) {
                System.err.println("[Error] No se pudo cargar el Look and Feel moderno. Iniciando consola de respaldo...");
                MenuApp.main(args);
            }
        }
    }
}
