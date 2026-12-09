package domain;

public class Mascota {
    private int hambre;
    private int energia;
    private int felicidad;
    private String nombre;

    public Mascota() {
        this.nombre = "";
        this.hambre = 50;
        this.energia = 80;
        this.felicidad = 70;
    }


    public Mascota(String nombre) {
        this();
        this.nombre = nombre;
    }

    public void alimentar(int puntos) {
        hambre += puntos;
        if (hambre > 100) {
            hambre = 100;
        }
    }

    public void reducirHambre(int puntos) {
        hambre -= puntos;
        if (hambre < 0) {
            hambre = 0;
        }
    }

    public Integer getHambre() {
        return hambre;
    }

    public void setHambre(int i) {
        hambre = i;
    }

    public int getEnergia() {
        return energia;
    }

    public String getNombre() {
        return nombre;
    }
}
