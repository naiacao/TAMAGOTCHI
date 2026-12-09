package main;

import javax.swing.SwingUtilities;

import db.GestorBD;
import gui.PrimeraVentana;

public class Main {

    public static void main(String[] args) {
    	
    	GestorBD gestorBD = new GestorBD();

        // Creamos las tablas antes de iniciar el juego.
        gestorBD.crearTablas();
        
        
        SwingUtilities.invokeLater(() -> {
            new PrimeraVentana().setVisible(true);
        });
    }
}