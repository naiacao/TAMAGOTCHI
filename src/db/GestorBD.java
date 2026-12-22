package db;

import java.awt.Color;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.logging.Logger;

import domain.EstadoMascota;
import domain.Mascota;
import domain.Usuario;

public class GestorBD {
	
	//En este ruta se guarda el archivo de la bd
	private static final String SQLITE_FILE = "resources/db/tamagotchi.db";
	//Conecta Java con SQL
    protected static final String CONNECTION_STRING = "jdbc:sqlite:" + SQLITE_FILE;
    // Logger para mostrar los errores
    private static Logger logger = Logger.getLogger(GestorBD.class.getName());
    
    public GestorBD() {
        try {
            conexion = conectar();   // usa el método conectar() de SQLite
        } catch (SQLException e) {
            System.out.println("Error al conectar: " + e.getMessage());
        }
    }

    
    //Abre una conexión y activa las claves foráneas
    private Connection conectar() throws SQLException {
        Connection con = DriverManager.getConnection(CONNECTION_STRING);

        try (Statement stmt = con.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }

        return con;
    }

    //Crear tablas necesarias
    public void crearTablas() {
    	try {
    		//Se crea lo que representa al archivo
    		File dbFile = new File(SQLITE_FILE);
    		
    		//Se obtiene la carpeta que obtenga ese archivo
    		File dir = dbFile.getParentFile();
    		
    		//Si esa carpeta no existe se crea
    		if (dir != null && !dir.exists()) {
    			dir.mkdirs();
    		}
    		
    	} catch (Exception e) {
    		System.err.format("[DB] Error al preparar el archivo de BBDD: %s\n", e.getMessage());
    	}
    	
    	//Tabla usuario
        String sqlUsuario = "CREATE TABLE IF NOT EXISTS USUARIO ("
                + "ID_USUARIO INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "USERNAME TEXT NOT NULL UNIQUE, "
                + "CONTRASENA TEXT NOT NULL"
                + ");";
        
        //Tabla mascota
        String sqlMascota = "CREATE TABLE IF NOT EXISTS MASCOTA ("
                + "ID_MASCOTA INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "ID_USUARIO INTEGER NOT NULL UNIQUE, "
                + "COLOR_MASCOTA TEXT NOT NULL DEFAULT '#FFC107', "
                + "GORRO TEXT DEFAULT NULL, "
                + "WALLPAPER TEXT DEFAULT 'Gris original', "
                + "HAMBRE INTEGER NOT NULL DEFAULT 100 "
                + "CHECK(HAMBRE BETWEEN 0 AND 100), "
                + "ENERGIA INTEGER NOT NULL DEFAULT 100 "
                + "CHECK(ENERGIA BETWEEN 0 AND 100), "
                + "FELICIDAD INTEGER NOT NULL DEFAULT 0 "
                + "CHECK(FELICIDAD BETWEEN 0 AND 100), "
                + "FECHA_CREACION TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY(ID_USUARIO) REFERENCES USUARIO(ID_USUARIO) ON DELETE CASCADE"
                + ");";
        
        //Tabla puntuacion
        String sqlPuntuacion = "CREATE TABLE IF NOT EXISTS PUNTUACION ("
                + "ID_PUNTUACION INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "ID_MASCOTA INTEGER NOT NULL, "
                + "JUEGO TEXT NOT NULL, "
                + "PUNTOS INTEGER NOT NULL CHECK(PUNTOS >= 0), "
                + "FECHA DATE NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY(ID_MASCOTA) REFERENCES MASCOTA(ID_MASCOTA) ON DELETE CASCADE"
                + ");";
        
        //Tabla cartas
        String sqlCarta = "CREATE TABLE IF NOT EXISTS CARTA ("
        		+ "ID_CARTA INTEGER PRIMARY KEY AUTOINCREMENT, "
        		+ "TEMA TEXT NOT NULL, "
        		+ "NOMBRE TEXT NOT NULL, "
        		+ "RUTA_CARTA TEXT NOT NULL "
        		+ ");";
        
     // Tabla para guardar los logros conseguidos por cada usuario.
        String sqlLogro = "CREATE TABLE IF NOT EXISTS LOGRO_CONSEGUIDO ("
                + "ID_LOGRO INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "ID_USUARIO INTEGER NOT NULL, "
                + "NOMBRE_LOGRO TEXT NOT NULL, "
                + "FECHA TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                + "UNIQUE(ID_USUARIO, NOMBRE_LOGRO), "
                + "FOREIGN KEY(ID_USUARIO) REFERENCES USUARIO(ID_USUARIO) ON DELETE CASCADE"
                + ");";
    
        
        try (Connection con = conectar();
             Statement stmt = con.createStatement()) {
            
            //Ejecutar las sentencias de creación de las tablas
            stmt.execute(sqlUsuario);
            stmt.execute(sqlMascota);
            stmt.execute(sqlPuntuacion);
            stmt.execute(sqlCarta);
            stmt.execute(sqlLogro);
            insertarCartasIniciales();
            
            //hacemos esto porque estas columnas las hemos metido mas tarde, entonces para que no haya problemas
            boolean existeGorro = false;

            try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(MASCOTA)")) {
                while (rs.next()) {
                    if ("GORRO".equalsIgnoreCase(rs.getString("name"))) {
                        existeGorro = true;
                        break;
                    }
                }
            }

            // Si no existe, la añadimos a la tabla.
            if (!existeGorro) {
                stmt.execute("ALTER TABLE MASCOTA ADD COLUMN GORRO TEXT");
            }
            
         // Comprobamos si existe la columna WALLPAPER.
            boolean existeWallpaper = false;

            try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(MASCOTA)")) {
                while (rs.next()) {
                    if ("WALLPAPER".equalsIgnoreCase(rs.getString("name"))) {
                        existeWallpaper = true;
                        break;
                    }
                }
            }

