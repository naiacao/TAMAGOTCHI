package domain;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;

import db.GestorBD;

//Juego 1: Flappy Tamagotchi -> Basado en el clásico Flappy Bird (tutorial de YouTube "Flappy Bird in Java", Kenny Yip Coding)
// ventana JDialog en vez de JFrame, física propia (gravedad y salto con Timer),

public class Juego1 extends JDialog {

	private int idUsuario;
	private GestorBD gestorBD = new GestorBD();

	// constructor único: ventana padre, color de la mascota e id del usuario (-1 si no hay)
	public Juego1(JFrame padre, Color colorMascota, int idUsuario) {
		super(padre, "Juego 1 - Flappy Tamagotchi", true);
		this.idUsuario = idUsuario;
		this.setResizable(false);

		PanelJuego panelJuego = new PanelJuego(380, 480, colorMascota);
		this.add(panelJuego);
		this.pack();                       // la ventana se ajusta al tamaño del panel
		this.setLocationRelativeTo(padre); // la centra sobre la ventana principal
	}

	private class PanelJuego extends JPanel {
		private static final long serialVersionUID = 1L;

		private final int ancho;
		private final int alto;
		private Color colorMascota;

		// posición y tamaño de la mascota
		private int tamagotchiX = 60;
		private int tamagotchiY = 200;
		private int tamagotchiAncho = 25;
		private int tamagotchiAlto = 25;

		// la gravedad se suma a la velocidad en cada fotograma
		private double velocidadY = 0;
		private final double gravedad = 0.6;
		private final double salto = -9.0; // negativa porque en pantalla la y crece hacia abajo

		// estados de la partida
		private boolean iniciado = false;
		private boolean pausado = false;
		private boolean gameOver = false;
		private int puntuacion = 0;

		private JButton btnPausa;
		private JButton btnSalir;
		private JButton btnAyuda;

		// cada tubería guarda su posición, tamaño y si ya la hemos pasado
		private class Tubo {
			int x;
			int y;
			int ancho = 55;
			int alto = 400;
			boolean superado = false;

			Tubo(int x, int y) {
				this.x = x;
				this.y = y;
			}
		}

		private List<Tubo> tuberias;
		private Timer gameLoop;
		private Timer creadorTuberias;

