package db;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class GestorBD {
	
	private static final String SQLITE_FILE = "resources/db/tamagotchi.db";
    protected static final String CONNECTION_STRING = "jdbc:sqlite:" + SQLITE_FILE;

    public void crearTablas() {
    	try {
    		File dbFile = new File(SQLITE_FILE);
    		
    		File dir = dbFile.getParentFile();
    		
    		if (dir != null && !dir.exists()) {
    			dir.mkdirs();
    		}
    		
    		if (dbFile.exists()) {
    			dbFile.delete();    			
    		}
    	} catch (Exception e) {
    		System.err.format("[DB] Error al preparar el archivo de BBDD: %s\n", e.getMessage());
    	}
    	String sqlMascota = "CREATE TABLE MASCOTA ("
                + "ID INTEGER PRIMARY KEY, "
                + "HAMBRE INTEGER, "
                + "ENERGIA INTEGER, "
                + "FELICIDAD INTEGER, "
                + "PUNTOS_JUEGO1 LONG"
                + "PUNTOS_JUEGO2 LONG"
                + "PUNTOS_JUEGO3 LONG"
                + "PUNTOS_RANKING LONG";
    	
    	String sqlUsuario = "CREATE TABLE USUARIO ("
                + "USERNAME TEXT PRIMARY KEY, "
                + "PASSWORD TEXT PRIMARY KEY, "
                + "ID_MASCOTA INTEGER NOT NULL UNIQUE, "
                + "FOREIGN KEY(ID_MASCOTA) REFERENCES MASCOTA(ID)";

    	

        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             Statement stmt = con.createStatement()) {
            
            stmt.execute(sqlUsuario);
            stmt.execute(sqlMascota);
                        
        } catch (SQLException e) {
            System.err.format("[DB] Error al crear tablas: %s\n", e.getMessage());
        }
    }
	public GestorBD() {
		// TODO Auto-generated constructor stub
	}

}
