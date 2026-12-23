package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import db.GestorBD;
import domain.BotonCircular;
import domain.BotonRedondo;
import domain.EstadoMascota;
import domain.Musica;
import domain.PanelOscuro;

public class Inicio extends JFrame {

	private static final long serialVersionUID = 1L;
	
	// bocata hola q tal
	private JLabel globoSaludo;

	// Identificador del usuario que ha iniciado sesión
	private int idUsuario;
	
	// Guarda el color seleccionado de la mascota para aplicarlo aquí y enviarlo a la pantalla de juegos
	private Color colorMascota;
	
	// Wallpaper seleccionado por el usuario.
	private String wallpaperSeleccionado = "Gris original";
	
	// Objeto para conectar con la base de datos
	private GestorBD gestorBD = new GestorBD();

	private JProgressBar barrahambre = new JProgressBar(0, 100);
	private JProgressBar barraenergia = new JProgressBar(0, 100);
	private JProgressBar barrafelicidad = new JProgressBar(0, 100);

	private JPanel panelTamagotchi = new JPanel(new BorderLayout());
	private JLabel imagenMascota;
	private JPanel oscurecedor;
	private Hiloenergia hiloenergia;
	private Hilofelicidad hilofelicidad;
	private Hiloinactividad hiloinactividad;
	
	private BotonRedondo btnalimentar;
	private BotonRedondo btnjugar;
	private BotonRedondo btndormir;
	private BotonCircular btnmusica;

	// CONSTRUCTOR 1: Inicio por defecto
	public Inicio() {
	    this(-1, EstadoMascota.getColor());
	}

	// CONSTRUCTOR 2: Recibe el color desde Percha
	public Inicio(Color colorMascota) {
	    this(-1, colorMascota);
	}

	// CONSTRUCTOR 3: Recibe el identificador del usuario
	public Inicio(int idUsuario) {
	    this(idUsuario, EstadoMascota.getColor());
	}

	// CONSTRUCTOR 4: Recibe el identificador y el color
	public Inicio(int idUsuario, Color colorMascota) {
		this(idUsuario, colorMascota, new ArrayList<>());
	}

