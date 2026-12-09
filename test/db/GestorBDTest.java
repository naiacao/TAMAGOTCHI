package db;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import domain.Mascota;

public class GestorBDTest {

    GestorBD gestor;

    @BeforeEach
    void preparar() {
        gestor = new GestorBD();
        gestor.borrarTodos();
    }



    @AfterEach
    void limpiar() {
        gestor.borrarTodos(); // y también después
        gestor.cerrar();
    }

    @Test
    void existeDevuelveFalseSiNoEsta() {
        assertFalse(gestor.existeMascota("NoExiste"));
    }
    
    //insertar
    @Test
    void registrarUsuarioInsertaLaMascota() {
        gestor.registrarUsuario("Claudia", "1234");

        assertTrue(gestor.existeMascota("Claudia"));
    }
    
    //recuperar
    @Test
    void recuperarDevuelveLosDatosGuardados() {
        gestor.registrarUsuario("Claudia", "1234");

        Mascota m = gestor.recuperarMascota("Claudia");

        assertNotNull(m);
        assertEquals("Claudia", m.getNombre());
        assertEquals(50, m.getHambre());
        assertEquals(80, m.getEnergia());
    }


    @Test
    void borrarEliminaLaMascota() {
        gestor.registrarUsuario("Claudia", "1234");   // crea usuario + su mascota
        gestor.borrarMascota("Claudia");

        assertFalse(gestor.existeMascota("Claudia"));
    }

}
