package model;

// Játékos osztály
public class Jatekos extends Szemely {
    // Játékos színe
    private final int szin; 

    // Konstruktora (beállítja a Személy nevét és Játékos színét)
    public Jatekos(String nev, int szin) {
        super(nev);
        this.szin = szin;
    }

    // Getter a szín lekéréséhez
    public int getSzin() {
        return szin;
    }

    // Getter a szín kiírásához a GUI-n.
    public String getSzinNev() {
        return (szin == Tabla.FEKETE) ? "Fekete (B)" : "Fehér (W)";
    }
}