	public Inicio(int idUsuario, Color colorMascota, List<String> logrosNuevos) {
	    // Guardamos el identificador del usuario
	    this.idUsuario = idUsuario;
	    
	 // Recuperamos el wallpaper del usuario desde la base de datos.
	    if (idUsuario != -1) {
	        wallpaperSeleccionado = gestorBD.cargarWallpaper(idUsuario);
	        
	        if (wallpaperSeleccionado == null || wallpaperSeleccionado.isEmpty()) {
	            wallpaperSeleccionado = "Gris original";
	        }
	    }

	    // Guardamos el color de la mascota
	    this.colorMascota = (colorMascota != null)
	            ? colorMascota : new Color(255, 193, 7);

	    EstadoMascota.setColor(this.colorMascota);


		this.setTitle("TAMAGOCHI - Inicio");
		this.setSize(430, 550);
		this.setResizable(false);
		this.setLocationRelativeTo(null);
		this.setDefaultCloseOperation(EXIT_ON_CLOSE);
		
		// Guardamos el estado de la mascota al cerrar la ventana
		this.addWindowListener(new WindowAdapter() {

		    @Override
		    public void windowClosing(WindowEvent e) {
		        guardarEstado();
		        detenerHilos();
		    }
		});
		
		hiloenergia = new Hiloenergia();
		hilofelicidad = new Hilofelicidad();

		// Creación de los paneles
		JPanel panelPrincipal = new JPanel(new BorderLayout());
		JPanel panelCentro = new JPanel(new BorderLayout(0, 10));
		JPanel panelBotones = new JPanel(new GridLayout(1, 3, 10, 10));
		panelBotones.setPreferredSize(new Dimension(0, 75));
		panelBotones.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

		JPanel panelInfo = new JPanel(new GridLayout(3, 1, 0, 10));

		panelInfo.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createTitledBorder(""),
				BorderFactory.createEmptyBorder(10, 10, 10, 10)));

		panelInfo.add(crearFila("Hambre", "resources/images/fotos/POLLO.png", EstadoMascota.getHambre(), new Color(255, 152, 0), barrahambre));
		panelInfo.add(crearFila("Energia", "resources/images/fotos/RAYO.png", EstadoMascota.getEnergia(), new Color(76, 175, 80), barraenergia));
		panelInfo.add(crearFila("Felicidad", "resources/images/fotos/CORAZON.png", EstadoMascota.getFelicidad(), new Color(63, 143, 208), barrafelicidad));

		panelTamagotchi.setBorder(BorderFactory.createTitledBorder("Estado"));
		imagenMascota = new JLabel("", SwingConstants.CENTER);
		imagenMascota.setPreferredSize(new Dimension(200, 180));
		imagenMascota.setOpaque(true);
		imagenMascota.setBackground(new Color(235, 235, 235));
		

		// Globo de texto encima de la mascota (como el ÑAM de Comida)
		imagenMascota.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));
		globoSaludo = new JLabel("");
		globoSaludo.setOpaque(false);
		imagenMascota.add(globoSaludo);

		JLabel zonaMascota = new JLabel();
		zonaMascota.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));
		zonaMascota.setOpaque(true);
		zonaMascota.setHorizontalAlignment(SwingConstants.CENTER);
		zonaMascota.setVerticalAlignment(SwingConstants.CENTER);

		zonaMascota.add(imagenMascota);
		panelTamagotchi.add(zonaMascota, BorderLayout.CENTER);
		// Aplicamos el wallpaper que tenía guardado el usuario.
		//ChatGPT Así se aplicará el fondo cuando la zona tenga dimensiones y no antes.
		zonaMascota.addComponentListener(new java.awt.event.ComponentAdapter() {

		    @Override
		    public void componentResized(java.awt.event.ComponentEvent e) {
		        aplicarWallpaper(zonaMascota, wallpaperSeleccionado);
		    }
		});
		
		// Creación de botones
		btnalimentar = new BotonRedondo("ALIMENTAR", new Color(76, 175, 80), new Color(46, 125, 50));
		btnalimentar.setToolTipText("COMIDA");
		btnjugar = new BotonRedondo("JUGAR", new Color(63, 143, 208), new Color(31, 92, 143));
		btnjugar.setToolTipText("JUGAR");
		btndormir = new BotonRedondo("DORMIR", new Color(255, 193, 7), new Color(199, 145, 0));
		btndormir.setToolTipText("DORMIR");

		panelBotones.add(btnalimentar);
		panelBotones.add(btnjugar);
		panelBotones.add(btndormir);

		BotonCircular botonpercha = new BotonCircular("resources/images/fotos/PERCHA.png", 30);
		botonpercha.setToolTipText("Percha");
		BotonCircular botonusuario = new BotonCircular("resources/images/fotos/USUARIO.png", 30);
		botonusuario.setToolTipText("Cambiar usuario");
		BotonCircular botonranking = new BotonCircular("resources/images/fotos/COPA.png", 40);
		botonranking.setToolTipText("Ranking");
		BotonCircular botonWallpaper = new BotonCircular("resources/images/fotos/wallpaper.png", 30);
		botonWallpaper.setToolTipText("Cambiar wallpaper");

		//BotonDeMusica
		btnmusica = new BotonCircular("resources/images/fotos/MUSICA.png", 30);
		
		btnmusica.setToolTipText("Volumen música");
		
		// Panel izquierdo: usuario + percha + fondo
		JPanel zonabotonIzq = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
		zonabotonIzq.add(botonusuario);
		zonabotonIzq.add(botonpercha);
		zonabotonIzq.add(botonWallpaper);
		
		// Panel derecho: ranking
		JPanel zonabotonDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
		zonabotonDer.add(btnmusica);
		zonabotonDer.add(botonranking);

		// Panel de botones que contiene ambos lados
		JPanel zonabotones = new JPanel(new BorderLayout());
		zonabotones.add(zonabotonIzq, BorderLayout.WEST);
		zonabotones.add(zonabotonDer, BorderLayout.EAST);
		panelTamagotchi.add(zonabotones, BorderLayout.NORTH);

		// Listeners de botones superiores
		botonusuario.addActionListener(e -> cambiarUsuario());
		botonranking.addActionListener(e -> abrirRanking());
		botonpercha.addActionListener(e -> iraPercha());
		btnalimentar.addActionListener(e -> irAComida());
		btnjugar.addActionListener(e -> irAJuegos());
		
		// Opciones de fondos
		String[] fondos = {
		    "Gris original",
		    "Playa",
		    "Ciudad",
		    "Sala",
		    "Atardecer"
		};
		
		
		// Listener del botón Wallpaper
		botonWallpaper.addActionListener(e -> {

			// Creamos un selector con el fondo actual seleccionado.
		    JComboBox<String> comboFondos = new JComboBox<>(fondos);
		 // Seleccionamos automáticamente el último wallpaper utilizado.
		    comboFondos.setSelectedItem(wallpaperSeleccionado);
			
		    //ChatGPT para mostrar una ventana para eleguir el wallpaper
		    int opcion = JOptionPane.showConfirmDialog(
		        this,
		        comboFondos,
		        "Elige tu wallpaper",
		        JOptionPane.OK_CANCEL_OPTION,
		        JOptionPane.PLAIN_MESSAGE
		    );

		    if (opcion == JOptionPane.OK_OPTION) {

		        // Recuperamos el fondo seleccionado.
		        wallpaperSeleccionado = (String) comboFondos.getSelectedItem();
		        
		        aplicarWallpaper(zonaMascota, wallpaperSeleccionado);


		        // Guardamos el wallpaper en la base de datos.
		        if (idUsuario != -1) {
		            gestorBD.guardarWallpaper(idUsuario, wallpaperSeleccionado);
		        }
		        
		    }
		});

		panelCentro.add(panelTamagotchi, BorderLayout.CENTER);
		panelCentro.add(panelInfo, BorderLayout.SOUTH);

		//Mouse listener para el tamagochi
		imagenMascota.setCursor(new Cursor(Cursor.HAND_CURSOR));
		imagenMascota.addMouseListener(new MouseAdapter() {
			
			 @Override
			public void mouseEntered(MouseEvent e) {
				// TODO Auto-generated method stub
				 if (hiloenergia.isDormido()) {
			            mostrarGlobo("Zzz... (Está durmiendo)");
			        } else {
			            mostrarGlobo("¡Holaaa! ¿Qué tal?");
			        }
	
			}
			 
			 @Override
			public void mouseExited(MouseEvent e) {
				// TODO Auto-generated method stub
				 globoSaludo.setText("");
				 globoSaludo.setOpaque(false);
				 globoSaludo.setBorder(null);
				 imagenMascota.repaint();
			}
		});
		
		// Oscurecedor de pantalla
		oscurecedor = new PanelOscuro(90);
		oscurecedor.setVisible(false);

		JLayeredPane capas = new JLayeredPane();
		capas.setLayout(null);
		capas.add(panelCentro, Integer.valueOf(0));
		capas.add(oscurecedor, Integer.valueOf(1));

		capas.addComponentListener(new java.awt.event.ComponentAdapter() {
			@Override
			public void componentResized(java.awt.event.ComponentEvent e) {
				panelCentro.setBounds(0, 0, capas.getWidth(), capas.getHeight());
				oscurecedor.setBounds(0, 0, capas.getWidth(), capas.getHeight());
			}
		});

		// Listener del botón dormir
		ActionListener listenerDormir = new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				if (hiloenergia.isDormido()) {
					hiloenergia.despertar();
					oscurecedor.setVisible(false);
					btndormir.setText("DORMIR");
					btndormir.setToolTipText("DORMIR");
					btnalimentar.setEnabled(true);
					btnjugar.setEnabled(true);
					mostrarMascota();
				} else {
					if (EstadoMascota.getEnergia() >= 100) {
						JOptionPane.showMessageDialog(
								Inicio.this,
								"Tu mascota ya tiene la energía al máximo.");
						return;
					}
					btnalimentar.setEnabled(false);
					btnjugar.setEnabled(false);
					hiloenergia.dormir();
					oscurecedor.setVisible(true);
					btndormir.setText("DESPERTAR");
					btndormir.setToolTipText("DESPERTAR");
					mostrarMascota();
				}
			}
		};

		btndormir.addActionListener(listenerDormir);

		//Listener del boton musica
		btnmusica.addActionListener(e -> new VentanaMusica(this, Musica.getInstance()).setVisible(true));
		panelPrincipal.add(capas, BorderLayout.CENTER);
		panelPrincipal.add(panelBotones, BorderLayout.SOUTH);
		this.add(panelPrincipal);
		
		// Si hay logros nuevos, mostramos la notificación al abrir Inicio.
		if (logrosNuevos != null && !logrosNuevos.isEmpty()) {
		    SwingUtilities.invokeLater(() -> mostrarLogros(logrosNuevos));
		}
		
		mostrarMascota();
		hiloenergia.arrancarSiHaceFalta();
		hilofelicidad.start();
		hiloinactividad = new Hiloinactividad();
		hiloinactividad.start();
		Musica.getInstance().reproducir();
		
		if (EstadoMascota.getEnergia() <= 0) {
			SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
					this,
					"Tu mascota se ha quedado sin energía.\nNecesita dormir o comer.",
					"Sin energía",
					JOptionPane.WARNING_MESSAGE));
			btnjugar.setEnabled(false);
		}
	}
	
	// Muestra una ventana por cada logro conseguido.
	private void mostrarLogros(List<String> logrosNuevos) {

	    for (String logro : logrosNuevos) {

	        // Elegimos la imagen correspondiente al logro.
	        String rutaImagen;
	        String mensaje;
	        Color colorMedalla;


	        switch (logro) {

	            case "Bronce":
	            	rutaImagen = "resources/images/medallas/bronce.png";
	                mensaje = "Has conseguido 100 puntos.";
	                colorMedalla = new Color(166, 105, 65);
	                break;

	            case "Plata":
	                rutaImagen = "resources/images/medallas/plata.png";
	                mensaje = "Has conseguido 200 puntos.";
	                colorMedalla = new Color(150, 150, 150);
	                break;

	            case "Oro":
	                rutaImagen = "resources/images/medallas/oro.png";
	                mensaje = "Has conseguido 500 puntos.";
	                colorMedalla = new Color(190, 145, 30);
	                break;

	            case "Diamante":
	                rutaImagen = "resources/images/medallas/diamante.png";
	                mensaje = "Has conseguido 1000 puntos.";
	                colorMedalla = new Color(35, 155, 190);
	                break;

	            default:
	                rutaImagen = "resources/images/medallas/bronce.png";
	                mensaje = "¡Has conseguido un nuevo logro!";
	                colorMedalla = Color.GRAY;
	                break;
	        }
	        
	        // Panel exterior con el color de la medalla.
	        JPanel panelExterior = new JPanel(new BorderLayout());
	        panelExterior.setBackground(colorMedalla);
	        panelExterior.setBorder(
	            BorderFactory.createEmptyBorder(5, 5, 5, 5)
	        );

	        // Panel principal de la ventana.
	        JPanel panelLogro = new JPanel(new BorderLayout(15, 0));
	        panelLogro.setBackground(Color.WHITE);

	        // Tamaño de la ventana rectangular.
	        panelLogro.setPreferredSize(new Dimension(350, 105));

	        // Añadimos un pequeño margen.
	        panelLogro.setBorder(
	            BorderFactory.createEmptyBorder(10, 15, 10, 15)
	        );

	        // Cargamos la imagen de la medalla.
	        ImageIcon iconoOriginal = new ImageIcon(rutaImagen);

	        // Ajustamos el tamaño de la imagen CHATGPT
	        Image imagen = iconoOriginal.getImage().getScaledInstance(
	            75, 75, Image.SCALE_SMOOTH
	        );

	        JLabel medalla = new JLabel(new ImageIcon(imagen));

	        // Colocamos la medalla a la izquierda.
	        panelLogro.add(medalla, BorderLayout.WEST);

	        // Panel que contiene los textos.
	        JPanel panelTexto = new JPanel(new GridLayout(3, 1, 2, 2));
	        panelTexto.setBackground(Color.WHITE);

	        // Título.
	        JLabel titulo = new JLabel("¡Nuevo logro desbloqueado!");
	        titulo.setFont(new Font("Arial", Font.BOLD, 15));
	        titulo.setForeground(colorMedalla);

	        // Nombre del logro.
	        JLabel nombre = new JLabel(logro);
	        nombre.setFont(new Font("Arial", Font.BOLD, 17));
	        nombre.setForeground(colorMedalla);

	        // Mensaje.
	        JLabel textoMensaje = new JLabel(mensaje);
	        textoMensaje.setFont(new Font("Arial", Font.PLAIN, 12));
	        textoMensaje.setForeground(colorMedalla);

	        panelTexto.add(titulo);
	        panelTexto.add(nombre);
	        panelTexto.add(textoMensaje);

	        // Colocamos los textos a la derecha.
	        panelLogro.add(panelTexto, BorderLayout.CENTER);
	        
	        // Añadimos el panel blanco al panel exterior.
	        panelExterior.add(panelLogro, BorderLayout.CENTER);

	        // Mostramos la notificación.
	        JOptionPane.showMessageDialog(
	            this,
	            panelLogro,
	            "¡Has conseguido un nuevo logro!",
	            JOptionPane.PLAIN_MESSAGE
	        );
	    }
	}	
	//Guarda el estado actual de la mascota en la base de datos
	private void guardarEstado() {
	    //Se comprueba que hay un usuario identificado
	    if (idUsuario != -1) {
	        // Actualizamos el color de la mascota
	        EstadoMascota.setColor(colorMascota);
	        // Guardamos los datos en la base de datos
	        gestorBD.guardarMascota(idUsuario);
	     // Guardamos también el wallpaper seleccionado.
	        gestorBD.guardarWallpaper(idUsuario, wallpaperSeleccionado);
	    }
	}

	private void mostrarMascota() {
		ImageIcon icono = EstadoMascota.componerMascota(200, 180);
		if (icono == null) {
			imagenMascota.setIcon(null);
			imagenMascota.setText("falta imagen de mascota");
			return;
		}
		if (hiloenergia.isDormido()) {
			ImageIcon antifaz = new ImageIcon("resources/images/fotos/antifaz_dormir.png");
			if (antifaz.getIconWidth() > 0) {
				int iw = icono.getIconWidth();
				int ih = icono.getIconHeight();

				//248-250 IA Claude
				BufferedImage conAntifaz = new BufferedImage(iw, ih, BufferedImage.TYPE_INT_ARGB);
				Graphics2D g = conAntifaz.createGraphics();
				g.drawImage(icono.getImage(), 0, 0, null);

				int aw = (int) (iw * 0.64);
				int ah = antifaz.getIconHeight() * aw / antifaz.getIconWidth();
				int x = (iw - aw) / 2;
				int y = (int) (ih * 0.49) - ah / 2;
				g.drawImage(antifaz.getImage(), x, y, aw, ah, null);
				g.dispose();

				icono = new ImageIcon(conAntifaz);
			}
		}
		imagenMascota.setIcon(icono);
		imagenMascota.setText("");
	}
	
	// Aplicar el wallpaper seleccionado.
	private void aplicarWallpaper(JLabel zonaMascota, String fondo) {

	    switch (fondo) {

	        case "Gris original":
	            zonaMascota.setIcon(null);
	            zonaMascota.setBackground(new Color(235, 235, 235));
	            break;

	        case "Playa":
	            ponerImagenFondo(zonaMascota, "resources/images/fondos/playa.png");
	            break;

	        case "Ciudad":
	            ponerImagenFondo(zonaMascota, "resources/images/fondos/ciudad.png");
	            break;

	        case "Sala":
	            ponerImagenFondo(zonaMascota, "resources/images/fondos/sala.png");
	            break;

	        case "Atardecer":
	            ponerImagenFondo(zonaMascota, "resources/images/fondos/atardecer.png");
	            break;

	        default:
	            zonaMascota.setIcon(null);
	            zonaMascota.setBackground(new Color(235, 235, 235));
	            break;
	    }
	}

	// Cargar y adaptar la imagen al tamaño de la zona de la mascota.
	private void ponerImagenFondo(JLabel zonaMascota, String ruta) {

	    Image imagen = new ImageIcon(ruta).getImage();
	    
	    int ancho = zonaMascota.getWidth();
	    int alto = zonaMascota.getHeight();
	    
	    // Comprobamos que la zona tenga dimensiones.
	    if (ancho <= 0 || alto <= 0) {
	        return;
	    }
	    if (imagen.getWidth(null) <= 0 || imagen.getHeight(null) <= 0) {
	        return;
	    }
	    
	    //Con Chatgpt para cambiar el tamaño de la imagen y se adapte a la zona (centralizada)
	    // Calculamos el tamaño necesario para cubrir toda la zona.
	    double escala = Math.max(
	        (double) ancho / imagen.getWidth(null),
	        (double) alto / imagen.getHeight(null)
	    );

	    int nuevoAncho = (int) (imagen.getWidth(null) * escala);
	    int nuevoAlto = (int) (imagen.getHeight(null) * escala);

	    // Creamos una imagen del tamaño exacto de la zona.
	    BufferedImage fondo = new BufferedImage(
	        ancho, alto, BufferedImage.TYPE_INT_ARGB
	    );

	    Graphics2D g = fondo.createGraphics();

	    // Dibujamos la imagen escalada en el centro.
	    int x = (ancho - nuevoAncho) / 2;
	    int y = (alto - nuevoAlto) / 2;

	    g.drawImage(imagen, x, y, nuevoAncho, nuevoAlto, null);
	    g.dispose();

	    // Colocamos el wallpaper.
	    zonaMascota.setHorizontalAlignment(SwingConstants.CENTER);
	    zonaMascota.setVerticalAlignment(SwingConstants.CENTER);
	    zonaMascota.setIcon(new ImageIcon(fondo));
	}

	private JPanel crearFila(String texto, String rutaIcono, int valor, Color color, JProgressBar barra) {
		Image img = new ImageIcon(rutaIcono).getImage().getScaledInstance(25, 25, Image.SCALE_SMOOTH);
		JLabel etiqueta = new JLabel(texto, new ImageIcon(img), JLabel.LEFT);
		etiqueta.setHorizontalTextPosition(JLabel.LEFT);
		etiqueta.setPreferredSize(new Dimension(120, 0));

		barra.setValue(valor);
		barra.setForeground(color);
		barra.setStringPainted(true);
		barra.setString(valor + " / 100");

		JPanel fila = new JPanel(new BorderLayout(10, 0));
		fila.add(etiqueta, BorderLayout.WEST);
		fila.add(barra, BorderLayout.CENTER);
		return fila;
	}

	private void detenerHilos() {
		if (hiloenergia != null) hiloenergia.interrupt();
		if (hilofelicidad != null) hilofelicidad.interrupt();
		if (hiloinactividad != null) hiloinactividad.interrupt();
	}

	private void irAComida() {
		if (EstadoMascota.getHambre() >= 100) {
			JOptionPane.showMessageDialog(
					this,
					"Tu mascota está llena, no tiene hambre ahora mismo.",
					"Sin hambre",
					JOptionPane.INFORMATION_MESSAGE);
			return;
		}
		guardarEstado();
		detenerHilos();
		new Comida(idUsuario).setVisible(true);
		this.dispose();
	}

	// Pasa el color actual guardado en Inicio a la pantalla JuegosClase
	private void irAJuegos() {
		boolean sinEnergia = EstadoMascota.getEnergia() <= 0;
		boolean muchaHambre = EstadoMascota.getHambre() <= 0;

		if (sinEnergia && muchaHambre) {
			JOptionPane.showMessageDialog(
					this,
					"Tu mascota no tiene energía y además está hambrienta.\nDebe comer antes de hacer nada más.",
					"Sin energía y con hambre",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (muchaHambre) {
			JOptionPane.showMessageDialog(
					this,
					"Tu mascota tiene mucha hambre, por eso no puede jugar.\nHay que darle de comer.",
					"Hambre",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (sinEnergia) {
			JOptionPane.showMessageDialog(
					this,
					"No tienes energía, por eso no puedes jugar.\nDeja que tu mascota duerma para recuperarla.",
					"Sin energía",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		
		guardarEstado();
		detenerHilos();
		EstadoMascota.registrarActividadJuego();
		new JuegosClase(this, this.colorMascota, this.idUsuario).setVisible(true);
		this.dispose();
	}

	private void cambiarUsuario() {
		guardarEstado();
		detenerHilos();
		new PrimeraVentana().setVisible(true);
		this.dispose();
	}

	private void iraPercha() {
		guardarEstado();
		detenerHilos();
		new Percha(this.colorMascota, idUsuario).setVisible(true);
		this.dispose();
	}
	
	private void abrirRanking() {
		Ranking ranking = new Ranking(this);
		ranking.setVisible(true);
	}
	
	private void mostrarGlobo(String texto) {
	    globoSaludo.setText(texto);
	    globoSaludo.setBackground(Color.white);
	    globoSaludo.setOpaque(true);
	    globoSaludo.setBorder(BorderFactory.createCompoundBorder(
	            BorderFactory.createLineBorder(Color.BLACK, 1),
	            BorderFactory.createEmptyBorder(2, 6, 2, 6)));
	}

	public void setColorSeleccionado(Color colorMascota) {
		this.colorMascota = colorMascota;
		// Actualizamos el color en el estado de la mascota
	    EstadoMascota.setColor(colorMascota);
		panelTamagotchi.setBackground(colorMascota);
		mostrarMascota();
		panelTamagotchi.repaint();
		// Guardamos el nuevo color
	    guardarEstado();
	}

	public class Hiloenergia extends Thread {
		private volatile boolean dormido = false;
		private int ticksSueno = 0;
		
		private void despertarPorEnergia() {
			despertar();
			SwingUtilities.invokeLater(() -> {
				oscurecedor.setVisible(false);
				btndormir.setText("DORMIR");
				btndormir.setToolTipText("DORMIR");
				btnalimentar.setEnabled(true);
				btnjugar.setEnabled(true);
				mostrarMascota();
			});
		}
		 
		public synchronized void arrancarSiHaceFalta() {
			if (!isAlive()) {
				dormido = false;
				start();
			}
		}

		public synchronized void dormir() {
			dormido = true;
			notifyAll();
		}

		public synchronized void despertar() {
			dormido = false;
			notifyAll();
		}

		public synchronized boolean isDormido() {
			return dormido;
		}

		@Override
		public void run() {
			while (!isInterrupted()) {
				synchronized (this) {
					while (!dormido && !isInterrupted()) {
						try {
							wait();
						} catch (InterruptedException e) {
							return;
						}
					}
				}

				try {
					Thread.sleep(450);
				} catch (InterruptedException e) {
					return;
				}

				SwingUtilities.invokeLater(() -> {
					int v = Math.min(100, barraenergia.getValue() + 1);
					EstadoMascota.setEnergia(v);
					barraenergia.setValue(v);
					barraenergia.setString(v + " / 100");
					ticksSueno++;
					if (ticksSueno % 5 == 0) { // el hambre baja 1 punto por cada 5 de energía ganada
						int h = Math.max(0, EstadoMascota.getHambre() - 1);
						EstadoMascota.setHambre(h);
						barrahambre.setValue(h);
						barrahambre.setString(h + " / 100");
					}
				});

				if (barraenergia.getValue() >= 99 && isDormido()) {
					despertarPorEnergia();
				}
				
			}
		}
	}

	// Hilo que descarga la felicidad cuando lleva un rato sin jugar
	public class Hilofelicidad extends Thread {
		private static final long TIEMPO_ESPERA_SIN_JUGAR_MS = 45000; // 45 segundos sin jugar antes de empezar a bajar
		private static final long INTERVALO_DESCARGA_MS = 5000;       // baja 1 punto cada 5 segundos

		@Override
		public void run() {
			while (!isInterrupted()) {
				try {
					Thread.sleep(INTERVALO_DESCARGA_MS);
				
				} catch (InterruptedException e) {
					return;
				}

				long sinJugar = System.currentTimeMillis() - EstadoMascota.getUltimoJuego(); //el tiempo de ahora mismo
				if (sinJugar >= TIEMPO_ESPERA_SIN_JUGAR_MS && barrafelicidad.getValue() > 0) {
					SwingUtilities.invokeLater(() -> {
						int v = Math.max(0, barrafelicidad.getValue() - 1);
						EstadoMascota.setFelicidad(v);
						barrafelicidad.setValue(v);
						barrafelicidad.setString(v + " / 100");
					});
				}
			}
		}
	}
	
	public class Hiloinactividad extends Thread {
		private static final long TIEMPO_ESPERA_SIN_JUGAR_MS = 45000; // 45 s sin jugar antes de empezar a bajar
		private static final long INTERVALO_DESCARGA_MS = 5000;       // baja 1 punto cada 5 s

		@Override
		public void run() {
			while (!isInterrupted()) {
				try {
					Thread.sleep(INTERVALO_DESCARGA_MS);
				} catch (InterruptedException e) {
					return;
				}

				long sinJugar = System.currentTimeMillis() - EstadoMascota.getUltimoJuego();
				boolean durmiendo = hiloenergia.isDormido();

				if (!durmiendo && sinJugar >= TIEMPO_ESPERA_SIN_JUGAR_MS) {
					SwingUtilities.invokeLater(() -> {
						int energiaAnterior = EstadoMascota.getEnergia();

						int e = Math.max(0, energiaAnterior - 1);
						EstadoMascota.setEnergia(e);
						barraenergia.setValue(e);
						barraenergia.setString(e + " / 100");

						int h = Math.max(0, EstadoMascota.getHambre() - 1);
						EstadoMascota.setHambre(h);
						barrahambre.setValue(h);
						barrahambre.setString(h + " / 100");
						
						// Aviso solo en el momento en que la energía llega a 0
						if (energiaAnterior > 0 && e == 0) {
							JOptionPane.showMessageDialog(
									Inicio.this,
									"Tu mascota se ha quedado sin energía.\nNecesita dormir o comer.",
									"Sin energía",
									JOptionPane.WARNING_MESSAGE);
						}
					});
				}
			}
		}
	}
}