package domain;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class Juego5 extends JDialog {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private static int FILAS = 10;
	private static int COLUMNAS = 10;
	private static int MAX_MOVIMIENTOS = 10;
	
	private static Color[] COLORES = {
			Color.red,
			Color.blue,
			Color.green,
			Color.yellow,
			Color.pink
			
	};
	
	private static String[] NOMBRES = {
			"Rojo", "Azul", "Verde", "Amarillo", "Rosa"
	};
	
	private Color[][] tablero;
	private boolean[][] visitado;
	
	private Color colorMascota;
	private int movimientos = 0;
	private int puntuacion = 0;
	private boolean iniciado = false;
	private boolean terminado = false;
	private boolean victoria = false;
	
	public Juego5(JFrame padre, Color colorMascota) {
		super(padre, "Juego 5 - Flood-It Tamagotchi", true);
	    this.colorMascota = colorMascota;

	    this.setResizable(false);
	    this.setLayout(new BorderLayout());
	    
	    crearBarraSuperior();
	    crearPanelCentral();
	    crearBarraInferior();
	    inicializarTablero();
	    
	    this.addKeyListener(new KeyAdapter() {
	    	public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_SPACE) {
					if (!iniciado) {
						iniciado = true;
						//volver a crear otro plano
					} else if (terminado) {
						//reiniciar juego
					}
				}
			}
		});
	    this.setFocusable(true);
	}

	private void inicializarTablero() {
		// TODO Auto-generated method stub
		
	}

	private void crearBarraInferior() {
		// TODO Auto-generated method stub
		
	}

	private void crearPanelCentral() {
		// TODO Auto-generated method stub
		
	}

	private void crearBarraSuperior() {
		// TODO Auto-generated method stub
		
		JPanel panelArriba = new JPanel(new BorderLayout());
		panelArriba.setBackground(colorMascota.pink);
		panelArriba.setBorder(BorderFactory.createEmptyBorder(8,10,6,8));
		
		JPanel panelTextos = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
		panelTextos.setOpaque(false);

		JLabel lblMovimientos = new JLabel("Movs: 0 / " + MAX_MOVIMIENTOS);
		lblMovimientos.setForeground(Color.WHITE);
		lblMovimientos.setFont(new Font("SansSerif", Font.BOLD, 15));

		JLabel lblPuntos = new JLabel("Pts: 0");
		lblPuntos.setForeground(new Color(255, 215, 0));
		lblPuntos.setFont(new Font("SansSerif", Font.BOLD, 15));

		panelTextos.add(lblMovimientos);
		panelTextos.add(lblPuntos);

		JPanel panelBotonesTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
		panelBotonesTop.setOpaque(false);
		
		//crear boton reiniciar
		
		//crear boton salir
		
		
		panelArriba.add(panelTextos, BorderLayout.CENTER);
		this.add(panelArriba, BorderLayout.NORTH);
		
	}

}