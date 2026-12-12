package gui;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

// Ventana que trabaja con la lista de usuarios del ranking usando la clase Collections
public class Estadisticas extends JDialog {

	private static final long serialVersionUID = 1L;

	// Cada fila del ranking es {String username, Integer total}
	private List<Object[]> jugadores;
	private JLabel lblLista = new JLabel();

	public Estadisticas(JDialog padre, List<Object[]> datosRanking) {
		super(padre, "Estadísticas de jugadores", true);
		// Trabajamos con una copia para no alterar el orden del ranking original
		this.jugadores = new ArrayList<>(datosRanking);

		this.setSize(380, 480);
		this.setResizable(false);
		this.setLocationRelativeTo(padre);
		this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		this.setLayout(new BorderLayout(10, 10));

		// --- Resumen de arriba ---
		JLabel lblResumen = new JLabel(crearResumen(), SwingConstants.CENTER);
		lblResumen.setFont(new Font("SansSerif", Font.BOLD, 13));
		lblResumen.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
		this.add(lblResumen, BorderLayout.NORTH);

		// --- Zona central: desplegable para ordenar + texto con la lista ---
		JPanel panelCentro = new JPanel(new BorderLayout(5, 5));
		panelCentro.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

		String[] criterios = { "Nombre A-Z", "Nombre Z-A", "Más puntos", "Menos puntos" };
		JComboBox<String> comboOrden = new JComboBox<>(criterios);
		comboOrden.addActionListener(e -> ordenar((String) comboOrden.getSelectedItem()));

		JPanel panelOrden = new JPanel(new BorderLayout(5, 0));
		panelOrden.add(new JLabel("Ordenar por: "), BorderLayout.WEST);
		panelOrden.add(comboOrden, BorderLayout.CENTER);

		lblLista.setVerticalAlignment(SwingConstants.TOP);
		lblLista.setFont(new Font("SansSerif", Font.PLAIN, 14));
		lblLista.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));

		panelCentro.add(panelOrden, BorderLayout.NORTH);
		panelCentro.add(new JScrollPane(lblLista), BorderLayout.CENTER);
		this.add(panelCentro, BorderLayout.CENTER);

		// --- Botones inferiores ---
		JPanel panelSur = new JPanel(new GridLayout(1, 2, 8, 0));
		panelSur.setBorder(BorderFactory.createEmptyBorder(0, 15, 12, 15));

		JButton btnCerrar = new JButton("Cerrar");
		btnCerrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnCerrar.addActionListener(e -> dispose());

		panelSur.add(btnCerrar);
		this.add(panelSur, BorderLayout.SOUTH);

		// Orden inicial
		ordenar("Nombre A-Z");
	}

	private String crearResumen() {
		if (jugadores.isEmpty()) { // get(0) lanzaría excepción con listas vacías
			return "No hay jugadores todavía";
		}
		// Ordenamos una copia de más a menos puntos: el primero es el líder y el último, el último
		List<Object[]> porPuntos = new ArrayList<>(jugadores);
		Collections.sort(porPuntos, new PuntosDescendente());
		Object[] lider = porPuntos.get(0);
		Object[] ultimo = porPuntos.get(porPuntos.size() - 1);

		int suma = 0;
		for (Object[] j : jugadores) {
			suma += (int) j[1];
		}
		double media = (double) suma / jugadores.size();
		
		// IA CLAUDE para que me ayude a escribir el texto y que quede bonito 
		return "<html><center>Jugadores: " + jugadores.size()
				+ "<br>Líder: " + lider[0] + " (" + lider[1] + " pts)"
				+ "<br>Último: " + ultimo[0] + " (" + ultimo[1] + " pts)"
				+ "<br>Media: " + String.format("%.1f", media) + " pts</center></html>";
	}

	private void ordenar(String criterio) {
		if (criterio.equals("Nombre A-Z")) {
			Collections.sort(jugadores, new NombreAscendente());
		} else if (criterio.equals("Nombre Z-A")) {
			Collections.sort(jugadores, new NombreDescendente());
		} else if (criterio.equals("Más puntos")) {
			Collections.sort(jugadores, new PuntosDescendente());
		} else if (criterio.equals("Menos puntos")) {
			Collections.sort(jugadores, new PuntosAscendente());
		}

		// IA Claude: Escribimos la lista en el JLabel (con HTML), un jugador por línea
		String texto = "<html>";
		for (Object[] j : jugadores) {
			texto = texto + j[0] + "  -  " + j[1] + " pts<br>";
		}
		texto = texto + "</html>";
		lblLista.setText(texto);
	}

	// Comparadores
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