            // Si no existe, la añadimos a la tabla.
            if (!existeWallpaper) {
                stmt.execute("ALTER TABLE MASCOTA ADD COLUMN WALLPAPER TEXT DEFAULT 'Gris original'");
            }

                        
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
    
    //Guardar el wallpaper seleccionado por el usuario.
    public void guardarWallpaper(int idUsuario, String wallpaper) {

        String sql = "UPDATE MASCOTA SET WALLPAPER = ? "
                   + "WHERE ID_USUARIO = ?";

        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, wallpaper);
            ps.setInt(2, idUsuario);

            ps.executeUpdate();

        } catch (SQLException e) {
            logger.severe("Error al guardar el wallpaper: " + e.getMessage());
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
    
    //Recuperar el wallpaper guardado de un usuario.
    public String cargarWallpaper(int idUsuario) {

        String sql = "SELECT WALLPAPER FROM MASCOTA WHERE ID_USUARIO = ?";

        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) { //si ha encontrado algun resultado
                	String wallpaper = rs.getString("WALLPAPER");

                    if (wallpaper != null && !wallpaper.isEmpty()) {
                        return wallpaper;
                    }
                }
            }

        } catch (SQLException e) {
            logger.severe("Error al cargar el wallpaper: " + e.getMessage());
        }

        return "Gris original";
    }
    
    //Obtener el ranking con la suma de todos los puntos
    // Cada fila contiene el nombre del usuario y su puntuación total.
    public List<Object[]> obtenerRanking() {

        List<Object[]> ranking = new ArrayList<>();

        String sql = "SELECT U.USERNAME, SUM(P.PUNTOS) AS TOTAL "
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
    
    // Obtener la puntuación total de un usuario sumando todas sus partidas.
    public int obtenerPuntuacionTotal(int idUsuario) {

        String sql = "SELECT SUM(P.PUNTOS) AS TOTAL "
                + "FROM MASCOTA M "
                + "LEFT JOIN PUNTUACION P ON M.ID_MASCOTA = P.ID_MASCOTA "
                + "WHERE M.ID_USUARIO = ?";

        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("TOTAL");
                }
            }

        } catch (SQLException e) {
            logger.severe("Error al obtener los puntos totales: "
                    + e.getMessage());
        }

        return 0;
    }
    
    // Comprueba y guarda los logros nuevos de un usuario.
    public List<String> registrarLogrosNuevos(int idUsuario) {

        List<String> logrosNuevos = new ArrayList<>();

        // Si no hay ningún usuario conectado, no hacemos nada.
        if (idUsuario == -1) {
            return logrosNuevos;
        }

        // Obtenemos los puntos totales del usuario.
        int puntos = obtenerPuntuacionTotal(idUsuario);

        // Calculamos todos los logros que ha conseguido.
        List<String> logrosConseguidos = domain.Logro.obtenerLogros(puntos);

        // Guardamos únicamente los logros que todavía no estaban registrados.
        String sql = "INSERT OR IGNORE INTO LOGRO_CONSEGUIDO "
                + "(ID_USUARIO, NOMBRE_LOGRO) VALUES (?, ?)";

        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (String logro : logrosConseguidos) {

                ps.setInt(1, idUsuario);
                ps.setString(2, logro);

                // Si devuelve 1, significa que se ha insertado un logro nuevo.
                int filas = ps.executeUpdate();

                if (filas == 1) {
                    logrosNuevos.add(logro);
                }
            }

        } catch (SQLException e) {
            logger.severe("Error al registrar los logros: " + e.getMessage());
        }

        return logrosNuevos;
    }
    
    // métodos para el JUnit Test
    // deja la tabla vacía (para el @BeforeEach / @AfterEach de los tests).    
    private Connection conexion;
   
    public void borrarTodos() {
        try (Statement st = conexion.createStatement()) {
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
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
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
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error en borrarMascota: " + e.getMessage());
        }
    }

    public boolean existeMascota(String nombre) {
        String sql = "SELECT COUNT(*) FROM USUARIO WHERE USERNAME = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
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
