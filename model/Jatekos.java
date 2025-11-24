package model;
// Használja a Tabla konstansait (FEKETE, FEHER) a karakter helyett.

public class Jatekos extends Szemely {
    private final int szin; 

    public Jatekos(String nev, int szin) {
        super(nev);
        this.szin = szin;
    }

    public int getSzin() {
        return szin;
    }

    // Segédmetódus a szín kiírásához a GUI-n.
    public String getSzinNev() {
        return (szin == Tabla.FEKETE) ? "Fekete (B)" : "Fehér (W)";
    }
}