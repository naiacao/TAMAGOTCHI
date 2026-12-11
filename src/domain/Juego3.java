package domain;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import db.GestorBD;

//Juego 3: Buscaminas -> Basado en el tutorial de YouTube "Minesweeper in Java" (Kenny Yip Coding)

//Adaptado al proyecto: ventana JDialog en vez de JFrame, integración con la mascota (EstadoMascota) 
//y guardado de puntuaciones en la base de datos. Partes del código corregidas y completadas con apoyo de ChatGPT
public class Juego3 extends JDialog {
	private static final long serialVersionUID = 1L;

	//para la base de datos: guardar puntos del usuario
	private int idUsuario;
	private GestorBD gestorBD = new GestorBD();

	//constantes del juego
	private static final int FILAS = 10;
	private static final int COLUMNAS = 10;
	private static final int NUM_MINAS = 10;

	//componentes
	private JLabel lblMensaje;
	private JPanel panelTablero;
	private JButton btnReiniciar;
	private JButton btnSalir;
	private JButton btnAyuda;

	//casillas
	private Casilla[][] tablero = new Casilla[FILAS][COLUMNAS];

	//lista casillas con minas
	private ArrayList<Casilla> listaMinas = new ArrayList<Casilla>();

	//posiciones aleatorias
	private Random random = new Random();

	//variables de la partida
	private int casillasDescubiertas;
	private boolean terminado;

	//clase interna para cada casilla del tablero
	static class Casilla extends JButton {
		private static final long serialVersionUID = 1L;

		private int fila;
		private int columna;
		private boolean mina;
		private boolean descubierta;
		private boolean marcada;
		private int minasAlrededor;

		public Casilla(int fila, int columna) {
			this.fila = fila;
			this.columna = columna;
			this.mina = false;
			this.descubierta = false;
			this.marcada = false;
			this.minasAlrededor = 0;
		}

		public int getFila() { return fila; }
		public int getColumna() { return columna; }

		public boolean isMina() { return mina; }
		public void setMina(boolean mina) { this.mina = mina; }

		public boolean isDescubierta() { return descubierta; }
		public void setDescubierta(boolean descubierta) { this.descubierta = descubierta; }

		public boolean isMarcada() { return marcada; }
		public void setMarcada(boolean marcada) { this.marcada = marcada; }

		public int getMinasAlrededor() { return minasAlrededor; }
		public void setMinasAlrededor(int minasAlrededor) { this.minasAlrededor = minasAlrededor; }
	}

