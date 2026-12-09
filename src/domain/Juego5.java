package domain;

import java.util.ArrayList;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

import db.GestorBD;

//Juego 5: Memory -> Basado en el tutorial de YouTube "Code Memory Card Game in Java" (Kenny Yip Coding)
//Partes del código corregidas y completadas con apoyo de ChatGPT


public class Juego5 extends JDialog{
	
	private static final long serialVersionUID = 1L;
	
	//para la base de datos: guardar puntos del usuario
	private int idUsuario;
	private GestorBD gestorBD = new GestorBD();
	
	//constantes del juego
	private static final int FILAS = 4;
	private static final int COLUMNAS = 5;
	private static final int ANCHO_CARTA = 90;
	private static final int ALTO_CARTA = 128;
	
	//nombres de los ficheros de imagen
	private static final String[] LISTA_CARTAS = {
			"Verde", "Rojo", "Rosa", "Mentoso", "Morado",
			"Negro", "Naranja", "Azul", "Blanco", "Amarillo"
	};
	
	//componentes
	private JLabel lblMensaje;
	private JPanel panelTablero;
	private JButton btnReiniciar;
	private JButton btnSalir;
	
	//baraja de cartas
	private ArrayList<Carta> baraja = new ArrayList<Carta>();
	private ImageIcon iconoDorso;
	
	//botones del tablero
	private ArrayList<JButton> tablero = new ArrayList<JButton>();
	
	//variables de la partida
	private int errores;
	private int parejasEncontradas;
	private boolean terminado;
	private boolean juegoListo;
	private JButton carta1Seleccionada;
	private JButton carta2Seleccionada;
	
	//clase interna: Carta
	public static class Carta {
		
	}
	
	
	

}
