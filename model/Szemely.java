package model;

// Személy osztály a Játékosoknak
public class Szemely {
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