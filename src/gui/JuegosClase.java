package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import db.GestorBD;
import domain.BotonRedondo;
import domain.EstadoMascota;
import domain.Juego1;
import domain.Juego2;
import domain.Juego3;
import domain.Juego4;
import domain.Juego5;
import domain.Juego6;

// Mi pantalla del menú principal con la selección de los 4 minijuegos
public class JuegosClase extends JFrame {

	private static final long serialVersionUID = 1L;
	
	// Gestor para consultar y guardar los logros en la base de datos.
	private GestorBD gestorBD = new GestorBD();

	// Lista donde guardaremos los logros que se acaban de conseguir.
	private List<String> logrosNuevos = new ArrayList<>();

	// Variable para guardar el color de la mascota que nos llega desde Inicio o Percha
	private Color colorMascota;
	
	private int idUsuario;
	
	// Constructor 1: utiliza el color actual de la mascota
	public JuegosClase() {
	    this(null, EstadoMascota.getColor(), -1);
	}

	// Constructor 2: recibe solo el color
	public JuegosClase(Color colorMascota) {
	    this(null, colorMascota, -1);
	}

	// Constructor 3: Recibe el JFrame padre (Inicio) y el color seleccionado para la mascota
	public JuegosClase(JFrame padre, Color colorMascota, int idUsuario) {

	    this.idUsuario = idUsuario;

	    if (colorMascota != null) {
	        this.colorMascota = colorMascota;
	    } else {
	        this.colorMascota = new Color(255, 193, 7);
	    }

	    EstadoMascota.setColor(this.colorMascota);

		// Mismo menú superior que en Comida y Percha (añadido antes de setSize)
		this.setJMenuBar(new MenuJuego(
				e -> irAInicio(),
				e -> cerrarJuego(),
				e -> cambiarUsuario()));

		this.setTitle("TAMAGOCHI - Juegos");
		this.setSize(430, 550);
		this.setResizable(false);
		this.setLocationRelativeTo(padre);
		this.setDefaultCloseOperation(EXIT_ON_CLOSE);

		// Panel contenedor principal de la interfaz
		JPanel panelPrincipal = new JPanel(new BorderLayout(10, 15));
		panelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 15, 20, 15));

		// --- PANEL SUPERIOR (TÍTULO CENTRADO) ---
		JLabel lblTitulo = new JLabel("SALA DE JUEGOS", SwingConstants.CENTER);
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
		lblTitulo.setForeground(new Color(63, 143, 208));
		panelPrincipal.add(lblTitulo, BorderLayout.NORTH);

		// --- PANEL DE BOTONES DE LOS MINIJUEGOS ---
		JPanel panelJuegos = new JPanel(new GridLayout(7, 1, 10, 12));
		panelJuegos.setBorder(BorderFactory.createTitledBorder("Selecciona un juego"));

		BotonRedondo btnJuego1 = new BotonRedondo("Flappy Bird", new Color(63, 143, 208), new Color(31, 92, 143));
		BotonRedondo btnJuego2 = new BotonRedondo("Monedas", new Color(76, 175, 80), new Color(46, 125, 50));
		BotonRedondo btnJuego3 = new BotonRedondo("Buscaminas", new Color(255, 193, 7), new Color(199, 145, 0));
		BotonRedondo btnJuego4 = new BotonRedondo("Tres en Raya", new Color(171, 71, 188), new Color(123, 31, 162));
		BotonRedondo btnJuego5 = new BotonRedondo("Memoria", new Color(239, 83, 80), new Color(183, 28, 28));
		BotonRedondo btnJuego6 = new BotonRedondo("Sudoku", new Color(0, 172, 193), new Color(0, 121, 145));
		BotonRedondo btnJuego7 = new BotonRedondo("Colores", new Color(255, 152, 0), new Color(200, 110, 0));
 

		// --- EVENTO JUEGO 1: Flappy Bird ---
		btnJuego1.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				Juego1 dialog = new Juego1(JuegosClase.this, colorMascota, idUsuario);
				dialog.setVisible(true);
				
				// Al cerrar el juego, comprobamos si hay logros nuevos.
			    comprobarLogrosNuevos();
			}
		});

		// --- EVENTO JUEGO 2: Monedas ---
		btnJuego2.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				Juego2 dialog = new Juego2(JuegosClase.this, colorMascota, idUsuario);
				dialog.setVisible(true);
				
				// Al cerrar el juego, comprobamos si hay logros nuevos.
			    comprobarLogrosNuevos();
			}
		});

		// --- EVENTO JUEGO 3: Buscaminas ---
		btnJuego3.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				Juego3 dialog = new Juego3(JuegosClase.this, colorMascota, idUsuario);
				dialog.setVisible(true);
				
				// Al cerrar el juego, comprobamos si hay logros nuevos.
			    comprobarLogrosNuevos();
			}
		});

		// --- EVENTO JUEGO 4: 3 en Raya ---
		btnJuego4.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				Juego4 dialog = new Juego4(JuegosClase.this, colorMascota, idUsuario);
				dialog.setVisible(true);
				
				// Al cerrar el juego, comprobamos si hay logros nuevos.
			    comprobarLogrosNuevos();
			}
		});
		
		// --- EVENTO JUEGO 5: Colores ---
		btnJuego7.addActionListener(e -> {
			Juego5 dialog = new Juego5(JuegosClase.this, colorMascota, idUsuario);
			dialog.setVisible(true);
			
			// Al cerrar el juego, comprobamos si hay logros nuevos.
		    comprobarLogrosNuevos();
		});
		
		// --- EVENTO JUEGO 6: Memoria ---
		btnJuego5.addActionListener(new ActionListener() {
		    @Override
		    public void actionPerformed(ActionEvent e) {
		        Juego6 dialog = new Juego6(JuegosClase.this, colorMascota, idUsuario);
		        dialog.setVisible(true);
		        
		     // Al cerrar el juego, comprobamos si hay logros nuevos.
		        comprobarLogrosNuevos();
		    }
		});


		panelJuegos.add(btnJuego1);
		panelJuegos.add(btnJuego2);
		panelJuegos.add(btnJuego3);
		panelJuegos.add(btnJuego4);
		panelJuegos.add(btnJuego5);
		panelJuegos.add(btnJuego6);
		panelJuegos.add(btnJuego7);

		panelPrincipal.add(panelJuegos, BorderLayout.CENTER);

		// Mascota con gorro en la parte inferior
		JLabel imagenMascota = new JLabel("", SwingConstants.CENTER);
		imagenMascota.setIcon(EstadoMascota.componerMascota(120, 100));
		panelPrincipal.add(imagenMascota, BorderLayout.SOUTH);

		this.add(panelPrincipal);
	}

	/** Vuelve a la pantalla principal manteniendo el color de la mascota. */
	private void irAInicio() {
		if (idUsuario != -1) {
	        GestorBD gestorBD = new GestorBD();
	        gestorBD.guardarMascota(idUsuario);
	    }
		
		new Inicio(this.idUsuario, this.colorMascota, this.logrosNuevos).setVisible(true); //mandandole los logros nuevos
		this.dispose();
	}

	/** Vuelve a la pantalla de login para cambiar de usuario. */
	private void cambiarUsuario() {
		GestorBD gestorBD = new GestorBD();
	    gestorBD.guardarMascota(idUsuario);
		
		new PrimeraVentana().setVisible(true);
		this.dispose();
	}

	/** Cierra el juego entero, pidiendo confirmación antes. */
	private void cerrarJuego() {
		int opcion = JOptionPane.showConfirmDialog(
				this,
				"¿Seguro que quieres cerrar el juego?",
				"Cerrar juego",
				JOptionPane.YES_NO_OPTION,
				JOptionPane.QUESTION_MESSAGE);

		if (opcion == JOptionPane.YES_OPTION) {
			GestorBD gestorBD = new GestorBD();
            gestorBD.guardarMascota(idUsuario);
			System.exit(0);
		}
	}
	
	// Comprueba si el usuario ha conseguido algún logro nuevo.
	private void comprobarLogrosNuevos() {

	    // Si no hay un usuario conectado, no hacemos nada.
	    if (idUsuario == -1) {
	        return;
	    }

	    // Comprueba los puntos y registra los logros nuevos en la base de datos.
	    List<String> nuevos = gestorBD.registrarLogrosNuevos(idUsuario);

	    // Añade los logros conseguidos a nuestra lista.
	    logrosNuevos.addAll(nuevos);
	}
}