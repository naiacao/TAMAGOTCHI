package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import db.GestorBD;
import domain.ModeloTablaRanking;

public class Ranking extends JDialog {

	private static final long serialVersionUID = 1L;

	public Ranking(JFrame inicio) {
		super(inicio, "Tamagochi - Ranking", true); // lo de true, hace que se bloquee la ventana principal, en este caso no nos dejaría usar
		// la de inicio mientras tenemos el ranking abierto.
		this.setResizable(false);
		this.setSize(400, 580);
		this.setLocationRelativeTo(inicio);
		this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		// Creación de los paneles
		JPanel panelPrincipal = new JPanel(new BorderLayout());
		JPanel panelPodio = new JPanel(new BorderLayout());
		JPanel panelTabla = new JPanel(new BorderLayout());

		// Añadir la imagen del podio
		ImageIcon imagenPodio = new ImageIcon("resources/images/fotos/podio.png");
		JLabel labelImagen = new JLabel("");
		labelImagen.setIcon(imagenPodio);
		labelImagen.setHorizontalAlignment(SwingConstants.CENTER);
		labelImagen.setVerticalAlignment(SwingConstants.CENTER);
		panelPodio.add(labelImagen, BorderLayout.CENTER);
		panelPodio.setPreferredSize(new Dimension(400, 220));
		panelPrincipal.add(panelPodio, BorderLayout.NORTH);

		// Obtenemos los datos del ranking de la base de datos.
		GestorBD gestorBD = new GestorBD();
		List<Object[]> datosRanking = gestorBD.obtenerRanking();

		// Creación de la tabla
		JTable tabla = new JTable(new ModeloTablaRanking(datosRanking));
		tabla.setRowHeight(35);
		tabla.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

		// Creación del ScrollPane
		JScrollPane scrollPane = new JScrollPane(tabla);

		// Primera línea: buscador
		JPanel panelBuscador = new JPanel(new BorderLayout(5, 5));
		panelBuscador.setBorder(BorderFactory.createEmptyBorder(5, 5, 0, 5));

		JLabel labelBuscar = new JLabel("Jugador: ");
		JTextField campoBusqueda = new JTextField();
		JButton botonBuscar = new JButton("Buscar");

		panelBuscador.add(labelBuscar, BorderLayout.WEST);
		panelBuscador.add(campoBusqueda, BorderLayout.CENTER);
		panelBuscador.add(botonBuscar, BorderLayout.EAST);

		// Botón y tecla Enter: buscan el jugador y lo marcan en la tabla
		botonBuscar.addActionListener(e -> buscarJugador(tabla, campoBusqueda.getText()));
		campoBusqueda.addActionListener(e -> buscarJugador(tabla, campoBusqueda.getText()));

		//desplegable para ordenar
		JPanel panelOrden = new JPanel(new BorderLayout(5, 5));
		panelOrden.setBorder(BorderFactory.createEmptyBorder(0, 5, 5, 5));

		String[] criterios = { "Nombre A-Z", "Nombre Z-A", "Más puntos", "Menos puntos" };
		JComboBox<String> comboOrden = new JComboBox<>(criterios);
		comboOrden.setSelectedItem("Más puntos"); // la base de datos ya devuelve el ranking de más a menos puntos

		// Al cambiar la opción, ordenamos la lista con Collections y volvemos a cargar la tabla
		comboOrden.addActionListener(e -> {
			ordenar(datosRanking, (String) comboOrden.getSelectedItem());
			tabla.setModel(new ModeloTablaRanking(datosRanking));
		});

		panelOrden.add(new JLabel("Ordenar por: "), BorderLayout.WEST);
		panelOrden.add(comboOrden, BorderLayout.CENTER);

		// Las dos líneas juntas en la parte de arriba de la tabla
		JPanel panelArriba = new JPanel(new GridLayout(2, 1));
		panelArriba.add(panelBuscador);
		panelArriba.add(panelOrden);

		panelTabla.add(panelArriba, BorderLayout.NORTH);
		panelTabla.add(scrollPane, BorderLayout.CENTER);

		// Creación del renderizador
		DefaultTableCellRenderer renderizador = new DefaultTableCellRenderer() {

			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
					int row, int column) {
				JLabel resultado = new JLabel(value.toString());
				resultado.setHorizontalAlignment(JLabel.CENTER);
				resultado.setFont(new Font("Monospaced", Font.BOLD, 16));
				resultado.setForeground(Color.BLACK);
				resultado.setBackground(new Color(220, 220, 220));
				resultado.setOpaque(true);

				// La fila encontrada en la búsqueda se marca en amarillo
				if (isSelected) {
					resultado.setBackground(new Color(255, 235, 130));
				}
				return resultado;
			}
		};
		tabla.setDefaultRenderer(Object.class, renderizador);

