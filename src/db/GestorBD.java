package db;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.logging.Logger;

import domain.EstadoMascota;
import domain.Mascota;
import domain.Usuario;

public class GestorBD {
	
	// Los datos de conexión (url, user, password) se leen de conexion.properties
	private static final Properties CONFIG = new Properties();
	static {
		try (BufferedReader in = new BufferedReader(new InputStreamReader(
				new FileInputStream(System.getProperty("tamagotchi.config", "conexion.properties")),
				StandardCharsets.UTF_8))) {
			in.mark(1);
			if (in.read() != 0xFEFF) { // si no hay BOM, volvemos al principio
				in.reset();
			}
			CONFIG.load(in);
			System.err.println("[DB] Claves leídas de conexion.properties: " + CONFIG.keySet());System.err.println("[DB] Claves leídas de conexion.properties: " + CONFIG.keySet());
		} catch (IOException e) {
			System.err.println("[DB] No se pudo leer conexion.properties: " + e.getMessage());
		}
		if (CONFIG.getProperty("url") == null) {
			System.err.println("[DB] conexion.properties no tiene la línea 'url=...'");
		}
	}

    // Logger para mostrar los errores
    private static Logger logger = Logger.getLogger(GestorBD.class.getName());

    // Solo la usan los métodos de los tests
    private Connection conexion;

    public GestorBD() {
        // ya no abrimos una conexión al crear el objeto
    }

