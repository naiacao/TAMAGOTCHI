package domain;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Color;

import org.junit.jupiter.api.Test;

public class ColorMascotaTest {

    @Test
    void guardaElNombreYElColor() {
        ColorMascota blanco = new ColorMascota("Blanco", Color.WHITE);

        assertEquals("Blanco", blanco.getNombre());
        assertEquals(Color.WHITE, blanco.getColor());
    }

    @Test
    void toStringDevuelveElNombre() {
        ColorMascota verde = new ColorMascota("Verde", Color.GREEN);

        assertEquals("Verde", verde.toString());
    }

}
