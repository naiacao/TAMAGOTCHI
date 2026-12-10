package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import db.GestorBD;
import domain.BotonRedondo;

public class NuevoUsuarioVentana extends JDialog{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JTextField zonaUsername;
	private JPasswordField zonaContraseña;
	private JPasswordField zonaRepetirContraseña;
	private GestorBD gestorBD = new GestorBD();

	public NuevoUsuarioVentana(JFrame padre) {
		// TODO Auto-generated constructor stub
		super(padre, "TAMAGOCHI - NUEVO USUARIO", true);
		this.setSize(350, 400);
		this.setResizable(false);
		this.setLocationRelativeTo(padre);
		this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		
		JPanel panelPrincipal = new JPanel(new BorderLayout());
		
		// Zonas de texto
		JPanel panelCampos  = new JPanel (new GridLayout(6, 1, 0, 5));
		panelCampos.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));
		
		zonaUsername = new JTextField();
		zonaContraseña = new JPasswordField();
		zonaRepetirContraseña = new JPasswordField();
		
		panelCampos.add(new JLabel("username"));
		panelCampos.add(zonaUsername);
		panelCampos.add(new JLabel("password"));
		panelCampos.add(zonaContraseña);
		panelCampos.add(new JLabel("repite la password"));
		panelCampos.add(zonaRepetirContraseña);
		
		//Botones
		JPanel panelBotones = new JPanel(new GridLayout(1,2,7,0));
		panelBotones.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
		panelBotones.setPreferredSize(new Dimension(0, 75));
		
		BotonRedondo botonCrear = new BotonRedondo("CREAR", new Color(173, 216, 230), new Color(135, 185, 210));
		BotonRedondo botonCancelar = new BotonRedondo("CANCELAR", new Color(255, 192, 203), new Color(230, 150, 170));
		panelBotones.add(botonCrear);
		panelBotones.add(botonCancelar);

		botonCrear.addActionListener(e -> crearUsuario());
		botonCancelar.addActionListener(e -> this.dispose());
		KeyAdapter intro = new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					crearUsuario();
				}
			}
		};

		zonaUsername.addKeyListener(intro);
		zonaContraseña.addKeyListener(intro);
		zonaRepetirContraseña.addKeyListener(intro);
		panelPrincipal.add(panelCampos, BorderLayout.CENTER);
		panelPrincipal.add(panelBotones, BorderLayout.SOUTH);
		this.add(panelPrincipal);
	}

	//el .trim es para eliminar los espacios vacios al principio de una cadena de texto
	private void crearUsuario() {
		// TODO Auto-generated method stub
		String usuario = zonaUsername.getText().trim();
		String pass = new String(zonaContraseña.getPassword()).trim();
		String repetir = new String(zonaRepetirContraseña.getPassword()).trim();

		if (usuario.isEmpty() || pass.isEmpty() || repetir.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Rellena todos los campos", "Faltan datos",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (!pass.equals(repetir)) {
			JOptionPane.showMessageDialog(this, "Las contraseñas no coinciden", "Error",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		
		//Registrar el usuario y crear su mascota.
		//Con esto, cuando alguien pulse CREAR, se comprueba que los campos esten rellenos y que las contraseñas coincidan
	    boolean creado = gestorBD.registrarUsuario(usuario, pass);
	    
	    if (creado) {
	        JOptionPane.showMessageDialog(this,
	                "Usuario " + usuario + " creado correctamente",
	                "Listo", JOptionPane.INFORMATION_MESSAGE);

	        this.dispose();

	    } else {
	        JOptionPane.showMessageDialog(this,
	                "Ese nombre de usuario ya existe o ha ocurrido un error",
	                "No se pudo crear el usuario", JOptionPane.WARNING_MESSAGE);
	    }
		
	}

}
