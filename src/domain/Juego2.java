package domain;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import db.GestorBD;

// Juego 2: Juego de quitar monedas
public class Juego2 extends JDialog {

	private static final long serialVersionUID = 1L;
	
	private int idUsuario;
	private GestorBD gestorBD = new GestorBD();

	private static final int MONEDAS_INICIALES = 15;
	private static final int MAX_QUITAR = 3;

	private int monedas;
	private boolean turnoJugador;
	private boolean terminado;

	private PanelMonedas panelMonedas;
	private JLabel lblMensaje;
	private JButton[] botonesQuitar = new JButton[MAX_QUITAR];
	private JButton btnReiniciar;
	private JButton btnSalir;
	private JButton btnPista;
	private JButton btnAyuda;


	// Recibimos la ventana de juegos y el color de la mascota
	public Juego2(JFrame padre, Color colorMascota, int idUsuario) {
	    super(padre, "Juego 2 - Nim de monedas", true);

	    this.idUsuario = idUsuario;
		this.setResizable(false);
		this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		JPanel principal = new JPanel(new BorderLayout(10, 10)); //Panel grande
		principal.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
		principal.setBackground(new Color(245, 240, 255));

		//Mensaje de arriba 
		lblMensaje = new JLabel("", SwingConstants.CENTER);
		lblMensaje.setFont(new Font("SansSerif", Font.BOLD, 15));
		principal.add(lblMensaje, BorderLayout.NORTH);

		//El panel de las monedas, lo añado al centro
		panelMonedas = new PanelMonedas();
		principal.add(panelMonedas, BorderLayout.CENTER);

		//Panel de los botones de abajo
		JPanel panelSur = new JPanel(new GridLayout(2, 1, 0, 8));
		panelSur.setOpaque(false);

		//Creación del panel y los botones para quitar 1, 2 o 3 monedas
		JPanel panelQuitar = new JPanel(new GridLayout(1, MAX_QUITAR, 8, 0));
		panelQuitar.setOpaque(false);
		for (int i = 0; i < MAX_QUITAR; i++) {
			final int cantidad = i + 1;
			botonesQuitar[i] = new JButton("Quitar " + cantidad);
			botonesQuitar[i].setCursor(new Cursor(Cursor.HAND_CURSOR));
			botonesQuitar[i].addActionListener(e -> jugadaJugador(cantidad));
			panelQuitar.add(botonesQuitar[i]);
		}

		JPanel panelOtros = new JPanel(new GridLayout(1, 4, 8, 0));
		panelOtros.setOpaque(false);
		btnPista = new JButton("Pista");
		btnAyuda = new JButton("?");
		btnReiniciar = new JButton("Jugar otra vez");
		btnSalir = new JButton("Salir");
		btnAyuda.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnReiniciar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnSalir.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnPista.setToolTipText("Dar una pista para poder seguir");
		btnAyuda.setToolTipText("Como se juega");
		btnReiniciar.setToolTipText("Reiniciar juego");
		btnSalir.setToolTipText("Volver a los juegos");
		btnPista.addActionListener(e -> darPista());
		btnAyuda.addActionListener(e -> mostrarAyuda());
		btnReiniciar.addActionListener(e -> reiniciarJuego());
		btnSalir.addActionListener(e -> salir());
		panelOtros.add(btnPista);
		panelOtros.add(btnAyuda);
		panelOtros.add(btnReiniciar);
		panelOtros.add(btnSalir);

		panelSur.add(panelQuitar);
		panelSur.add(panelOtros);
		principal.add(panelSur, BorderLayout.SOUTH);

		this.add(principal);
		this.setSize(400, 450);
		this.setLocationRelativeTo(padre);

		this.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				salir();
			}
		});

		empezarPartida();
	}

	private void darPista() {
		// TODO Auto-generated method stub
		if (terminado || !turnoJugador) {
			return;
		}
		int maximo = Math.min(MAX_QUITAR, monedas);
		for (int quitar = 1; quitar <= maximo && quitar < monedas; quitar ++) {
			if (!esPosicionGanadora(monedas-quitar)) {
				lblMensaje.setText("Pista: te va a venir bien quitar" + quitar);
				return;
			}
		}
		lblMensaje.setText("Pista: quita lo que quieras, no te va a cambiar nada...");
	}
	private void mostrarAyuda() {
		// TEXTO GENERADO CON IA GENERATIVA (CLAUDE, LE HE PEDIDO QUE ME ESRCIBA UN TEXTITO)
		String texto = "OBJETIVO\n"
				+ "Evita llevarte la última moneda: quien la coja, pierde.\n\n"
				+ "CÓMO SE JUEGA\n"
				+ "• Empiezas tú, y después te toca a la máquina.\n"
				+ "• En tu turno puedes quitar 1, 2 o 3 monedas\n"
				+ "  con los botones \"Quitar\".\n"
				+ "• Las monedas quitadas se ven como huecos.\n\n"
				+ "BOTONES\n"
				+ "• Pista: te sugiere cuántas monedas quitar.\n"
				+ "• Jugar otra vez: empieza una partida nueva\n"
				+ "  (cuando termina la actual).\n"
				+ "• Salir: cierra el juego.\n\n"
				+ "PUNTUACIÓN\n"
				+ "Si ganas, tu mascota gana más felicidad (15 puntos);\n"
				+ "si pierdes, solo un poco (3). En ambos casos gasta energía.\n\n"
				+ "Si tu mascota no tiene energía o tiene demasiada hambre,\n"
				+ "no podrá volver a jugar.";
		JOptionPane.showMessageDialog(this, texto, "Cómo jugar", JOptionPane.INFORMATION_MESSAGE);
	}

	// Constructores por defecto por si lo abro sin pasar parámetros
	public Juego2(JFrame padre, Color colorMascota) {
	    this(padre, colorMascota, -1);
	}

	public Juego2(JFrame padre) {
	    this(padre, new Color(255, 193, 7), -1);
	}

	public Juego2() {
	    this(null, new Color(255, 193, 7), -1);
	}

	public static boolean esPosicionGanadora(int monedas) {
		if (monedas <= 1) { // Caso base
			return false;
		}
		for (int quitar = 1; quitar <= MAX_QUITAR && quitar < monedas; quitar++) {
			if (!esPosicionGanadora(monedas - quitar)) { // Llamada recursiva
				return true;
			}
		}
		return false;
	}

	// Prepara una partida nueva (siempre empieza el jugador)
	private void empezarPartida() {
		monedas = MONEDAS_INICIALES;
		turnoJugador = true;
		terminado = false;
		lblMensaje.setText("Tu turno: quien se lleve la última moneda pierde");
		btnReiniciar.setEnabled(false);
		actualizarBotones();
		panelMonedas.repaint();
	}

	// Mismo control que tenían los otros juegos: si no hay fuerzas no se puede jugar
	private void reiniciarJuego() {
		if (EstadoMascota.getEnergia() <= 0 || EstadoMascota.getHambre() <= 0) {
			JOptionPane.showMessageDialog(this,
					"Tu mascota no puede seguir jugando: necesita comer o descansar.",
					"Sin fuerzas", JOptionPane.WARNING_MESSAGE);
			salir();
			return;
		}
		empezarPartida();
	}

	private void jugadaJugador(int quitar) {
		if (terminado || !turnoJugador || quitar > monedas) {
			return;
		}
		monedas -= quitar;
		panelMonedas.repaint();

		if (monedas <= 0) {
			// El jugador cogió la última: pierde
			terminarPartida(false);
			return;
		}

		// Turno de la máquina
		turnoJugador = false;
		lblMensaje.setText("Tú quitas " + quitar + ". Piensa la máquina...");
		actualizarBotones();

		new EsperaMaquina().start();
	}

	private void jugadaMaquina() {
		if (terminado || !isDisplayable()) {
			return;
		}
		int quitar = elegirJugadaMaquina();
		monedas -= quitar;
		panelMonedas.repaint(); // con el método de la IA que pinta las monedas, aahora al seleccionar pues que nos las repinte

		if (monedas <= 0) {
			// La máquina cogió la última: pierde ella
			terminarPartida(true);
			return;
		}

		turnoJugador = true;
		lblMensaje.setText("La máquina quita " + quitar + ". Tu turno");
		actualizarBotones();
	}

	// La máquina siempre juega al azar
	private int elegirJugadaMaquina() {
	    int maximo = Math.min(MAX_QUITAR, monedas);
	    return (int) (Math.random() * maximo) + 1;
	}

	private void terminarPartida(boolean ganaJugador) {
		terminado = true;
		turnoJugador = false;
		
		int puntos;
		
		if (ganaJugador) {
			lblMensaje.setText("¡La máquina ha cogido la última! ¡Has ganado!");
			EstadoMascota.sumarFelicidadGastandoEnergia(15);
			puntos = 15;
		} else {
			lblMensaje.setText("Has cogido la última moneda... ¡Has perdido!");
			EstadoMascota.sumarFelicidadGastandoEnergia(3);
			puntos = 0;
		}
		
		 // Guardamos la puntuación del usuario
	    if (idUsuario != -1) {
	        gestorBD.guardarPuntuacion(idUsuario, "Juego 2", puntos);
	    }
		
		btnReiniciar.setEnabled(true);
		actualizarBotones();
	}

	// Activa solo los botones que se pueden usar en este momento
	private void actualizarBotones() {
		for (int i = 0; i < MAX_QUITAR; i++) {
			botonesQuitar[i].setEnabled(turnoJugador && !terminado && (i + 1) <= monedas);
			btnPista.setEnabled(turnoJugador && !terminado); 
		}
	}

	private void salir() {
		if (!terminado) {
			EstadoMascota.registrarActividadJuego();
		}
		this.dispose();
	}
	// Hilo que espera un poco y después hace jugar a la máquina
	private class EsperaMaquina extends Thread {
	    @Override
	    public void run() {
	        try {
	            Thread.sleep(900); // Para que la máquina no responda al instante
	        } catch (InterruptedException ex) {
	            return;
	        }
	        SwingUtilities.invokeLater(() -> jugadaMaquina());
	    }
	}

	// Panel que dibuja las monedas que quedan (las quitadas salen como huecos)
	private class PanelMonedas extends JPanel {
		private static final long serialVersionUID = 1L;
		private static final int COLUMNAS = 5;
		private static final int DIAMETRO = 50;
		private static final int SEPARACION = 14;

		PanelMonedas() {
			this.setPreferredSize(new Dimension(COLUMNAS * (DIAMETRO + SEPARACION) + SEPARACION, 200));
			this.setOpaque(false);
		}
 // USO DE IA GENERATIVA (CLAUDE AI) 
// COPIADO TAL CUAL PARA DIBUJAR LAS MONEDAS Y NO TENER QUE USAR IMAGENES
		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2d = (Graphics2D) g;
			g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			int filas = (MONEDAS_INICIALES + COLUMNAS - 1) / COLUMNAS;
			int anchoTotal = COLUMNAS * DIAMETRO + (COLUMNAS - 1) * SEPARACION;
			int altoTotal = filas * DIAMETRO + (filas - 1) * SEPARACION;
			int x0 = (getWidth() - anchoTotal) / 2;
			int y0 = (getHeight() - altoTotal) / 2;

			g2d.setFont(new Font("SansSerif", Font.BOLD, 18));
			for (int i = 0; i < MONEDAS_INICIALES; i++) {
				int x = x0 + (i % COLUMNAS) * (DIAMETRO + SEPARACION);
				int y = y0 + (i / COLUMNAS) * (DIAMETRO + SEPARACION);

				if (i < monedas) {
					g2d.setColor(new Color(255, 193, 7));
					g2d.fillOval(x, y, DIAMETRO, DIAMETRO);
					g2d.setColor(new Color(200, 150, 0));
					g2d.drawOval(x, y, DIAMETRO, DIAMETRO);
					g2d.drawString("$", x + DIAMETRO / 2 - 5, y + DIAMETRO / 2 + 6);
				} else {
					g2d.setColor(new Color(215, 215, 215));
					g2d.drawOval(x, y, DIAMETRO, DIAMETRO);
				}
			}
		}
	}
}