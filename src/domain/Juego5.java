package domain;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import db.GestorBD;

public class Juego5 extends JDialog {

	private static final long serialVersionUID = 1L;

	private int idUsuario;
	private GestorBD gestorBD = new GestorBD();

	private static int FILAS = 10;
	private static int COLUMNAS = 10;
	private static int MAX_MOVIMIENTOS = 20;

	private static Color[] COLORES = {
			Color.red,
			Color.blue,
			Color.green,
			Color.yellow,
			Color.magenta
	};

	private static String[] NOMBRES = {
			"Rojo", "Azul", "Verde", "Amarillo", "Morado"
	};

	private Color[][] tablero;
	private JPanel[][] celdasVisuales = new JPanel[FILAS][COLUMNAS];
	private JLabel lblMovimientos;
	private JLabel lblPuntos;
	private Color colorMascota;
	private int movimientos = 0;
	private int puntuacion = 0;
	private boolean terminado = false;
	private boolean victoria = false;

	public Juego5(JFrame padre, Color colorMascota, int idUsuario) {
		super(padre, "Juego 5 - Colores", true);
		this.colorMascota = colorMascota;
		this.idUsuario = idUsuario;

		this.setSize(450, 500);
		this.setLocationRelativeTo(padre);
		this.setResizable(false);
		this.setLayout(new BorderLayout());

		// Al cerrar con la X de la ventana también se avisa a la mascota y se guarda
		this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		this.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				salir();
			}
		});

		inicializarTablero();
		crearBarraSuperior();
		crearPanelCentral();
		crearBarraInferior();

		this.addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_SPACE && terminado) {
					reiniciarJuego();
				}
			}
		});
		this.setFocusable(true);
	}

	// Comprueba que la mascota tiene fuerzas (mismo control que en Inicio.irAJuegos)
	private boolean mascotaPuedeJugar() {
		if (EstadoMascota.getEnergia() <= 0 || EstadoMascota.getHambre() <= 0) {
			JOptionPane.showMessageDialog(this,
					"Tu mascota no puede seguir jugando: necesita comer o descansar.",
					"Sin fuerzas", JOptionPane.WARNING_MESSAGE);
			salir();
			return false;
		}
		return true;
	}

	private void salir() {
		EstadoMascota.registrarActividadJuego(); // los hilos de Inicio no cuentan este tiempo como inactividad
		if (idUsuario != -1) {
			gestorBD.guardarMascota(idUsuario);
		}
		this.dispose();
	}

	// Cierra la partida: actualiza la mascota, guarda puntuación y mascota
	private void cerrarPartida(int felicidad, int puntos) {
		terminado = true;
		EstadoMascota.sumarFelicidadGastandoEnergia(felicidad); // sube felicidad, baja energía y hambre
		if (idUsuario != -1) {
			gestorBD.guardarPuntuacion(idUsuario, "Juego 5", puntos);
			gestorBD.guardarMascota(idUsuario);
		}
	}

	private void reiniciarJuego() {
		if (!mascotaPuedeJugar()) {
			return;
		}
		inicializarTablero();
		actualizarInterfaz();
	}

	private void actualizarInterfaz() {
		// cada vez que el jugador da a un botón (cambia de color) se actualizan todos los cuadraditos
		for (int i = 0; i < FILAS; i++) {
			for (int j = 0; j < COLUMNAS; j++) {
				celdasVisuales[i][j].setBackground(tablero[i][j]);
			}
		}
		lblMovimientos.setText("Movs: " + movimientos + " / " + MAX_MOVIMIENTOS);
		lblPuntos.setText("Pts: " + puntuacion);
	}

	private void inicializarTablero() {
		tablero = new Color[FILAS][COLUMNAS]; // al iniciar crea un tablero aleatorio 10x10
		for (int i = 0; i < FILAS; i++) {
			for (int j = 0; j < COLUMNAS; j++) {
				// poner a cada cuadrícula un color aleatorio
				int indiceColor = (int) (Math.random() * COLORES.length);
				tablero[i][j] = COLORES[indiceColor];
			}
		}
		movimientos = 0;
		puntuacion = 0;
		terminado = false;
		victoria = false;
	}

	private void crearBarraInferior() {
		JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
		panelInferior.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));

		for (int i = 0; i < COLORES.length; i++) {
			Color colorSeleccionado = COLORES[i];
			// crear un botón por cada color y cada vez que des a un botón, que ese color se propague
			JButton btnColor = new JButton(NOMBRES[i]);
			btnColor.setBackground(colorSeleccionado);
			btnColor.setForeground(Color.WHITE);

			btnColor.addActionListener(e -> {
				if (!terminado) {
					jugarTurno(colorSeleccionado);
				}
			});

			panelInferior.add(btnColor);
		}

		this.add(panelInferior, BorderLayout.SOUTH);
	}

	private void jugarTurno(Color nuevoColor) {
		if (!mascotaPuedeJugar()) {
			return;
		}
		EstadoMascota.registrarActividadJuego();

		Color colorActual = tablero[0][0];
		if (colorActual.equals(nuevoColor)) {
			return; // Si elige el mismo color, no cuenta como movimiento
		}

		movimientos++;
		funcionamiento(0, 0, colorActual, nuevoColor);
		actualizarInterfaz();

		verificarEstadoJuego();
	}

	private void funcionamiento(int i, int j, Color viejo, Color nuevo) {
		// caso base: si se sale de los límites de la matriz
		if (i < 0 || i >= FILAS || j < 0 || j >= COLUMNAS) {
			return;
		}
		// caso base: si la celda actual no tiene el color que queremos cambiar o ya ha sido cambiada
		if (!tablero[i][j].equals(viejo)) {
			return;
		}

		// cambiar el color de la celda y llamar al caso recursivo con abajo, arriba, derecha e izquierda
		tablero[i][j] = nuevo;

		funcionamiento(i + 1, j, viejo, nuevo);
		funcionamiento(i - 1, j, viejo, nuevo);
		funcionamiento(i, j + 1, viejo, nuevo);
		funcionamiento(i, j - 1, viejo, nuevo);
	}

	private void verificarEstadoJuego() {
		// Comprobar si todo el tablero es del mismo color (si has ganado o perdido)
		boolean ganado = true;
		Color primerColor = tablero[0][0];
		// recorro todas las celdas para compararlo con la primera celda
		for (int i = 0; i < FILAS; i++) {
			for (int j = 0; j < COLUMNAS; j++) {
				if (!tablero[i][j].equals(primerColor)) {
					ganado = false;
					break;
				}
			}
			if (!ganado) break;
		}

		if (ganado) {
			victoria = true;
			puntuacion += (MAX_MOVIMIENTOS - movimientos + 1) * 10;
			actualizarInterfaz();
			cerrarPartida(15, puntuacion);
			JOptionPane.showMessageDialog(this, "¡Has ganado! Puntuación obtenida: " + puntuacion);
		} else if (movimientos >= MAX_MOVIMIENTOS) {
			// si te quedas sin intentos, pierdes
			victoria = false;
			cerrarPartida(3, 0);
			JOptionPane.showMessageDialog(this, "¡Te has quedado sin movimientos! Fin del juego.");
		}
	}

	private void crearPanelCentral() {
		// crear visualmente el tablero con colores (apoyado en Gemini para crear este método)
		JPanel panelTablero = new JPanel(new GridLayout(FILAS, COLUMNAS, 2, 2));
		panelTablero.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		panelTablero.setBackground(Color.DARK_GRAY);

		celdasVisuales = new JPanel[FILAS][COLUMNAS];

		for (int i = 0; i < FILAS; i++) {
			for (int j = 0; j < COLUMNAS; j++) {
				JPanel celda = new JPanel();
				celda.setBackground(tablero[i][j]);
				celdasVisuales[i][j] = celda;
				panelTablero.add(celda);
			}
		}

		this.add(panelTablero, BorderLayout.CENTER);
	}

	private void crearBarraSuperior() {
		JPanel panelArriba = new JPanel(new BorderLayout());
		panelArriba.setBackground(Color.cyan);
		panelArriba.setBorder(BorderFactory.createEmptyBorder(8, 10, 6, 8));

		JPanel panelTextos = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
		panelTextos.setOpaque(false);

		lblMovimientos = new JLabel("Movimientos: 0 / " + MAX_MOVIMIENTOS);
		lblMovimientos.setForeground(Color.WHITE);
		lblMovimientos.setFont(new Font("SansSerif", Font.BOLD, 15));

		lblPuntos = new JLabel("Pts: 0");
		lblPuntos.setForeground(new Color(255, 215, 0));
		lblPuntos.setFont(new Font("SansSerif", Font.BOLD, 15));

		panelTextos.add(lblMovimientos);
		panelTextos.add(lblPuntos);

		JPanel panelBotonesArriba = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
		panelBotonesArriba.setOpaque(false);

		// crear botón reiniciar
		JButton btnReiniciar = new JButton("↻");
		btnReiniciar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnReiniciar.setToolTipText("Reiniciar Juego");
		btnReiniciar.addActionListener(e -> reiniciarJuego());

		// crear botón salir
		JButton btnSalir = new JButton("X");
		btnSalir.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnSalir.setToolTipText("Volver a los juegos");
		btnSalir.addActionListener(e -> salir());

		// crear botón ayuda
		JButton btnAyuda = new JButton("?");
		btnAyuda.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnAyuda.setToolTipText("Como se juega");
		btnAyuda.addActionListener(e -> mostrarAyuda());

		panelBotonesArriba.add(btnReiniciar);
		panelBotonesArriba.add(btnAyuda);
		panelBotonesArriba.add(btnSalir);
		panelArriba.add(panelTextos, BorderLayout.CENTER);
		panelArriba.add(panelBotonesArriba, BorderLayout.EAST);

		this.add(panelArriba, BorderLayout.NORTH);
	}

	private void mostrarAyuda() {
		// TEXTO GENERADO CON IA GENERATIVA (GEMINI, LE HE PEDIDO QUE ME ESCRIBA UN TEXTITO)
		String texto = "OBJETIVO\n"
				+ "Conquista todo el tablero dejando todas las casillas del mismo color\n"
				+ "antes de quedarte sin movimientos (máximo 20).\n\n"
				+ "CÓMO SE JUEGA\n"
				+ "• El tablero empieza siempre desde la esquina superior izquierda.\n"
				+ "• Pulsa los botones de colores de abajo para cambiar el color\n"
				+ "  de tu zona y absorber las casillas vecinas del mismo color.\n"
				+ "• Si pulsas el color que ya tiene la esquina, no gasta turno.\n\n"
				+ "BOTONES\n"
				+ "• ↻ (o ESPACIO al terminar): empieza una partida nueva.\n"
				+ "• ?: muestra esta ayuda.\n"
				+ "• X: cierra el juego.\n\n"
				+ "PUNTUACIÓN\n"
				+ "Si ganas, obtienes 10 puntos por cada movimiento que te haya sobrado.\n\n"
				+ "Si ganas, tu mascota gana 15 de felicidad; si pierdes, 3.\n"
				+ "En ambos casos gasta energía y hambre.\n"
				+ "Si tu mascota no tiene energía o tiene demasiada hambre,\n"
				+ "no podrá volver a jugar.";
		JOptionPane.showMessageDialog(this, texto, "Cómo jugar", JOptionPane.INFORMATION_MESSAGE);
	}

}