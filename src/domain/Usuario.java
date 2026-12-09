package domain;

public class Usuario {
	
	private int idUsuario;
	private String username;
	private String contrasena;
	
	public Usuario(int idUsuario, String username, String contrasena) {
		super();
		this.idUsuario = idUsuario;
		this.username = username;
		this.contrasena = contrasena;
	}

	public int getIdUsuario() {
		return idUsuario;
	}

	public void setIdUsuario(int idUsuario) {
		this.idUsuario = idUsuario;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getContrasena() {
		return contrasena;
	}

	public void setContrasena(String contrasena) {
		this.contrasena = contrasena;
	}

	@Override
	public String toString() {
		return "Usuario [idUsuario=" + idUsuario + ", username=" + username + "]";
	}
	

}