		// Renderizador de la cabecera
		DefaultTableCellRenderer cabecera = new DefaultTableCellRenderer() {

			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value,
					boolean isSelected, boolean hasFocus, int row, int column) {

				JLabel resultado = new JLabel(value.toString());

				resultado.setHorizontalAlignment(JLabel.CENTER);
				resultado.setFont(new Font("Monospaced", Font.BOLD, 18));
				resultado.setBackground(Color.LIGHT_GRAY);
				resultado.setForeground(Color.BLACK);
				resultado.setOpaque(true);

				// Borde derecho e inferior de cada columna
				resultado.setBorder(BorderFactory.createMatteBorder(
						0, 0, 1, 1, Color.WHITE));

				return resultado;
			}
		};

		tabla.getTableHeader().setDefaultRenderer(cabecera);

		// Altura de la cabecera
		tabla.getTableHeader().setPreferredSize(new Dimension(0, 45));

		// Mostrar las líneas de separación
		tabla.getTableHeader().setReorderingAllowed(false);

		// Añadir panel
		panelPrincipal.add(panelTabla, BorderLayout.CENTER);

		this.add(panelPrincipal);
	}

	//Ordena la lista del ranking con Collections.sort según la opción elegida(MAP)
	//a cada opción del desplegable le corresponde su comparador
	private Map<String, Comparator<Object[]>> comparadores = new HashMap<>();

	private void ordenar(List<Object[]> lista, String criterio) {
		if (comparadores.isEmpty()) {
			comparadores.put("Nombre A-Z", new NombreAscendente());
			comparadores.put("Nombre Z-A", new NombreDescendente());
			comparadores.put("Más puntos", new PuntosDescendente());
			comparadores.put("Menos puntos", new PuntosAscendente());
		}
		Collections.sort(lista, comparadores.get(criterio));
	}

	// Recorre las filas de la tabla y selecciona la primera cuyo jugador contiene el texto
	private void buscarJugador(JTable tabla, String texto) {
		texto = texto.trim().toLowerCase();
		if (texto.isEmpty()) {
			tabla.clearSelection();
			return;
		}
		// Recorremos las filas de la tabla y miramos la columna 1 (JUGADOR)
		for (int i = 0; i < tabla.getRowCount(); i++) {
			String jugador = tabla.getValueAt(i, 1).toString().toLowerCase();
			if (jugador.contains(texto)) {
				tabla.setRowSelectionInterval(i, i); // selecciona la fila
				tabla.scrollRectToVisible(tabla.getCellRect(i, 0, true)); // baja el scroll hasta ella
				return;
			}
		}
		JOptionPane.showMessageDialog(this, "No se ha encontrado ningún jugador con ese nombre.");
	}

	// Comparadores 
	// Cada fila del ranking es {String username, Integer total}
	// compare devuelve negativo si "a" va antes que "b", positivo si va después y 0 si son iguales

	private class NombreAscendente implements Comparator<Object[]> {
		@Override
		public int compare(Object[] a, Object[] b) {
			String nombreA = (String) a[0];
			String nombreB = (String) b[0];
			return nombreA.compareToIgnoreCase(nombreB);
		}
	}

	private class NombreDescendente implements Comparator<Object[]> {
		@Override
		public int compare(Object[] a, Object[] b) {
			String nombreA = (String) a[0];
			String nombreB = (String) b[0];
			return nombreB.compareToIgnoreCase(nombreA);
		}
	}

	private class PuntosAscendente implements Comparator<Object[]> {
		@Override
		public int compare(Object[] a, Object[] b) {
			int puntosA = (int) a[1];
			int puntosB = (int) b[1];
			return puntosA - puntosB;
		}
	}

	private class PuntosDescendente implements Comparator<Object[]> {
		@Override
		public int compare(Object[] a, Object[] b) {
			int puntosA = (int) a[1];
			int puntosB = (int) b[1];
			return puntosB - puntosA;
		}
	}
}