	//constructor
	public Juego3(JFrame padre, Color colorMascota, int idUsuario) {
		super(padre, "Juego 3 - Buscaminas", true);

		this.idUsuario = idUsuario;

		//ventana
		this.setResizable(false);
		this.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

		//panel principal
		JPanel principal = new JPanel(new BorderLayout(10, 10));
		principal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		principal.setBackground(new Color(245, 240, 255));

		//texto panel
		lblMensaje = new JLabel("", SwingConstants.CENTER);
		lblMensaje.setFont(new Font("Sans Serif", Font.BOLD, 16));
		principal.add(lblMensaje, BorderLayout.NORTH);

		//panel de casillas
		panelTablero = new JPanel(new GridLayout(FILAS, COLUMNAS, 2, 2));

		//crear las 100 casillas
		for (int fila = 0; fila < FILAS; fila++) {
			for (int columna = 0; columna < COLUMNAS; columna++) {

				Casilla casilla = new Casilla(fila, columna);
				tablero[fila][columna] = casilla;

				casilla.setFocusable(false);
				casilla.setMargin(new Insets(0, 0, 0, 0));
				casilla.setFont(new Font("Arial", Font.BOLD, 18));
				casilla.setBackground(new Color(210, 210, 210));

				//listener de clic izquierdo o clic derecho
				casilla.addMouseListener(new MouseAdapter() {
					@Override
					public void mousePressed(MouseEvent e) {
						if (terminado) {
							return;
						}

						Casilla pulsada = (Casilla) e.getSource();

						//clic izquierdo: descubrir casilla
						if (e.getButton() == MouseEvent.BUTTON1) {
							if (!pulsada.isDescubierta() && !pulsada.isMarcada()) {
								descubrirCasilla(pulsada.getFila(), pulsada.getColumna());
							}
						}

						//clic derecho: poner o quitar bandera
						if (e.getButton() == MouseEvent.BUTTON3) {
							ponerBandera(pulsada);
						}
					}
				});

				panelTablero.add(casilla);
			}
		}

		principal.add(panelTablero, BorderLayout.CENTER);

		//panel inferior botones
		JPanel panelBotones = new JPanel(new GridLayout(1, 3, 10, 0));
		panelBotones.setOpaque(false);

		btnAyuda = new JButton("?");
		btnReiniciar = new JButton("Jugar otra vez");
		btnSalir = new JButton("Salir");

		btnAyuda.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnReiniciar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnSalir.setCursor(new Cursor(Cursor.HAND_CURSOR));
		
		btnAyuda.setToolTipText("Como se juega");
		btnReiniciar.setToolTipText("Reiniciar juego");
		btnSalir.setToolTipText("Volver a los juegos");

		btnAyuda.addActionListener(e -> mostrarAyuda());
		btnReiniciar.addActionListener(e -> reiniciarJuego());
		btnSalir.addActionListener(e -> salir());

		panelBotones.add(btnAyuda);
		panelBotones.add(btnReiniciar);
		panelBotones.add(btnSalir);

		principal.add(panelBotones, BorderLayout.SOUTH);

		//añadir el panel a la ventana
		this.add(principal);
		this.setSize(520, 570);
		this.setLocationRelativeTo(padre);

		//si le da a la X igual que botón salir
		this.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				salir();
			}
		});

		//empezar una partida
		empezarPartida();
	}

	//constructores adicionales
	public Juego3(JFrame padre, Color colorMascota) {
		this(padre, colorMascota, -1);
	}

	public Juego3(JFrame padre) {
		this(padre, new Color(255, 193, 7), -1);
	}

	public Juego3() {
		this(null, new Color(255, 193, 7), -1);
	}

	//tablero para partida nueva
	private void empezarPartida() {
		casillasDescubiertas = 0;
		terminado = false;
		listaMinas.clear();

		//casillas vacías y activadas
		for (int fila = 0; fila < FILAS; fila++) {
			for (int columna = 0; columna < COLUMNAS; columna++) {
				Casilla casilla = tablero[fila][columna];
				casilla.setText("");
				casilla.setEnabled(true);
				casilla.setBackground(new Color(210, 210, 210));
				casilla.setForeground(Color.BLACK);
				casilla.setMina(false);
				casilla.setDescubierta(false);
				casilla.setMarcada(false);
				casilla.setMinasAlrededor(0);
			}
		}

		colocarMinas();
		contarMinasAlrededor();

		lblMensaje.setText("Buscaminas: hay " + NUM_MINAS + " minas. ¡Evítalas!");
		btnReiniciar.setEnabled(false);
	}

	//coloca las minas en casillas aleatorias
	private void colocarMinas() {
		int minasColocadas = 0;

		while (minasColocadas < NUM_MINAS) {
			int fila = random.nextInt(FILAS);
			int columna = random.nextInt(COLUMNAS);

			Casilla casilla = tablero[fila][columna];

			//si ya tiene mina, volvemos a tirar
			if (casilla.isMina()) {
				continue;
			}

			casilla.setMina(true);
			listaMinas.add(casilla);
			minasColocadas++;
		}
	}

	//cuenta las minas de alrededor de cada casilla y las guarda
	private void contarMinasAlrededor() {
		for (int fila = 0; fila < FILAS; fila++) {
			for (int columna = 0; columna < COLUMNAS; columna++) {
				tablero[fila][columna].setMinasAlrededor(contarMinas(fila, columna));
			}
		}
	}

	//cuenta de minas alrededor de una casilla
	private int contarMinas(int fila, int columna) {
		int contador = 0;

		for (int f = fila - 1; f <= fila + 1; f++) {
			for (int c = columna - 1; c <= columna + 1; c++) {

				//comprobar que la posición está dentro del tablero
				if (f >= 0 && f < FILAS && c >= 0 && c < COLUMNAS) {
					if (tablero[f][c].isMina()) {
						contador++;
					}
				}
			}
		}
		return contador;
	}

	//descubre una casilla (y las vecinas si no tiene minas cerca)
	private void descubrirCasilla(int fila, int columna) {
		//fuera del tablero
		if (fila < 0 || fila >= FILAS || columna < 0 || columna >= COLUMNAS) {
			return;
		}

		Casilla casilla = tablero[fila][columna];

		//ya descubierta o con bandera
		if (casilla.isDescubierta() || casilla.isMarcada()) {
			return;
		}

		//pisar una mina: pierde
		if (casilla.isMina()) {
			casilla.setDescubierta(true);
			terminarPartida(false);
			return;
		}

		//descubrir la casilla
		casilla.setDescubierta(true);
		casilla.setEnabled(false);
		casilla.setBackground(Color.WHITE);
		casillasDescubiertas++;

		if (casilla.getMinasAlrededor() > 0) {
			casilla.setText(Integer.toString(casilla.getMinasAlrededor()));
		} else {
			casilla.setText("");

			//descubrir las 8 vecinas
			descubrirCasilla(fila - 1, columna - 1);
			descubrirCasilla(fila - 1, columna);
			descubrirCasilla(fila - 1, columna + 1);
			descubrirCasilla(fila, columna - 1);
			descubrirCasilla(fila, columna + 1);
			descubrirCasilla(fila + 1, columna - 1);
			descubrirCasilla(fila + 1, columna);
			descubrirCasilla(fila + 1, columna + 1);
		}

		//ganar cuando se descubren todas las que no tienen mina
		if (casillasDescubiertas == FILAS * COLUMNAS - NUM_MINAS) {
			terminarPartida(true);
		}
	}

	//pone una bandera en la casilla o la quita si ya tenía
	private void ponerBandera(Casilla casilla) {
		//solo se ponen en casillas no descubiertas
		if (casilla.isDescubierta()) {
			return;
		}

		if (casilla.isMarcada()) {
			casilla.setMarcada(false);
			casilla.setText("");
			casilla.setForeground(Color.BLACK);
		} else {
			casilla.setMarcada(true);
			casilla.setText("F");
			casilla.setForeground(Color.RED);
		}
	}

	//muestra todo cuando el jugador pierde
	private void mostrarMinas() {
		for (int i = 0; i < listaMinas.size(); i++) {
			Casilla casilla = listaMinas.get(i);
			casilla.setText("*");
			casilla.setForeground(Color.RED);
			casilla.setEnabled(false);
		}
	}

	//terminar partida y guardar resultado
	private void terminarPartida(boolean ganaJugador) {
		  if (terminado) {
		        return;
		    }
		  terminado = true;

		  int puntos;

		  if (ganaJugador) {
			  lblMensaje.setText("¡Has ganado!");
		      EstadoMascota.sumarFelicidadGastandoEnergia(15);
		      puntos = 15;
		  } else {
		      lblMensaje.setText("¡Has perdido! Has pisado una mina");
		      mostrarMinas();
		      EstadoMascota.sumarFelicidadGastandoEnergia(3);
		      puntos = 0;
		  }

		  if (idUsuario != -1) {
		      gestorBD.guardarPuntuacion(idUsuario, "Juego 3", puntos);
		  }

		  btnReiniciar.setEnabled(true);
	}

	//reinicia el juego si la mascota tiene energía y hambre suficientes
	private void reiniciarJuego() {
		if (EstadoMascota.getEnergia() <= 0 || EstadoMascota.getHambre() <= 0) {
			JOptionPane.showMessageDialog(this, "La mascota no puede seguir jugando: necesita comer o descansar.",
					"Sin fuerzas", JOptionPane.WARNING_MESSAGE);
			salir();
			return;
		}

		empezarPartida();
	}
	private void mostrarAyuda() {
		// TEXTO GENERADO CON IA GENERATIVA (CLAUDE, LE HE PEDIDO QUE ME ESRCIBA UN TEXTITO)
		String texto = "OBJETIVO\n"
				+ "Descubre todas las casillas que no tienen mina.\n"
				+ "Hay " + NUM_MINAS + " minas escondidas en el tablero.\n\n"
				+ "CONTROLES\n"
				+ "• Clic izquierdo: descubrir una casilla.\n"
				+ "• Clic derecho: poner o quitar una bandera (F)\n"
				+ "  para marcar donde crees que hay una mina.\n\n"
				+ "LOS NÚMEROS\n"
				+ "Cada número indica cuántas minas hay en las 8 casillas\n"
				+ "que rodean a esa casilla. Si no hay ninguna,\n"
				+ "se descubren solas las casillas de alrededor.\n\n"
				+ "PUNTUACIÓN\n"
				+ "Si ganas, tu mascota gana más felicidad (15 puntos);\n"
				+ "si pisas una mina, solo un poco (3). En ambos casos gasta energía.\n\n"
				+ "Si tu mascota no tiene energía o tiene demasiada hambre,\n"
				+ "no podrá volver a jugar.";

		JOptionPane.showMessageDialog(
				this,
				texto,
				"Cómo jugar",
				JOptionPane.INFORMATION_MESSAGE);
	}
	//cierra la ventana
	private void salir() {
		if (!terminado) {
			EstadoMascota.registrarActividadJuego();
		}

		this.dispose();
	}
	
	//esto es para el test
	public Casilla[][] getTablero() { 
		// TODO Auto-generated method stub
		return tablero;
	}
	
	int getCasillasDescubiertas() {
	    return casillasDescubiertas;
	}

	boolean isTerminado() {
	    return terminado;
	}
}
