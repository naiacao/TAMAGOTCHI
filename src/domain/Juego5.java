package domain;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import db.GestorBD;

public class Juego5 extends JDialog {

	/**
	 * 
	 */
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
	private boolean[][] visitado;
	private JPanel[][] celdasVisuales = new JPanel[FILAS][COLUMNAS];
	private JLabel lblMovimientos;
	private JLabel lblPuntos;
	private Color colorMascota;
	private int movimientos = 0;
	private int puntuacion = 0;
	private boolean iniciado = true;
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
	    
	    inicializarTablero();
	    crearBarraSuperior();
	    crearPanelCentral();
	    crearBarraInferior();
	    
	    
	    this.addKeyListener(new KeyAdapter() {
	    	public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_SPACE) {
					if (!iniciado) {
						iniciado = true;
						inicializarTablero();
						actualizarInterfaz();
					} else if (terminado) {
						reiniciarJuego();
					}
				}
			}

		});
	    this.setFocusable(true);
	}
	
	private void reiniciarJuego() {
		// TODO Auto-generated method stub
		inicializarTablero();
		actualizarInterfaz();
	}

	private void actualizarInterfaz() {
		// TODO Auto-generated method stub
		//cada vez que el jugador da a un boton(cambia de color) se actualizan todos los cuadraditos
		for (int i = 0; i < FILAS; i++) {
			for (int j = 0; j < COLUMNAS; j++) {
				celdasVisuales[i][j].setBackground(tablero[i][j]);
			}
		}
		lblMovimientos.setText("Movs: " + movimientos + " / " + MAX_MOVIMIENTOS);
		lblPuntos.setText("Pts: " + puntuacion);
	}

	private void inicializarTablero() {
		// TODO Auto-generated method stub
		tablero = new Color[FILAS][COLUMNAS]; //al iniciar crea un tablero aleatorio 10x10
		for (int i = 0; i < FILAS; i++) {
			for (int j = 0; j < COLUMNAS; j++) {
				//poner a cada cuadricula un color aleatorio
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
		// TODO Auto-generated method stub
		JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
		panelInferior.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));
		
		for (int i = 0; i < COLORES.length; i++) {
			Color colorSeleccionado = COLORES[i];
			//crear un boton por cada color y cada vez que des a un boton, que ese color se propague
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
		// TODO Auto-generated method stub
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
		// TODO Auto-generated method stub
		//caso base: si se sale de los limites de la matriz
		if (i < 0 || i >= FILAS || j < 0 || j >= COLUMNAS) {
			return;
		} 
		// caso base: si la celda actual no tiene el color que queremos cambiar o ya ha sido cambiada	
		if (!tablero[i][j].equals(viejo)) {
			return;
		}
			
		//cambiar el color de la celda y llamamos al caso recursivo con la celda de abajo, arriba, derecha e izquierda
		tablero[i][j] = nuevo;
		
		funcionamiento(i + 1, j, viejo, nuevo);
		funcionamiento(i - 1, j, viejo, nuevo);
		funcionamiento(i, j + 1, viejo, nuevo);
		funcionamiento(i, j - 1, viejo, nuevo);
	}

	private void verificarEstadoJuego() {
		// TODO Auto-generated method stub
		// Comprobar si todo el tablero es del mismo color (si has ganado o perdido)
				boolean ganado = true;
				Color primerColor = tablero[0][0];
				//recorro todas las celdas para compararlo con la primera celda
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
					terminado = true;
					victoria = true;
					puntuacion += (MAX_MOVIMIENTOS - movimientos + 1) * 10;
					guardarPuntuacion();
					JOptionPane.showMessageDialog(this, "¡Has ganado! Puntuación obtenida: " + puntuacion);
					//si te quedas sin intentos, pierdes
				} else if (movimientos >= MAX_MOVIMIENTOS) {
					terminado = true;
					victoria = false;
					JOptionPane.showMessageDialog(this, "¡Te has quedado sin movimientos! Fin del juego.");
				}
	}

	private void crearPanelCentral() {
		// TODO Auto-generated method stub
		//crear visualmente el tablero con colores (me he apollado de Gemini para crear este metodo)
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
		// TODO Auto-generated method stub
		
		JPanel panelArriba = new JPanel(new BorderLayout());
		panelArriba.setBackground(Color.cyan);
		panelArriba.setBorder(BorderFactory.createEmptyBorder(8,10,6,8));
		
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
		
		//crear boton reiniciar
		JButton btnReiniciar = new JButton("↻");
		btnReiniciar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnReiniciar.setToolTipText("Reiniciar Juego");
		btnReiniciar.addActionListener(e -> reiniciarJuego());
		
		//crear boton salir
		JButton btnSalir = new JButton("X");
		btnSalir.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnSalir.setToolTipText("Volver a los juegos");
		btnSalir.addActionListener(e -> dispose());
		
		//crear boton ayuda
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
		// TODO Auto-generated method stub
		// TEXTO GENERADO CON IA GENERATIVA (GEMINI, LE HE PEDIDO QUE ME ESRCIBA UN TEXTITO)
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
				+ "Si ganas, obtienes 10 puntos por cada movimiento que te haya sobrado.";
		JOptionPane.showMessageDialog(this, texto, "Cómo jugar", JOptionPane.INFORMATION_MESSAGE);
	}

	private void guardarPuntuacion() {
	    if (idUsuario != -1) {
	        gestorBD.guardarPuntuacion(idUsuario, "Juego 5", puntuacion);
	    }
	}

}