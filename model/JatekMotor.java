package model;

// Változtatások értesítésére Observer helyett (elavult API)
import java.beans.PropertyChangeSupport;
import java.beans.PropertyChangeListener;

// A játék logikáját megvalósító JátékMotor osztály
public class JatekMotor {
    private Tabla tabla;        // Egy tábla
    private Jatekos jatekos1;   // Első Játékos
    private Jatekos jatekos2;   // Második Játékos
    private Jatekos aktJatekos; // Éppen soron következő aktuális játékos
    private String uzenet;      // Üzenet amit szeretnénk adni/kiíratni
    private PropertyChangeSupport support;// Változtatásokról értesítő változó

    // Konstruktor
    public JatekMotor(String nev1, String nev2) {
        // Új tábla létrehozása
        tabla = new Tabla();
        // Fekete (1. játékos) kezd
        jatekos1 = new Jatekos(nev1, Tabla.FEKETE); 
        jatekos2 = new Jatekos(nev2, Tabla.FEHER);
        aktJatekos = jatekos1;
        uzenet = "Kezdés: " + aktJatekos.getNev() + " következik.";
        support = new PropertyChangeSupport(this);
    }

    // Megkeresi, van-e érvényes lépése az adott színnek
    public boolean vanHelyesLepes(int szin) {
        for (int i = 0; i < Tabla.MERET; i++) {
            for (int j = 0; j < Tabla.MERET; j++) {
                if (tabla.helyesLepes(i, j, szin)) {
                    return true;
                }
            }
        }
        return false;
    }

    // A Controller által meghívott fő lépés végrehajtó metódus
    public void lep(int sor, int oszl) {
        // 1. Érvényesség ellenőrzése
        if (!tabla.helyesLepes(sor, oszl, aktJatekos.getSzin())) {
            uzenet = "Érvénytelen lépés! Próbáld újra, " + aktJatekos.getNev() + ".";
            ertesitView();
            return;
        }

        // 2. Lépés végrehajtása
        tabla.lehelyez(sor, oszl, aktJatekos.getSzin());
        
        // 3. Játékos váltása
        Jatekos kovetkezoJatekos = (aktJatekos == jatekos1) ? jatekos2 : jatekos1;

        // 4. Passz/Vége ellenőrzése
        if (!vanHelyesLepes(kovetkezoJatekos.getSzin())) {
            // A következő játékos nem tud lépni -> passz
            if (!vanHelyesLepes(aktJatekos.getSzin())) {
                // A jelenlegi játékos sem tud lépni -> Játék Vége
                jatekVege();
            } else {
                // Passz! Újra az aktuális játékos jön.
                uzenet = kovetkezoJatekos.getNev() + " (" + kovetkezoJatekos.getSzinNev() + ") passzol. Ismét " + aktJatekos.getNev() + " jön!";
                // Nem történik játékosváltás
            }
        } else {
            // Normál lépés: Játékos váltása
            aktJatekos = kovetkezoJatekos;
            uzenet = aktJatekos.getNev() + " (" + aktJatekos.getSzinNev() + ") következik.";
        }
        
        ertesitView();
    }
    
    // Játék vége állapotok
    private void jatekVege() {
        // Végeredmény pontszámai
        int psz1 = tabla.szamol(jatekos1.getSzin());
        int psz2 = tabla.szamol(jatekos2.getSzin());

        if (psz1 > psz2) {
            uzenet = "JÁTÉK VÉGE! " + jatekos1.getNev() + " nyert " + psz1 + "-" + psz2 + " eredménnyel.";
        } else if (psz2 > psz1) {
            uzenet = "JÁTÉK VÉGE! " + jatekos2.getNev() + " nyert " + psz2 + "-" + psz1 + " eredménnyel.";
        } else {
            uzenet = "JÁTÉK VÉGE! Döntetlen: " + psz1 + "-" + psz2 + '.';
        }
    }
    
    // Getterek a View számára
    public Tabla getTabla() { return tabla; }
    public Jatekos getAktJatekos() { return aktJatekos; }
    public Jatekos getJatekos1() { return jatekos1; }
    public Jatekos getJatekos2() { return jatekos2; }
    public String getUzenet() { return uzenet; }
    
    // Figyelő hozzáadása, hogy a View komponensek majd meghívhassák
    public void addPropertyChangeListener(PropertyChangeListener pcl) {
        support.addPropertyChangeListener(pcl);
    }

    // Értesítés
    private void ertesitView() {
        // Jelzi hogy, az objektum változott
        support.firePropertyChange(null, null, null);
    }

    // Kezdeti állapot megjelenítésének kényszerítése a View-ra.
    public void kezdoAllapotMegjelenitese() {
        ertesitView();
    }
}