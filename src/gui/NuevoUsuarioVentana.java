package gui;

import java.awt.BorderLayout;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class NuevoUsuarioVentana extends JDialog{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JTextField zonaUsername;
	private JPasswordField zonaContraseña;
	private JPasswordField zonaRepetirContraseña;

	public NuevoUsuarioVentana(JFrame padre) {
		// TODO Auto-generated constructor stub
		super(padre, "TAMAGOCHI - NUEVO USUARIO", true);
		this.setSize(350, 400);
		this.setResizable(false);
		this.setLocationRelativeTo(null);
		this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		
		JPanel panelPrincipal = new JPanel(new BorderLayout());
	}

}
