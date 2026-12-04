package com.poo.parcialfinal.app;

import com.poo.parcialfinal.model.Avion;
import com.poo.parcialfinal.model.Vuelo;
import com.poo.parcialfinal.view.VentanaReservaVuelo;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada principal de la aplicación de Reserva de Vuelo (Parcial Final POO).
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Usa el Look & Feel predeterminado de Swing si el del sistema no está disponible.
            }

            Avion avionPrivado = new Avion("Gulfstream G280", "HK-2026");
            Vuelo vueloPrivado = new Vuelo(
                    "PV-2026",
                    "Bogotá (BOG)",
                    "Buenos Aires (EZE)",
                    "08:30",
                    "14:45",
                    avionPrivado
            );

            VentanaReservaVuelo ventana = new VentanaReservaVuelo(vueloPrivado);
            ventana.setVisible(true);
        });
    }
}
