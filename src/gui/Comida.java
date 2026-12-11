package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import db.GestorBD;
import domain.EstadoMascota;

public class Comida extends JFrame {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private int idUsuario;
	private GestorBD gestorBD = new GestorBD();
	
	private String[][] alimentos = {
			{"Pizza", "12", ""},
			{"Brocoli", "30", ""},
			{"Esparragos", "25", ""},
			{"Hamburguesa", "7", ""},
			{"Kebab", "1", ""},
			{"Manzana", "10", ""},
			{"Helado", "13", ""},
			{"Platano", "15", ""},
			{"Huevo", "20", ""},
			{"Nachos", "2", ""},
			{"Sandia", "20", ""},
			{"Chocolate", "4", ""},
			{"Cerveza", "3", ""},
			{"Agua", "10", ""},
			{"Zumo", "15", ""}
	};

	public Comida() {
	    this(-1);
	}

	public Comida(int idUsuario) {
	    this.idUsuario = idUsuario;
		// TODO Auto-generated constructor stub
		
		
		
		//Añadir el menu
		   this.setJMenuBar(new MenuJuego(
	                e -> irAInicio(),
	                e -> cerrarJuego(),
	                e -> cambiarUsuario()));
		
		
		JPanel panelPrincipal = new JPanel(new GridLayout(2, 1));
		
		
		
		//parte arriba con muñeco
		JPanel parteMuñeco = new JPanel(new BorderLayout());
		JLabel imagenMascota = new JLabel ("", JLabel.CENTER); //Se puede poner swing constats tambien que es lo mismo
		imagenMascota.setIcon(EstadoMascota.componerMascota(200, 200));
		imagenMascota.setLayout(new BorderLayout());
		parteMuñeco.add(imagenMascota, BorderLayout.CENTER);
		
		JPanel barraArriba = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		barraArriba.setOpaque(false);
		JButton btnCombinaciones = new JButton("Combinaciones exactas");
		btnCombinaciones.setFocusable(false);
		btnCombinaciones.addActionListener(e -> mostrarCombinacionesExactas());
		barraArriba.add(btnCombinaciones);
		parteMuñeco.add(barraArriba, BorderLayout.NORTH);
		
		
		//comida en la boca
		JPanel panelBoca = new JPanel(new GridLayout(1,3));
		panelBoca.setOpaque(false);
		JLabel hueco = new JLabel("");
		JLabel comidaBoca = new JLabel("", JLabel.CENTER);
		comidaBoca.setBorder(BorderFactory.createEmptyBorder(25, 0, 0, 0));
		panelBoca.add(hueco);
		panelBoca.add(comidaBoca);
		
		imagenMascota.add(panelBoca, BorderLayout.CENTER);
		parteMuñeco.add(imagenMascota, BorderLayout.CENTER);
		
		// texto ñam
		JPanel panelNam = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 75));
		panelNam.setOpaque(false);
		JLabel nam = new JLabel("");
		nam.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15));
		nam.setBackground(Color.white);
		nam.setOpaque(false);
		panelNam.add(nam);
		panelBoca.add(panelNam);
		
		
		//parte abajo comida
		JPanel borderComida = new JPanel(new BorderLayout());
		JLabel titulo = new JLabel("ALIMENTOS");
		titulo.setHorizontalAlignment(JLabel.CENTER);
		borderComida.add(titulo, BorderLayout.NORTH);
		
		JPanel gridComida = new JPanel(new GridLayout(5, 3, 10, 10));
		gridComida.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20)); //arriba, izq, abajo, der
		
		for(int i=0; i<alimentos.length; i++ ) {			
			String comida = alimentos[i][0];
			String puntosComida = alimentos[i][1];
			String foto = alimentos[i][2];
			
			
			
			//IA 106-110 "Gemini"
			JButton boton = new JButton("<html><center><b>" 
			+ comida + "</b><br><small>+" 
			+ puntosComida + "</small></center></html>");
			boton.setBackground(Color.white);
			boton.setFocusable(false);
			
			
			ImageIcon ft = new ImageIcon("resources/images/comida/" + comida + ".png");
			java.awt.Image ftBien = ft.getImage().getScaledInstance(24, 24, java.awt.Image.SCALE_SMOOTH); //esta linea esta hecha con IA Gemini
			boton.setIcon(new ImageIcon(ftBien));
			
			
			//colocar la foto en su sitio
			boton.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
			boton.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
				
						
			boton.addActionListener(e -> {
				if (EstadoMascota.getHambre() >= 100) {
				    JOptionPane.showMessageDialog(
				            Comida.this,
				            "Tu mascota está llena, no puede comer más.",
				            "Llena",
				            JOptionPane.INFORMATION_MESSAGE);
				    return;
				}
				
		        int puntos = Integer.parseInt(puntosComida); // Convierte "10" a int 10
		        int nuevo = EstadoMascota.getHambre() + puntos; // hambre con tope de 100
		        EstadoMascota.setHambre(Math.min(nuevo, 100));
		        EstadoMascota.setEnergia(EstadoMascota.getEnergia() + puntos / 2);
		        
		        comidaBoca.setIcon(new ImageIcon(ftBien)); //poner la imagen en la boca
		        if(comida.equals("Cerveza") | comida.equals("Agua") |comida.equals("Zumo")) {
		        	nam.setText("GLU, GLU !!");
		        }else {
		        	nam.setText("ÑAM, ÑAM !!");
		        }
		        	
		       
		        nam.setOpaque(true);
		        nam.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
		        
		        // la imagen se va al pasar un tiempo
		        Timer temporizador = new Timer(500, ev -> {
		            comidaBoca.setIcon(null); //quitar la foto: ponerla en null y como el fondo es transparente, desaparece
		            nam.setText(""); //quitamos el texto ñam
		            nam.setOpaque(false);
		            nam.setBorder(null);
		        });
		        temporizador.setRepeats(false);
		        temporizador.start();
			});
			
			
			gridComida.add(boton);
			
		}
		
		borderComida.add(gridComida, BorderLayout.CENTER);
		JScrollPane scrollPane = new JScrollPane(gridComida);
		scrollPane.setBorder(null);
		borderComida.add(scrollPane, BorderLayout.CENTER);

		
		panelPrincipal.add(parteMuñeco);
		panelPrincipal.add(borderComida);				
		
		
		//Panel principal
		this.add(panelPrincipal);
		this.setSize(430,550);
		this.setVisible(true);
		this.setResizable(false);
		this.setTitle("TAMAGOCHI - comida");
		this.setLocationRelativeTo(null);
		this.setDefaultCloseOperation(EXIT_ON_CLOSE);
	}
    
    private void mostrarCombinacionesExactas() {
		// TODO Auto-generated method stub
		int hambreActual = EstadoMascota.getHambre();
		int hambreNecesario = 100 - hambreActual;
		
		if (hambreNecesario <= 0) {
			JOptionPane.showMessageDialog(
					this, "Tu mascota ya tiene el hambre al 100%.", "Llena",
					JOptionPane.INFORMATION_MESSAGE);
			return;
		}
		
		List<List<String>> soluciones = new ArrayList<>();

		//buscar combinaciones (sin alimentos repetidos) que sumen el ahmbre necesaria
		buscarCombinacionesRecursivo(0, hambreNecesario, 4, new ArrayList<>(), soluciones);
		
		//como es una llamada recursiva, primero busca combinacines con pizza, luego con esparrago... va en orden. esta linea es para desordenar las combinaciones pocibles y que haya mas variedad
		Collections.shuffle(soluciones);
		
		JDialog dialogo = new JDialog(this, "Combinaciones exactas", true);
		dialogo.setSize(340, 380);
		dialogo.setResizable(false);
		dialogo.setLocationRelativeTo(this);
		dialogo.setLayout(new BorderLayout(10, 10));
		
		JLabel lblInfo = new JLabel("Hambre actual: " + hambreActual + "/100   |   Necesitas: " + hambreNecesario + " puntos", JLabel.CENTER);
		lblInfo.setFont(new Font("Arial", Font.BOLD, 12));
		lblInfo.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
		
		JPanel lista = new JPanel();
		lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
		lista.setBackground(Color.white);
		lista.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
		
		
		if(soluciones.isEmpty()) {
			JLabel vacio = new JLabel("No hay combinaciones de hasta 4 alimentos que sumen +" + hambreNecesario + " puntos");
			lista.add(vacio);
		} else {
			int limite = Math.min(20, soluciones.size()); //solo salen 20 combinacines posibles
			for(int i = 0; i < limite; i++) {
				List<String> combinacion = soluciones.get(i);
				
				//linea donde pone opcion
				JLabel opcion = new JLabel("-- OPCION " + (i+1) + " --");
				opcion.setAlignmentX(LEFT_ALIGNMENT);
				lista.add(opcion);
				
				//linea donde salen las imagenes de las combinaciones
				JPanel fts = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
				fts.setBackground(Color.white);
				fts.setAlignmentX(LEFT_ALIGNMENT);
				
				
				for(int j = 0; j<combinacion.size(); j++) {
					String nombre = combinacion.get(j);
					ImageIcon icono = new ImageIcon("resources/images/comida/" + nombre + ".png");
					Image imagenBien = icono.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH); //Esta linea la he hecho con GEMINI para poner la foto en el tamaño adecuado
					
					JLabel lblFoto = new JLabel(new ImageIcon(imagenBien));
					lblFoto.setToolTipText(nombre);
					fts.add(lblFoto);
				}
				lista.add(fts);
			}
			if(soluciones.size() > 20) {
				JLabel lblMas = new JLabel("\n... y " + (soluciones.size() - 20) + " combinaciones mas!!");
				lblMas.setAlignmentX(LEFT_ALIGNMENT);
				lista.add(lblMas);
			}
		
		}
		
		JScrollPane scroll = new JScrollPane(lista);
		
		JPanel panelCerrar = new JPanel(new FlowLayout(FlowLayout.CENTER));
		JButton btnCerrar = new JButton("Cerrar");
		btnCerrar.setFocusable(false);
		btnCerrar.addActionListener(e -> dialogo.dispose());
		panelCerrar.add(btnCerrar);

		dialogo.add(lblInfo, BorderLayout.NORTH);
		dialogo.add(scroll, BorderLayout.CENTER);
		dialogo.add(panelCerrar, BorderLayout.SOUTH);
		dialogo.setVisible(true);
		
	}

	private void buscarCombinacionesRecursivo(int indice, int objetivo, int maxAlimentos, List<String> actual, List<List<String>> soluciones) {
		// TODO Auto-generated method stub
		//cao base (exito): con la combinacion, no tiene mas habmbre
		if(objetivo == 0) {
			soluciones.add(new ArrayList<>(actual));
			return;
		}
		//caso base (fallo)
		if(objetivo < 0 || indice >= alimentos.length || actual.size() >= maxAlimentos) {
			return;
		}
		
		//incluir el alimento actual, ya que los puntos que da es mas pequeño que el hambre necesario
		String nombre = alimentos[indice][0];
		int puntos = Integer.parseInt(alimentos[indice][1]);
		actual.add(nombre);
		buscarCombinacionesRecursivo(indice + 1, objetivo - puntos, maxAlimentos, actual, soluciones);
		actual.remove(actual.size() - 1);
		
		//no incluir el alimento actual y pasar al siguiente
		buscarCombinacionesRecursivo(indice + 1, objetivo, maxAlimentos, actual, soluciones);
		
	}

	/** Guarda el estado actual de la mascota. */
    private void guardarEstado() {
        if (idUsuario != -1) {
            gestorBD.guardarMascota(idUsuario);
        }
    }

	/** Vuelve a la pantalla principal. dispose() cierra SOLO esta ventana. */
    private void irAInicio() {
        	guardarEstado();
        	new Inicio(idUsuario, EstadoMascota.getColor()).setVisible(true);
            this.dispose();
    }
    
    /** Vuelve a la pantalla de login para cambiar de usuario. */
    private void cambiarUsuario() {
        guardarEstado();

        new PrimeraVentana().setVisible(true);
        this.dispose();
    }

    /** Cierra el juego entero, pidiendo confirmacion antes. */
    private void cerrarJuego() {
        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Seguro que quieres cerrar el juego?",
                "Cerrar juego",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (opcion == JOptionPane.YES_OPTION) {
        	guardarEstado();
            System.exit(0); // termina el proceso, no solo la ventana
        }
    }
	
	

}
