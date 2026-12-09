package domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class Juego3Test {
	
	Juego3 juego;
	
	@BeforeEach
	void preparar() {
		juego = new Juego3();
	}

	@Test
	void seColocanExactamenteDiezMinas() {
		int minas = 0;
		for (int f = 0; f < 10; f++) {
			for (int c = 0; c < 10; c++) {
				if (juego.getTablero()[f][c].isMina()) {
					minas++;
					}
				}
			}
		assertEquals(10, minas);
	}
	
	@Test
	void partidaNuevaNoEstaTerminada() {
	    assertFalse(juego.isTerminado());
	}

	@Test
	void partidaNuevaNoTieneCasillasDescubiertas() {
	    assertEquals(0, juego.getCasillasDescubiertas());
	}

}
