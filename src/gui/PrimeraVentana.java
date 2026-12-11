package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.GridBagLayout;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import db.GestorBD;
import domain.BotonRedondo;


public class PrimeraVentana extends JFrame {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private GestorBD gestorBD = new GestorBD();
	
	
	public PrimeraVentana () {
		// TODO Auto-generated constructor stub
		
		//Las tablas se crean cuando se inicie la ventana
		this.setTitle("TAMAGOCHI - LogIn");
		this.setSize(430, 550);
		this.setResizable(false);
		this.setLocationRelativeTo(null);
		this.setDefaultCloseOperation(EXIT_ON_CLOSE);
		
		//Creación de los paneles
		JPanel panelPrincipal = new JPanel(new BorderLayout());
		JPanel panelCentro = new JPanel (new GridLayout(2, 1, 0, 10));
		JPanel panelBotones = new JPanel (new GridLayout(1, 3, 7, 0));
		panelBotones.setPreferredSize(new java.awt.Dimension(0, 75));
		panelBotones.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
		JPanel panelTitulo = new JPanel();
		JPanel panelInfo = new JPanel(new GridLayout(2, 1));
		
		panelTitulo.setBorder(BorderFactory.createTitledBorder("Login"));
		panelInfo.setBorder(BorderFactory.createTitledBorder(""));
		
		//AÑADIR LA FOTO
		JLabel labelTitulo = new JLabel("");
		ImageIcon icono = new ImageIcon("resources/images/fotos/logotipo.png");
		Image imagen = icono.getImage().getScaledInstance(390, 160, Image.SCALE_SMOOTH); //Para poder darle el tamaño adecuado
		labelTitulo.setIcon(new ImageIcon(imagen));
		panelTitulo.add(labelTitulo);
		
		//CREACIÓN PANELES INFO
		JPanel panelUsername = new JPanel(new BorderLayout()); //LA ZONA PARA LO DE USERNAME
		JPanel panelContraseña = new JPanel(new BorderLayout());  //LA ZONA PARA LO DE LA CONTRASEÑA
		JPanel panelPequeñoContraseña = new JPanel (new GridBagLayout());
		
		
		// PANEL USERNAME (igual que el de contraseña) 
		JPanel panelPequeñoUsername = new JPanel(new GridBagLayout());
		panelUsername.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15)); //Borde con la ventana
		
		//EL TEXTFIELD PARA METER EL USERNAME
		JTextField zonaUsername = new JTextField(); // campo de texto normal (no oculta caracteres)
		zonaUsername.setPreferredSize(new java.awt.Dimension(0, 20));
		zonaUsername.setFont(new Font("Arial", Font.PLAIN, 14));
		zonaUsername.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(135, 185, 210), 1),BorderFactory.createEmptyBorder(0, 8, 0, 8)));
		
		//EL TITULITO DE USERNAME
		JLabel tituloUsername = new JLabel("username");
		tituloUsername.setFont(new Font("Arial", Font.BOLD, 13));
		tituloUsername.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
		
		JPanel panelCampoUsername = new JPanel(new BorderLayout());
		panelCampoUsername.add(tituloUsername, BorderLayout.NORTH);
		panelCampoUsername.add(zonaUsername, BorderLayout.CENTER);

		
		//CREAR LA ZONA DE CONTRASEÑA
		JPasswordField zonaContraseña = new JPasswordField(); //MIRAR COMO PONER UN LIMITE DE CARACTERES!!
		panelContraseña.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15)); //Borde con la ventana
		zonaContraseña.setPreferredSize(new java.awt.Dimension(0, 20)); //Para que la zona de contraseña no nos quede tan alta
		zonaContraseña.setFont(new Font("Arial", Font.PLAIN, 14));      // letra algo mayor
		zonaContraseña.setBorder(BorderFactory.createCompoundBorder(    // borde fino + aire interior
				BorderFactory.createLineBorder(new Color(135, 185, 210), 1),
				BorderFactory.createEmptyBorder(0, 8, 0, 8)));
		
		//RESTO DE COSAS DE LA CONTRASEÑA
		JLabel titulo = new JLabel("password"); //El titulito de password
		titulo.setFont(new Font("Arial", Font.BOLD, 13));                 // NUEVO
		titulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0)); 
		
		JPanel panelCampo = new JPanel(new BorderLayout());
		panelCampo.add(titulo, BorderLayout.NORTH);            
		panelCampo.add(zonaContraseña, BorderLayout.CENTER);   
		
		//Para regular bien el tamaño de la zona de contraseña (IA Claude);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		panelPequeñoContraseña.add(panelCampo, gbc);

		panelContraseña.add(panelPequeñoContraseña, BorderLayout.CENTER);
		
		//Para regular bien el tamaño de la zona de username;
		GridBagConstraints gbcU = new GridBagConstraints();
		gbcU.fill = GridBagConstraints.HORIZONTAL;
		gbcU.weightx = 1.0;
		panelPequeñoUsername.add(panelCampoUsername, gbcU);

		panelUsername.add(panelPequeñoUsername, BorderLayout.CENTER);
		
		//FOTO DE LA IZQUIERDA USERNAME
		JLabel fotoUsername = new JLabel();
		fotoUsername.setIcon(new ImageIcon(
		        new ImageIcon("resources/images/fotos/usuario.png").getImage().getScaledInstance(45, 45, Image.SCALE_SMOOTH)));
		panelUsername.add(fotoUsername, BorderLayout.WEST);
		fotoUsername.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15));
		
		//LA FOTO DE LA IZQUIERDA
		JLabel foto = new JLabel();
		foto.setIcon(new ImageIcon(
		        new ImageIcon("resources/images/fotos/candado.png").getImage().getScaledInstance(45, 45, Image.SCALE_SMOOTH)));
		panelContraseña.add(foto, BorderLayout.WEST);
		foto.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15)); //Borde entre foto y password
		
		panelInfo.add(panelUsername);
		panelInfo.add(panelContraseña);
		
		
		//Creamos los botones
		BotonRedondo botonSalir = new BotonRedondo("SALIR", new Color(255, 192, 203), new Color(230, 150, 170) );
		botonSalir.setToolTipText("SALIR");
		BotonRedondo botonContinuar = new BotonRedondo("CONTINUAR", new Color(173, 216, 230), new Color(135, 185, 210));
		botonContinuar.setToolTipText("CONTINUAR");
		BotonRedondo botonNuevo = new BotonRedondo("NUEVO USUARIO", new Color(200, 230, 200), new Color(150, 200, 150));
		botonNuevo.setToolTipText("NUEVO USUARIO");
		
		panelBotones.add(botonContinuar);
		panelBotones.add(botonNuevo);
		panelBotones.add(botonSalir);
		
		//A los botones meterles los listeners
		ActionListener listenerSalir = new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent e) {
				// TODO Auto-generated method stub
				cerrarJuego();
			}
		};
		botonSalir.addActionListener(listenerSalir);
		
		ActionListener listenerContinuar = new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent e) {
				// TODO Auto-generated method stub
				String usuario = zonaUsername.getText().trim();
				String pass = new String(zonaContraseña.getPassword()).trim();
				if (usuario.isEmpty()|| pass.isEmpty()) {
					JOptionPane.showMessageDialog(PrimeraVentana.this, "Rellena el usuario y la contraseña para continuar", "Faltan datos", JOptionPane.WARNING_MESSAGE);
					return;
				}
				
				int idUsuario = gestorBD.validarUsuario(usuario, pass);

				if (idUsuario == -1) {
				    JOptionPane.showMessageDialog(PrimeraVentana.this,
				            "El usuario o la contraseña son incorrectos",
				            "Error de inicio de sesión",
				            JOptionPane.ERROR_MESSAGE);
				    return;
				}

				// Recuperamos los datos de su mascota.
				gestorBD.cargarMascota(idUsuario);

				// Abrimos el juego con el usuario identificado.
				new Inicio(idUsuario).setVisible(true);
				PrimeraVentana.this.dispose();
			}
		};
			
		botonContinuar.addActionListener(listenerContinuar);
		KeyAdapter intro = new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					botonContinuar.doClick();
				}
			}
		};

		zonaUsername.addKeyListener(intro);
		zonaContraseña.addKeyListener(intro);
		botonNuevo.addActionListener(e -> new NuevoUsuarioVentana(PrimeraVentana.this).setVisible(true));
		
		//Añadir todos los paneles
		
		panelCentro.add(panelTitulo);
		panelCentro.add(panelInfo);
		panelPrincipal.add(panelCentro, BorderLayout.CENTER);
		panelPrincipal.add(panelBotones, BorderLayout.SOUTH);
		this.add(panelPrincipal);
		
	}
	  private void cerrarJuego() {
	        int opcion = JOptionPane.showConfirmDialog(
	                this,
	                "¿Seguro que quieres cerrar el juego?",
	                "Cerrar juego",
	                JOptionPane.YES_NO_OPTION,
	                JOptionPane.QUESTION_MESSAGE);

	        if (opcion == JOptionPane.YES_OPTION) {
	            System.exit(0);         //ESTO SIRVE PARA CERRAR TODO EL PROCESO DEL JUEGO, CON EL DISPOSE NO NOS CERRARÍA EL JUEGO
	        }
	    }

}
