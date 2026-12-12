package domain;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.Timer;

import db.GestorBD;

//juego de memoria

public class Juego6  extends JDialog{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private GestorBD gestorBD;
	private Color colorMascota;
	private int idUsuario;
	private String temaSeleccionado = "Comida";
	private int segundos = 0;
	private int puntuacionTotal = 0;
	private Timer cronometro;
	private JLabel lblTiempo;
	private JLabel lblPuntos;
	private JPanel panelTablero;
	private List<Carta> cartasTablero = new ArrayList<>();
	private JButton[] botonesCartas = new JButton[12];
	private int primeraSeleccionada = -1;
	private int segundaSeleccionada = -1;
	private boolean bloqueado = false;
	private Random random = new Random();
	
	
	public Juego6(JFrame padre, Color colorMascota, int idUsuario) {
		// TODO Auto-generated constructor stub
		super(padre, "Juego 6 - Memoria", true);
		this.colorMascota = colorMascota;
	    this.idUsuario = idUsuario;
	    this.setSize(380, 480);
		this.setResizable(false);
		this.setLocationRelativeTo(padre);
		this.setLayout(new BorderLayout());
		this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		this.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				if (cronometro != null) {
					cronometro.stop();
				}
			}
		});
	    this.gestorBD = new GestorBD();
		this.gestorBD.crearTablas();
		
		elegirTemaInicial(padre);
		crearBarraSuperior();
		crearPanelCentral();
		cargarPartida();
		iniciarCronometro();
	}
	

	//tres opciones para elegir el tema del juego
	private void elegirTemaInicial(JFrame padre) {
		// TODO Auto-generated method stub
		JDialog dialogo = new JDialog(padre, "Elige un tema", true);
		dialogo.setSize(280, 210);
		dialogo.setResizable(false);
		dialogo.setLocationRelativeTo(padre);
		dialogo.setLayout(new BorderLayout(10, 10));
		
		JLabel lblTit = new JLabel("Selecciona el tema del juego: ", JLabel.CENTER);
		lblTit.setFont(new Font("Arial", Font.BOLD, 13));
		lblTit.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
		
		JPanel opciones = new JPanel(new GridLayout(3, 1, 5, 5));
		opciones.setBorder(BorderFactory.createEmptyBorder(5, 30, 5, 30));

		JRadioButton rbComida = new JRadioButton("Comida", true);
		JRadioButton rbGorros = new JRadioButton("Gorros");
		JRadioButton rbMascotas = new JRadioButton("Mascotas");
		
		ButtonGroup grupo = new ButtonGroup();
		grupo.add(rbComida);
		grupo.add(rbGorros);
		grupo.add(rbMascotas);

		opciones.add(rbComida);
		opciones.add(rbGorros);
		opciones.add(rbMascotas);
		
		
		// Boton Aceptar
				JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.CENTER));
				JButton btnAceptar = new JButton("Aceptar");
				btnAceptar.setFocusable(false);
				btnAceptar.addActionListener(e -> {
					if (rbComida.isSelected()) {
						temaSeleccionado = "Comida";
					} else if (rbGorros.isSelected()) {
						temaSeleccionado = "Gorros";
					} else {
						temaSeleccionado = "Mascotas";
					}
					dialogo.dispose();
				});
				panelBoton.add(btnAceptar);

				dialogo.add(lblTit, BorderLayout.NORTH);
				dialogo.add(opciones, BorderLayout.CENTER);
				dialogo.add(panelBoton, BorderLayout.SOUTH);
				dialogo.setVisible(true);
		
		
	}
	



	private void iniciarCronometro() {
		// TODO Auto-generated method stub
		segundos = 0;
		lblTiempo.setText("Tiempo: 00:00");

		if (cronometro != null) {
			cronometro.stop();
		}

		cronometro = new Timer(1000, e -> {
			segundos++;
			int min = segundos / 60;
			int seg = segundos % 60;
			lblTiempo.setText(String.format("Tiempo: %02d:%02d", min, seg)); //el formato del tiempo esta hecho con gemini
		});
		cronometro.start();
	}


	private void crearPanelCentral() {
		// TODO Auto-generated method stub
		panelTablero = new JPanel(new GridLayout(4, 3, 8, 8));
		panelTablero.setBackground(Color.white);
		panelTablero.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
		this.add(panelTablero, BorderLayout.CENTER);
	}


	private void crearBarraSuperior() {
		// TODO Auto-generated method stub
		
		String rutaBanner = null;
		if(temaSeleccionado.equals("Comida")) {
			rutaBanner = "resources/images/fondos/bannerComida.jpeg";
		} else if (temaSeleccionado.equals("Gorros")) {
			rutaBanner = "resources/images/fondos/bannerGorros.jpeg";
		} else if(temaSeleccionado.equals("Mascotas")) {
			rutaBanner = "resources/images/fondos/bannerMascotas.jpeg";
		}
		Image bannerFondo = new ImageIcon(rutaBanner).getImage();
		
		//poner la imagen de fondo esta hecho con ia
		JPanel panelArriba = new JPanel(new BorderLayout()) {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				if (bannerFondo != null) {
					g.drawImage(bannerFondo, 0, 0, getWidth(), getHeight(), this);
				}
			}
		};
		
		
		panelArriba.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 8));
		
		//parte derecha
		JPanel panelDerecha = new JPanel(new GridLayout(1,3,4,0));
		panelDerecha.setOpaque(false);
		
		//crear boton reiniciar
		JButton btnReiniciar = new JButton("↻");
		btnReiniciar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnReiniciar.setToolTipText("Reiniciar Juego");
		btnReiniciar.addActionListener(e -> reiniciarPartida());
				
		//crear boton salir
		JButton btnSalir = new JButton("X");
		btnSalir.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnSalir.setToolTipText("Volver a los juegos");
		btnSalir.addActionListener(e -> {
			if(cronometro != null) {
				cronometro.stop();
			}
			dispose();
		});
		
		//crear boton ayuda
		JButton btnAyuda = new JButton("?");
		btnAyuda.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnAyuda.setToolTipText("Como se juega");
		btnAyuda.addActionListener(e -> mostrarAyuda());
		
		panelDerecha.add(btnReiniciar);
		panelDerecha.add(btnAyuda);
		panelDerecha.add(btnSalir);
		
		
		//parte izquierda
		JPanel panelIzquierda = new JPanel(new FlowLayout(FlowLayout.LEFT));
		panelIzquierda.setOpaque(false);
		
		lblTiempo = new JLabel("Tiempo : 00:00");
		lblTiempo.setOpaque(true);
		lblTiempo.setBackground(btnReiniciar.getBackground());
		lblTiempo.setBorder(btnReiniciar.getBorder());
		lblTiempo.setForeground(Color.black);
		lblTiempo.setFont(new Font("Arial", Font.BOLD, 14));
		
		lblPuntos = new JLabel("Pts: 0");
		lblPuntos.setOpaque(true);
		lblPuntos.setBackground(btnReiniciar.getBackground());
		lblPuntos.setBorder(btnReiniciar.getBorder());
		lblPuntos.setForeground(Color.black);
		lblPuntos.setFont(new Font("Arial", Font.BOLD, 14));

		panelIzquierda.add(lblTiempo);
		panelIzquierda.add(lblPuntos);
		

		panelArriba.add(panelIzquierda, BorderLayout.CENTER);
		panelArriba.add(panelDerecha, BorderLayout.EAST);
		this.add(panelArriba, BorderLayout.NORTH);
		
	}

	private void mostrarAyuda() {
		// TODO Auto-generated method stub
		boolean estabaCorriendo = (cronometro != null && cronometro.isRunning());
		if (estabaCorriendo) {
			cronometro.stop();
		}
		// TEXTO GENERADO CON IA GENERATIVA (GEMINI, LE HE PEDIDO QUE ME ESRCIBA UN TEXTITO)
		String texto = "OBJETIVO\n"
				+ "Encuentra todas las parejas de cartas iguales en el menor tiempo posible.\n\n"
				+ "CÓMO SE JUEGA\n"
				+ "• Haz clic en una carta para darle la vuelta.\n"
				+ "• Haz clic en una segunda carta para buscar su pareja.\n"
				+ "• Si coinciden, se quedan descubiertas; si no, se vuelven a tapar.\n\n"
				+ "BOTONES\n"
				+ "• ↻: empieza una partida nueva.\n"
				+ "• ?: muestra esta ayuda.\n"
				+ "• X: cierra el juego.\n\n"
				+ "PUNTUACIÓN\n"
				+ "Cuanto menos tiempo tardes en completar el tablero, más puntos ganas.\n"
				+ "Al terminar, tu mascota gana felicidad (15 puntos) y gasta energía.\n\n"
				+ "Si tu mascota no tiene energía o tiene demasiada hambre,\n"
				+ "no podrá volver a jugar.";
		JOptionPane.showMessageDialog(this, texto, "Cómo jugar", JOptionPane.INFORMATION_MESSAGE);

		if (estabaCorriendo) {
			cronometro.start();
		}
	}

	private void reiniciarPartida() {
		// TODO Auto-generated method stub
		if (EstadoMascota.getEnergia() <= 0 || EstadoMascota.getHambre() <= 0) {
			JOptionPane.showMessageDialog(
					this,
					"Tu mascota no puede seguir jugando: necesita comer o descansar.",
					"Sin fuerzas", JOptionPane.WARNING_MESSAGE);
			if (cronometro != null) {
				cronometro.stop();
			}
			dispose();
			return;
		}
		cargarPartida();
		iniciarCronometro();
	}
	
	private void cargarPartida() {
		// TODO Auto-generated method stub
		//elegir 6 cartas aleatorias de la bd, hacer parejas, crear tablero
		panelTablero.removeAll();
		cartasTablero.clear();
		primeraSeleccionada = -1;
		segundaSeleccionada = -1;
		bloqueado = false;
		
		List<String[]> todasCartasMismoTema = gestorBD.obtenerCartasPorTema(temaSeleccionado);
		
		//para coger cartas desordenadas lo hago en un metodo recursivo para precticar recursividad
		barajarRecursivo(todasCartasMismoTema, todasCartasMismoTema.size() - 1);
		int numParejas = Math.min(6, todasCartasMismoTema.size());
		
		//duplicar las 6 cartas elegidas
		for (int i = 0; i < numParejas; i++) {
			String[] datos = todasCartasMismoTema.get(i);
			cartasTablero.add(new Carta(datos[0], temaSeleccionado, datos[1]));
			cartasTablero.add(new Carta(datos[0], temaSeleccionado, datos[1]));
		}
		
		//desordenar las cartas
		barajarRecursivo(cartasTablero, cartasTablero.size() - 1);
		
		for (int i = 0; i < cartasTablero.size(); i++) {
			final int indice = i;
			JButton btn = new JButton("?");
			btn.setFont(new Font("Arial", Font.BOLD, 22));
			btn.setBackground(colorMascota);
			btn.setForeground(Color.WHITE);
			btn.setFocusable(false);
			btn.setMargin(new Insets(2, 2, 2, 2));
			btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
			btn.addActionListener(e -> alPulsarCarta(indice));

			botonesCartas[i] = btn;
			panelTablero.add(btn);
		}

		panelTablero.revalidate();
		panelTablero.repaint();
		
	}
	
	private <T> void barajarRecursivo(List<T> lista, int i) {
		// TODO Auto-generated method stub
		//caso base: no quedan elementos anteriores con los que intercambiar
		if (i <= 0) {
			return;
		}
		int j = random.nextInt(i + 1);
		T temp = lista.get(i);
		lista.set(i, lista.get(j));
		lista.set(j, temp);

		barajarRecursivo(lista, i - 1);
	}


	private void alPulsarCarta(int indice) {
		// TODO Auto-generated method stub
		Carta carta = cartasTablero.get(indice);
		if (bloqueado || carta.isDescubierta() || carta.isEmparejada()) {
			return;
		}

		mostrarCarta(indice);

		if (primeraSeleccionada == -1) {
			primeraSeleccionada = indice;
		} else {
			segundaSeleccionada = indice;
			bloqueado = true;
			comprobarPareja();
		}
	}
	
	private void mostrarCarta(int indice) {
		// TODO Auto-generated method stub
		Carta carta = cartasTablero.get(indice);
		carta.setDescubierta(true);
		
		ImageIcon icono = new ImageIcon(carta.getRutaImagen());
		Image bien = icono.getImage().getScaledInstance(65, 65, Image.SCALE_SMOOTH); //esta linea esta hecha con GEMINI, para que tenga las medidas correctas
		
		JButton btn = botonesCartas[indice];
		btn.setBackground(Color.white);
		btn.setText("");
		btn.setIcon(new ImageIcon(bien));
		
		
		
	}


	private void comprobarPareja() {
		// TODO Auto-generated method stub
		//comprobar si las dos cartas son iguales
		Carta c1 = cartasTablero.get(primeraSeleccionada);
		Carta c2 = cartasTablero.get(segundaSeleccionada);
		
		if(c1.getNombre().equals(c2.getNombre())) {
			c1.setEmparejada(true);
			c2.setEmparejada(true);
			botonesCartas[primeraSeleccionada].setBackground(new Color(220, 245, 220));
			botonesCartas[segundaSeleccionada].setBackground(new Color(220, 245, 220));
			
			primeraSeleccionada = -1;
			segundaSeleccionada = -1;
			bloqueado = false;
			if(todasEmparejadasRecursivo(0)) {
				finalizarPartida();
			}
		} else {
			botonesCartas[primeraSeleccionada].setBackground(new Color(255, 210, 210));
			botonesCartas[segundaSeleccionada].setBackground(new Color(255, 210, 210));
			Timer espera = new Timer(700, e -> {
				ocultarCarta(primeraSeleccionada);
				ocultarCarta(segundaSeleccionada);
				primeraSeleccionada = -1;
				segundaSeleccionada = -1;
				bloqueado = false;
			});
			espera.setRepeats(false);
			espera.start();
		}
				
		
	}
	
	private void ocultarCarta(int indice) {
		// TODO Auto-generated method stub
		//darle la vuelta a al carta (ocultarla)
		Carta carta = cartasTablero.get(indice);
		carta.setDescubierta(false);
		JButton btn = botonesCartas[indice];
		btn.setIcon(null);
		btn.setText("?");
		btn.setBackground(colorMascota);
		btn.setForeground(Color.white);
		
	}


	private boolean todasEmparejadasRecursivo(int indice) {
		// TODO Auto-generated method stub
		//caso base
		if(indice >= cartasTablero.size()) {
			return true;
		}
		if(!cartasTablero.get(indice).isEmparejada()) {
			return false;
		}
		return todasEmparejadasRecursivo(indice + 1);
		
	}
	
	private void guardarPuntuacion(int puntos) {
	    if (idUsuario != -1) {
	        gestorBD.guardarPuntuacion(idUsuario, "Juego 6", puntos);
	    }
	}

	private void finalizarPartida() {
		// TODO Auto-generated method stub
		//tiempo, puntos, felicidad
		if (cronometro != null) {
			cronometro.stop();
		}

		int puntosPartida = Math.max(3, 25 - (segundos / 2));
		puntuacionTotal += puntosPartida;
		lblPuntos.setText("Pts: " + puntuacionTotal);
		
		//Guardamos la puntuacion en la base de datos
		guardarPuntuacion(puntosPartida);

		EstadoMascota.sumarFelicidadGastandoEnergia(15);

		JOptionPane.showMessageDialog(
				this, "¡Has completado el tablero en " + segundos + " segundos! \nPuntos ganados: +" + puntosPartida, "¡Victoria!", JOptionPane.INFORMATION_MESSAGE);
	}


	
	

}
