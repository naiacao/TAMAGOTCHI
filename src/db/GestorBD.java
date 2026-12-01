package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class GestorBD {
	
	private static final String SQLITE_FILE = "resources/db/tamagotchi.db";
    protected static final String CONNECTION_STRING = "jdbc:sqlite:" + SQLITE_FILE;
    
    
	public GestorBD() {
		// TODO Auto-generated constructor stub
	
	}


}