		public PanelJuego(int ancho, int alto, Color colorMascota) {
			this.ancho = ancho;
			this.alto = alto;
			this.colorMascota = (colorMascota != null) ? colorMascota : new Color(255, 193, 7);// si no me pasan color, uso el amarillo por defecto

			this.setPreferredSize(new Dimension(ancho, alto));
			this.setBackground(new Color(180, 225, 250));
			this.setLayout(null);    // coloco los botones a mano con setBounds
			this.setFocusable(true); // necesario para que el panel reciba las teclas

			tuberias = new ArrayList<>();

			// botón de pausa
			btnPausa = new JButton("||");
			btnPausa.setToolTipText("Pausar Juego");
			btnPausa.setFont(new Font("SansSerif", Font.BOLD, 12));
			btnPausa.setBounds(ancho - 155, 10, 45, 30);
			btnPausa.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					if (iniciado && !gameOver) {
						pausado = !pausado; // invierte 
						btnPausa.setText(pausado ? ">" : "||");
						repaint();
					}
				}
			});
			this.add(btnPausa);

			// botón de salir
			btnSalir = new JButton("X");
			btnSalir.setToolTipText("Volver a los Juegos");
			btnSalir.setFont(new Font("SansSerif", Font.BOLD, 14));
			btnSalir.setBounds(ancho - 55, 10, 45, 30);
			btnSalir.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					if (!gameOver && puntuacion > 0) {
						EstadoMascota.sumarFelicidadGastandoEnergia(puntuacion * 5);
					} else {
						EstadoMascota.registrarActividadJuego();
					}
					gameLoop.stop();
					creadorTuberias.stop();
					Juego1.this.dispose();
				}
			});
			this.add(btnSalir);
			// botón de ayuda
			btnAyuda = new JButton("?");
			btnAyuda.setToolTipText("Como se juega");
			btnAyuda.setFont(new Font("SansSerif", Font.BOLD, 14));
			btnAyuda.setBounds(ancho - 105, 10, 45, 30);
			btnAyuda.setFocusable(false); // así no le quita el foco al panel
			btnAyuda.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					mostrarAyuda();
				}
			});
			this.add(btnAyuda);

			// control por teclado: espacio
			this.addKeyListener(new KeyAdapter() {
				@Override
				public void keyPressed(KeyEvent e) {
					if (e.getKeyCode() == KeyEvent.VK_SPACE) {
						if (!iniciado) {
							iniciado = true;
							velocidadY = salto;
						} else if (gameOver) {
							reiniciarJuego();
						} else if (!pausado) {
							velocidadY = salto;
						}
					}
				}
			});

			// timer principal: 16 ms = unas 60 veces por segundo
			gameLoop = new Timer(16, new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					mover();
					repaint();
				}
			});
			gameLoop.start();

			// timer que crea tuberías cada 1,6 segundos
			creadorTuberias = new Timer(1600, new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					generarTuberia();
				}
			});
			creadorTuberias.start();
		}
		private void mostrarAyuda() {
			// si la partida está en marcha, la pausamos mientras se lee la ayuda
			boolean estabaJugando = iniciado && !pausado && !gameOver;
			if (estabaJugando) {
				pausado = true;
				btnPausa.setText(">");
				repaint();
				// TEXTO GENERADO CON IA GENERATIVA (CLAUDE, LE HE PEDIDO QUE ME ESRCIBA UN TEXTITO)
			}String texto = "OBJETIVO\n"
					+ "Pasa entre las tuberías sin chocar con ellas ni con el suelo.\n\n"
					+ "CONTROLES\n"
					+ "• ESPACIO: saltar (y empezar la partida).\n"
					+ "• ||: pausar / reanudar.\n"
					+ "• X: salir del juego.\n\n"
					+ "PUNTUACIÓN\n"
					+ "Ganas 1 punto por cada pareja de tuberías que superes.\n"
					+ "Al terminar, tu mascota gana felicidad según los puntos,\n"
					+ "pero gasta energía.\n\n"
					+ "Si tu mascota no tiene energía o tiene demasiada hambre,\n"
					+ "no podrá volver a jugar.";	
			JOptionPane.showMessageDialog(
							Juego1.this,
							texto,
							"Cómo jugar",
							JOptionPane.INFORMATION_MESSAGE);

					// devolvemos el foco al panel para que el espacio siga funcionando
					this.requestFocusInWindow();}
		private void generarTuberia() {
			if (!iniciado || pausado || gameOver) return;

			int espacioHueco = 130;
			int altoTuberia = 400;
			int yHueco = 50 + (int) (Math.random() * 200); // hueco entre 50 y 250

			// la de arriba termina justo en yHueco, la de abajo empieza en yHueco + 130
			tuberias.add(new Tubo(ancho, yHueco - altoTuberia));
			tuberias.add(new Tubo(ancho, yHueco + espacioHueco));
		}

		private void reiniciarJuego() {
			// si la mascota no tiene fuerzas, no puede volver a jugar
			if (EstadoMascota.getEnergia() <= 0 || EstadoMascota.getHambre() <= 0) {
				gameLoop.stop();
				creadorTuberias.stop();
				JOptionPane.showMessageDialog(
						Juego1.this,
						"Tu mascota no puede seguir jugando: necesita comer o descansar.",
						"Sin fuerzas",
						JOptionPane.WARNING_MESSAGE);
				Juego1.this.dispose();
				return;
			}

			tamagotchiY = 200;
			velocidadY = 0;
			tuberias.clear();
			puntuacion = 0;
			gameOver = false;
			pausado = false;
			iniciado = true;
			btnPausa.setText("||");
		}

		private void mover() {
			if (!iniciado || pausado || gameOver) return;

			// la velocidad aumenta y la posición cambia según la velocidad
			velocidadY += gravedad;
			tamagotchiY += velocidadY;
			tamagotchiY = Math.max(tamagotchiY, 0); // no se sale por arriba

			for (int i = 0; i < tuberias.size(); i++) {
				Tubo t = tuberias.get(i);
				t.x -= 3; // las tuberías vienen hacia nosotros

				if (!t.superado && tamagotchiX > t.x + t.ancho) { // si ya la hemos pasado, sumamos punto (solo en las pares, una por pareja)
					t.superado = true;
					if (i % 2 == 0) {
						puntuacion++;
					}
				}

				if (colisiona(t) && !gameOver) { // choque con una tubería
					perder();
				}
			}

			if (tamagotchiY + tamagotchiAlto >= alto - 15 && !gameOver) { // choque con el suelo (los últimos 15 píxeles)
				perder();
			}
		}

		private void perder() { // todo lo que pasa al perder, en un solo sitio
			gameOver = true;
			EstadoMascota.sumarFelicidadGastandoEnergia(puntuacion * 5);
			if (idUsuario != -1) {
				gestorBD.guardarPuntuacion(idUsuario, "Juego 1", puntuacion);
			}
		}

		private boolean colisiona(Tubo t) { // dos rectángulos se solapan si se solapan en x y también en y
			int xMin = t.x - 4;
			int xMax = t.x + t.ancho + 4;
			return tamagotchiX < xMax &&
				   tamagotchiX + tamagotchiAncho > xMin &&
				   tamagotchiY < t.y + t.alto &&
				   tamagotchiY + tamagotchiAlto > t.y;
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g); // limpia el fondo antes de dibujar
			Graphics2D g2d = (Graphics2D) g;

			// tuberías
			for (Tubo t : tuberias) {
				g2d.setColor(new Color(46, 125, 50));
				g2d.fillRect(t.x, t.y, t.ancho, t.alto);
				g2d.setColor(new Color(27, 94, 32));
				g2d.drawRect(t.x, t.y, t.ancho, t.alto);
			}

			// suelo
			g2d.setColor(new Color(76, 175, 80));
			g2d.fillRect(0, alto - 15, ancho, 15);

			// mascota y su ojo
			g2d.setColor(this.colorMascota);
			g2d.fillOval(tamagotchiX, tamagotchiY, tamagotchiAncho, tamagotchiAlto);
			g2d.setColor(Color.BLACK);
			g2d.fillOval(tamagotchiX + 20, tamagotchiY + 8, 5, 5);

			// puntuación
			g2d.setFont(new Font("SansSerif", Font.BOLD, 20));
			g2d.setColor(Color.WHITE);
			g2d.drawString("Puntos: " + puntuacion, 20, 35);

			// pantalla de inicio
			if (!iniciado) {
				g2d.setColor(new Color(0, 0, 0, 140)); // negro semitransparente
				g2d.fillRect(0, 0, ancho, alto);
				g2d.setColor(Color.WHITE);
				g2d.setFont(new Font("SansSerif", Font.BOLD, 20));
				g2d.drawString("PULSA ESPACIO", ancho / 2 - 80, alto / 2 - 15);
				g2d.setFont(new Font("SansSerif", Font.PLAIN, 16));
				g2d.drawString("para empezar a jugar", ancho / 2 - 82, alto / 2 + 15);
			}
			// pantalla de pausa
			else if (pausado) {
				g2d.setColor(new Color(0, 0, 0, 140));
				g2d.fillRect(0, 0, ancho, alto);
				g2d.setColor(Color.WHITE);
				g2d.setFont(new Font("SansSerif", Font.BOLD, 26));
				g2d.drawString("PAUSA", ancho / 2 - 45, alto / 2 - 10);
				g2d.setFont(new Font("SansSerif", Font.PLAIN, 14));
				g2d.drawString("Haz clic en > para continuar", ancho / 2 - 95, alto / 2 + 25);
			}
			// pantalla de game over
			else if (gameOver) {
				g2d.setColor(new Color(0, 0, 0, 160));
				g2d.fillRect(0, 0, ancho, alto);
				g2d.setColor(Color.WHITE);
				g2d.setFont(new Font("SansSerif", Font.BOLD, 26));
				g2d.drawString("¡GAME OVER!", ancho / 2 - 85, alto / 2 - 20);
				g2d.setFont(new Font("SansSerif", Font.PLAIN, 15));
				g2d.drawString("Pulsa ESPACIO para reiniciar", ancho / 2 - 105, alto / 2 + 20);
			}
		}
	}
}
