package db;

import javax.swing.SwingUtilities;

public class MainJDBC {



	public static void main(String[] args) {
		// TODO Auto-generated method stub
		SwingUtilities.invokeLater(() -> {
        	GestorBD gestorPersonas = new GestorBD();
        	gestorPersonas.setVisible(true);
        });
	}

}