    // Abre una conexión con la base de datos compartida (PostgreSQL en Neon)
    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(
                CONFIG.getProperty("url"),
                CONFIG.getProperty("user"),
                CONFIG.getProperty("password"));
    }

    private Connection getConexion() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            conexion = conectar();
        }
        return conexion;
    }

    //Crear tablas necesarias
    public void crearTablas() {
    	//Tabla usuario
        String sqlUsuario = "CREATE TABLE IF NOT EXISTS USUARIO ("
                + "ID_USUARIO SERIAL PRIMARY KEY, "
                + "USERNAME TEXT NOT NULL UNIQUE, "
                + "CONTRASENA TEXT NOT NULL"
                + ");";
        
        //Tabla mascota
        String sqlMascota = "CREATE TABLE IF NOT EXISTS MASCOTA ("
                + "ID_MASCOTA SERIAL PRIMARY KEY, "
                + "ID_USUARIO INTEGER NOT NULL UNIQUE, "
                + "COLOR_MASCOTA TEXT NOT NULL DEFAULT '#FFC107', "
                + "GORRO TEXT DEFAULT NULL, "
                + "HAMBRE INTEGER NOT NULL DEFAULT 100 "
                + "CHECK(HAMBRE BETWEEN 0 AND 100), "
                + "ENERGIA INTEGER NOT NULL DEFAULT 100 "
                + "CHECK(ENERGIA BETWEEN 0 AND 100), "
                + "FELICIDAD INTEGER NOT NULL DEFAULT 0 "
                + "CHECK(FELICIDAD BETWEEN 0 AND 100), "
                + "FECHA_CREACION TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY(ID_USUARIO) REFERENCES USUARIO(ID_USUARIO) ON DELETE CASCADE"
                + ");";
        
        //Tabla puntuacion
        String sqlPuntuacion = "CREATE TABLE IF NOT EXISTS PUNTUACION ("
                + "ID_PUNTUACION SERIAL PRIMARY KEY, "
                + "ID_MASCOTA INTEGER NOT NULL, "
                + "JUEGO TEXT NOT NULL, "
                + "PUNTOS INTEGER NOT NULL CHECK(PUNTOS >= 0), "
                + "FECHA TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY(ID_MASCOTA) REFERENCES MASCOTA(ID_MASCOTA) ON DELETE CASCADE"
                + ");";
        
        //Tabla cartas
        String sqlCarta = "CREATE TABLE IF NOT EXISTS CARTA ("
        		+ "ID_CARTA SERIAL PRIMARY KEY, "
        		+ "TEMA TEXT NOT NULL, "
        		+ "NOMBRE TEXT NOT NULL, "
        		+ "RUTA_CARTA TEXT NOT NULL "
        		+ ");";
    
        
        try (Connection con = conectar();
             Statement stmt = con.createStatement()) {
            
            //Ejecutar las sentencias de creación de las tablas
            stmt.execute(sqlUsuario);
            stmt.execute(sqlMascota);
            stmt.execute(sqlPuntuacion);
            stmt.execute(sqlCarta);
            insertarCartasIniciales();
            
        } catch (SQLException e) {
            System.err.format("[DB] Error al crear tablas: %s\n", e.getMessage());
        }
    }
    
    // los temas de las cartas
    public void insertarCartasIniciales() {
		// TODO Auto-generated method stub
    	
    	String sqlComprobar = "SELECT COUNT(*) FROM CARTA";
    	
    	try (Connection con = conectar()) {
    		try (PreparedStatement ps = con.prepareStatement(sqlComprobar)) {
    			try(ResultSet rs = ps.executeQuery()) {
    				if(rs.next() && rs.getInt(1) > 0) {
    					return;
    				}
    			}
    		}
    		
    		String[][] datos = {
                    // Tema 1: Comida
                    {"Comida", "Pizza", "resources/images/comida/Pizza.png"},
                    {"Comida", "Brocoli", "resources/images/comida/Brocoli.png"},
                    {"Comida", "Hamburguesa", "resources/images/comida/Hamburguesa.png"},
                    {"Comida", "Manzana", "resources/images/comida/Manzana.png"},
                    {"Comida", "Helado", "resources/images/comida/Helado.png"},
                    {"Comida", "Sandia", "resources/images/comida/Sandia.png"},
                    {"Comida", "Agua", "resources/images/comida/Agua.png"},
                    {"Comida", "Cerveza", "resources/images/comida/Cerveza.png"},
                    {"Comida", "Chocolate", "resources/images/comida/Chocolate.png"},
                    {"Comida", "Zumo", "resources/images/comida/Zumo.png"},
                    {"Comida", "Platano", "resources/images/comida/Platano.png"},
                    {"Comida", "Esparragos", "resources/images/comida/Esparragos.png"},
                    {"Comida", "Huevo", "resources/images/comida/Huevo.png"},
                    {"Comida", "Nachos", "resources/images/comida/Nachos.png"},
                    {"Comida", "Kebab", "resources/images/comida/Kebab.png"},

                    // Tema 2: Gorros
                    {"Gorros", "Gorro 1", "resources/images/gorros/gorro1.png"},
                    {"Gorros", "Gorro 2", "resources/images/gorros/gorro2.png"},
                    {"Gorros", "Gorro 3", "resources/images/gorros/gorro3.png"},
                    {"Gorros", "Gorro 4", "resources/images/gorros/gorro4.png"},
                    {"Gorros", "Gorro 5", "resources/images/gorros/gorro5.png"},
                    {"Gorros", "Gorro 6", "resources/images/gorros/gorro6.png"},
                    {"Gorros", "Gorro 7", "resources/images/gorros/gorro7.png"},
                    {"Gorros", "Gorro 8", "resources/images/gorros/gorro8.png"},
                    {"Gorros", "Gorro 9", "resources/images/gorros/gorro9.png"},

                    // Tema 3: Mascotas
                    {"Mascotas", "Rojo", "resources/images/fotos/Rojo.png"},
                    {"Mascotas", "Azul", "resources/images/fotos/Azul.png"},
                    {"Mascotas", "Verde", "resources/images/fotos/Verde.png"},
                    {"Mascotas", "Amarillo", "resources/images/fotos/Amarillo.png"},
                    {"Mascotas", "Morado", "resources/images/fotos/Morado.png"},
                    {"Mascotas", "Rosa", "resources/images/fotos/Rosa.png"},
                    {"Mascotas", "Blanco", "resources/images/fotos/Blanco.png"},
                    {"Mascotas", "Mentoso", "resources/images/fotos/Mentoso.png"},
                    {"Mascotas", "Naranja", "resources/images/fotos/Naranja.png"},
                    {"Mascotas", "Negro", "resources/images/fotos/Negro.png"},
                };
    		
    		String sqlInsertar = "INSERT INTO CARTA (TEMA, NOMBRE, RUTA_CARTA) VALUES (?, ?, ?)";
    		con.setAutoCommit(false);
    		
    		try(PreparedStatement ps = con.prepareStatement(sqlInsertar)) {
    			for (String[] fila : datos) {
                    ps.setString(1, fila[0]);
                    ps.setString(2, fila[1]);
                    ps.setString(3, fila[2]);
                    ps.executeUpdate();
                }

                con.commit();
                
    		} catch (SQLException e) {
                con.rollback();
                logger.warning("No se pudieron insertar las cartas iniciales: " + e.getMessage());
            }

        } catch (SQLException e) {
            logger.severe("Error al conectar para insertar cartas: " + e.getMessage());
        }
    }
    
 // Conseguir todas las cartas de un tema
    public List<String[]> obtenerCartasPorTema(String tema) {

        List<String[]> cartas = new ArrayList<>();

        String sql = "SELECT NOMBRE, RUTA_CARTA FROM CARTA WHERE TEMA = ?";

        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, tema);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    String nombre = rs.getString("NOMBRE");
                    String ruta = rs.getString("RUTA_CARTA");
                    cartas.add(new String[]{nombre, ruta});
                }
            }

        } catch (SQLException e) {
            logger.severe("Error al obtener las cartas del tema: " + e.getMessage());
        }

        return cartas;
    }
    		


	//Registrar un usuario y crear su mascota (true = se ha registrado correctamente)
    public boolean registrarUsuario(String username, String contrasena) {

        String sqlUsuario = "INSERT INTO USUARIO (USERNAME, CONTRASENA) VALUES (?, ?)";

        try (Connection con = conectar()) {

            //Iniciamos una transacción para que se guarden ambas cosas juntas
            con.setAutoCommit(false);

            try {
                // Insertamos el usuario.
                try (PreparedStatement ps = con.prepareStatement(sqlUsuario)) {
                    ps.setString(1, username);
                    ps.setString(2, contrasena);
                    ps.executeUpdate();
                }

                // Obtenemos el ID del usuario que acabamos de crear.
                int idUsuario;

                String sqlId = "SELECT ID_USUARIO FROM USUARIO WHERE USERNAME = ?";

                try (PreparedStatement ps = con.prepareStatement(sqlId)) {
                    ps.setString(1, username);

                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        idUsuario = rs.getInt("ID_USUARIO");
                    }
                }

                // Creamos su mascota con los valores iniciales.
                String sqlMascota = "INSERT INTO MASCOTA (ID_USUARIO) VALUES (?)";

                try (PreparedStatement ps = con.prepareStatement(sqlMascota)) {
                    ps.setInt(1, idUsuario);
                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                logger.warning("No se pudo registrar el usuario: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            logger.severe("Error al conectar para registrar: " + e.getMessage());
            return false;
        }
    }
    
    //Comprobar el loggin
    //Devuelve el ID del usuario si los datos son correctos.
    //Si no son correctos, devuelve -1.
    public int validarUsuario(String username, String contrasena) {

        String sql = "SELECT ID_USUARIO FROM USUARIO "
                + "WHERE USERNAME = ? AND CONTRASENA = ?";

        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, contrasena);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("ID_USUARIO");
                }
            }

        } catch (SQLException e) {
            logger.severe("Error al comprobar el usuario: " + e.getMessage());
        }

        return -1;
    }
    
    //Cargar los datos de mascota de un usuario
    public boolean cargarMascota(int idUsuario) {

    	String sql = "SELECT COLOR_MASCOTA, GORRO, HAMBRE, ENERGIA, FELICIDAD "
    	        + "FROM MASCOTA WHERE ID_USUARIO = ?";

        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                	// Recuperamos el gorro.
                	String gorro = rs.getString("GORRO");
                	
                	// Claude para poder conseguir el color en hexadecimal de la mascota
                	String hex = rs.getString("COLOR_MASCOTA");
                    int r = Integer.parseInt(hex.substring(1, 3), 16);
                    int g = Integer.parseInt(hex.substring(3, 5), 16);
                    int b = Integer.parseInt(hex.substring(5, 7), 16);
                    Color color = new Color(r, g, b);

                    EstadoMascota.setColor(color);
                    EstadoMascota.setGorro(gorro);
                    EstadoMascota.setHambre(rs.getInt("HAMBRE"));
                    EstadoMascota.setEnergia(rs.getInt("ENERGIA"));
                    EstadoMascota.setFelicidad(rs.getInt("FELICIDAD"));

                    return true;
                }
            }

        } catch (SQLException e) {
            logger.severe("Error al cargar la mascota: " + e.getMessage());
        }

        return false;
    }
    
    //Guardar el estado actual de la mascota
    public void guardarMascota(int idUsuario) {

    	String sql = "UPDATE MASCOTA SET COLOR_MASCOTA = ?, GORRO = ?, "
    	        + "HAMBRE = ?, ENERGIA = ?, FELICIDAD = ? "
    	        + "WHERE ID_USUARIO = ?";

        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Guardamos el color en formato hexadecimal.
            Color color = EstadoMascota.getColor();
            String colorHex = String.format("#%06X", color.getRGB() & 0xFFFFFF);// ChatGPT para poner el color en hexadecimal

            ps.setString(1, colorHex);
            ps.setString(2, EstadoMascota.getGorro());
            ps.setInt(3, EstadoMascota.getHambre());
            ps.setInt(4, EstadoMascota.getEnergia());
            ps.setInt(5, EstadoMascota.getFelicidad());
            ps.setInt(6, idUsuario);

            int filas = ps.executeUpdate();
            if (filas != 1) {
                System.out.println("ERROR al actualizar");
            }

        } catch (SQLException e) {
            logger.severe("Error al guardar la mascota: " + e.getMessage());
        }
    }
    
    //Guardar puntos de una partida
    public void guardarPuntuacion(int idUsuario, String juego, int puntos) {

        String sql = "INSERT INTO PUNTUACION (ID_MASCOTA, JUEGO, PUNTOS) "
                + "SELECT ID_MASCOTA, ?, ? FROM MASCOTA WHERE ID_USUARIO = ?";

        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, juego);
            ps.setInt(2, puntos);
            ps.setInt(3, idUsuario);

            int filas = ps.executeUpdate();
            if (filas != 1) {
                System.out.println("NO SE GUARDÓ la puntuación: usuario=" + idUsuario
                        + ", juego=" + juego + ", puntos=" + puntos);
            }

        } catch (SQLException e) {
            logger.severe("Error al guardar la puntuación: " + e.getMessage());
        }
    }
    
    //Obtener el ranking con la suma de todos los puntos
    // Cada fila contiene el nombre del usuario y su puntuación total.
    public List<Object[]> obtenerRanking() {

        List<Object[]> ranking = new ArrayList<>();

        String sql = "SELECT U.USERNAME, COALESCE(SUM(P.PUNTOS), 0) AS TOTAL "
                + "FROM USUARIO U "
                + "LEFT JOIN MASCOTA M ON U.ID_USUARIO = M.ID_USUARIO "
                + "LEFT JOIN PUNTUACION P ON M.ID_MASCOTA = P.ID_MASCOTA "
                + "GROUP BY U.ID_USUARIO, U.USERNAME "
                + "ORDER BY TOTAL DESC, U.USERNAME ASC";

        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String username = rs.getString("USERNAME");
                int total = rs.getInt("TOTAL");

                ranking.add(new Object[]{username, total});
            }

        } catch (SQLException e) {
            logger.severe("Error al obtener el ranking: " + e.getMessage());
        }

        return ranking;
    }
  //Obtener todos los usuarios registrados con los datos de la tabla USUARIO
    public List<Usuario> obtenerUsuarios() {

        List<Usuario> usuarios = new ArrayList<>();

        String sql = "SELECT ID_USUARIO, USERNAME, CONTRASENA FROM USUARIO";

        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                usuarios.add(new Usuario(
                        rs.getInt("ID_USUARIO"),
                        rs.getString("USERNAME"),
                        rs.getString("CONTRASENA")));
            }

        } catch (SQLException e) {
            logger.severe("Error al obtener los usuarios: " + e.getMessage());
        }

        return usuarios;
    }
    
    
    // métodos para el JUnit Test
    // deja la tabla vacía (para el @BeforeEach / @AfterEach de los tests).    
    public void borrarTodos() {
        try (Statement st = getConexion().createStatement()) {
            st.executeUpdate("DELETE FROM PUNTUACION");
            st.executeUpdate("DELETE FROM MASCOTA");
            st.executeUpdate("DELETE FROM USUARIO");
        } catch (SQLException e) {
            System.out.println("Error en borrarTodos: " + e.getMessage());
        }
    }

    public void cerrar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException e) {
            System.out.println("Error al cerrar: " + e.getMessage());
        }
    }

    public Mascota recuperarMascota(String nombre) {
        Mascota m = null;
        String sql = "SELECT USERNAME FROM USUARIO WHERE USERNAME = ?";
        try (PreparedStatement ps = getConexion().prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    m = new Mascota(rs.getString("USERNAME"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error en recuperarMascota: " + e.getMessage());
        }
        return m;
    }

    public void borrarMascota(String nombre) {
        String sql = "DELETE FROM USUARIO WHERE USERNAME = ?";
        try (PreparedStatement ps = getConexion().prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error en borrarMascota: " + e.getMessage());
        }
    }

    public boolean existeMascota(String nombre) {
        String sql = "SELECT COUNT(*) FROM USUARIO WHERE USERNAME = ?";
        try (PreparedStatement ps = getConexion().prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error en existeMascota: " + e.getMessage());
        }
        return false;
    }
}