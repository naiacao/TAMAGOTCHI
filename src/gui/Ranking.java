package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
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
		this.setSize(400, 600);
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
		JPanel panelBuscador = new JPanel(new BorderLayout(5, 5));
		panelBuscador.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

		JLabel labelBuscar = new JLabel("Jugador: ");
		JTextField campoBusqueda = new JTextField();
		JButton botonBuscar = new JButton("Buscar");

		panelBuscador.add(labelBuscar, BorderLayout.WEST);
		panelBuscador.add(campoBusqueda, BorderLayout.CENTER);
		panelBuscador.add(botonBuscar, BorderLayout.EAST);
		panelTabla.add(panelBuscador, BorderLayout.NORTH);

		// Botón y tecla Enter: buscan el jugador y lo marcan en la tabla
		botonBuscar.addActionListener(e -> buscarJugador(tabla, campoBusqueda.getText()));
		campoBusqueda.addActionListener(e -> buscarJugador(tabla, campoBusqueda.getText()));

		panelTabla.add(scrollPane, BorderLayout.CENTER);

		// Botón que abre la ventana de estadísticas (usa Collections sobre la lista del ranking)
		JButton botonEstadisticas = new JButton("Estadísticas de jugadores");
		botonEstadisticas.setCursor(new Cursor(Cursor.HAND_CURSOR));
		botonEstadisticas.setToolTipText("Resumen, orden y jugador al azar");
		botonEstadisticas.addActionListener(e -> new Estadisticas(this, datosRanking).setVisible(true));

		JPanel panelEstadisticas = new JPanel(new BorderLayout());
		panelEstadisticas.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
		panelEstadisticas.add(botonEstadisticas, BorderLayout.CENTER);
		panelTabla.add(panelEstadisticas, BorderLayout.SOUTH);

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
}