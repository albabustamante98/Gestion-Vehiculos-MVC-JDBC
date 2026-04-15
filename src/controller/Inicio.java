package controller;

import model.configuration.MiConfiguracion;
import view.VehiculoConsoleUI;
import view.VehiculoDesktopUI;

public class Inicio {
    public static void main(String[] args) {
        // Leemos del archivo de configuración qué interfaz usar
        String interfaz = MiConfiguracion.getUi();

        if (interfaz != null && interfaz.equalsIgnoreCase("desktop")) {
            // Arrancamos la de ventanitas
            VehiculoDesktopUI vistaGrafica = new VehiculoDesktopUI();
            vistaGrafica.setVisible(true);
        } else {
            // Por defecto, si no pone nada o pone console, vamos a la consola
            VehiculoConsoleUI vistaConsola = new VehiculoConsoleUI();
            vistaConsola.iniciar();
        }
    }
}