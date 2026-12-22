package domain;

import java.util.ArrayList;
import java.util.List;

public class Logro {
	
	// Puntos necesarios para conseguir cada logro.
    private static final int[] PUNTOS = {100, 200, 500, 1000};

    // Nombres de los logros.
    private static final String[] NOMBRES = {
        "Bronce",
        "Plata",
        "Oro",
        "Diamante"
    };
    
    // Devuelve todos los logros que ha conseguido el usuario.
    public static List<String> obtenerLogros(int puntosUsuario) {

        List<String> logrosConseguidos = new ArrayList<>();
        comprobarLogros(puntosUsuario, 0, logrosConseguidos);
        return logrosConseguidos;
    }
    
 // Función recursiva que comprueba los logros.
    private static void comprobarLogros(
            int puntosUsuario,
            int posicion,
            List<String> logrosConseguidos) {

        // CASO BASE: ya hemos comprobado todos los logros.
        if (posicion == PUNTOS.length) {
            return;
        }

        // Comprobamos si tiene los puntos necesarios.
        if (puntosUsuario >= PUNTOS[posicion]) {
            logrosConseguidos.add(NOMBRES[posicion]);
        }

        // LLAMADA RECURSIVA: comprobamos el siguiente logro.
        comprobarLogros(
                puntosUsuario,
                posicion + 1,
                logrosConseguidos);
    }
}
