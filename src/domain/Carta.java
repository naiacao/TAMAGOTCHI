package domain;

public class Carta {
	private String nombre;
	private String tema;
	private String rutaImagen;
	private boolean descubierta;
	private boolean emparejada;

	public Carta(String nombre, String tema, String rutaImagen) {
		this.nombre = nombre;
		this.tema = tema;
		this.rutaImagen = rutaImagen;
		this.descubierta = false;
		this.emparejada = false;
	}

	public String getNombre() {
		return nombre;
	}

	public String getTema() {
		return tema;
	}

	public String getRutaImagen() {
		return rutaImagen;
	}

	public boolean isDescubierta() {
		return descubierta;
	}

	public void setDescubierta(boolean descubierta) {
		this.descubierta = descubierta;
	}

	public boolean isEmparejada() {
		return emparejada;
	}

	public void setEmparejada(boolean emparejada) {
		this.emparejada = emparejada;
	}
}