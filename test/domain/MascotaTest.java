package domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MascotaTest {
	
	private Mascota mascota;
	
	@BeforeEach
	void preparar() {
	    mascota = new Mascota();
	    mascota.setHambre(0);
	}
	
	@Test
	void mascotaNuevaTieneHambreCero() {
		assertEquals(0, mascota.getHambre());
	}
	
	@Test
	void alimentarSubeElHambre() {
		mascota.setHambre(50);
		mascota.alimentar(10);
		assertEquals(60, mascota.getHambre().intValue());
	}
	
	@Test
	void alimentarNoPasaDeCien() {
		mascota.setHambre(50);
		mascota.alimentar(80);
		assertEquals(100, mascota.getHambre().intValue());
	}
	
	@Test
	void reducirHambreNoBajaDeCero() {
		mascota.setHambre(10);
		mascota.reducirHambre(200);
		assertEquals(0, mascota.getHambre().intValue());
	}

}
