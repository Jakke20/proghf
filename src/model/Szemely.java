package model;
import java.io.Serializable;

// Személy osztály a Játékosoknak
public class Szemely implements Serializable{
    // Személy neve
    private String nev;

    // Konstruktora
    public Szemely(String nev) {
        this.nev = nev;
    }

    // Gettere
    public String getNev() {
        return nev;
    }
}