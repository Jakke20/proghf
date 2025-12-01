package model;
import java.io.Serializable;

// A játéktábláját megvalósító osztály
public class Tabla implements Serializable{
    public static final int MERET = 8; // 8x8 táblaméret
    public static final int URES = 0; // Üres mezők értéke
    public static final int FEKETE = 1; // Fekete korong mezők értéke
    public static final int FEHER = 2; // Fehér korong mezők értéke

    // A 8 irány a lépés és fordítás ellenőrzéséhez: fel, le, balra, jobbra és a 4 átló
    private static final int[][] IRANYOK = {
        {-1, 0}, {1, 0}, {0, -1}, {0, 1},
        {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    // 2 Dimenziós tömb mezők értékének tárolására
    private int[][] mezok = new int[MERET][MERET];

    // Tábla konstruktor
    public Tabla() {
        // Inicializálás kezdetben üres mezőkkel
        for (int i = 0; i < MERET; i++) {
            for (int j = 0; j < MERET; j++) {
                mezok[i][j] = URES;
            }
        }
        /*  Kezdőállás:
            3,3(W), 4,4(W), 3,4(B), 4,3(B)
            X alakban, fehérek és feketék páronként átlóban szomszédosak
        */
        mezok[3][3] = FEHER;
        mezok[4][4] = FEHER;
        mezok[3][4] = FEKETE;
        mezok[4][3] = FEKETE;
    }

    // Visszaadja a mező állapotát reprezentáló integert (URES, FEKETE, FEHER)
    public int getMezo(int sor, int oszl) {
        return mezok[sor][oszl];
    }
    
    // Visszaadja az adott színű korongok számát a teljes táblában
    public int szamol(int szin) {
        int db = 0;
        for (int i = 0; i < MERET; i++) {
            for (int j = 0; j < MERET; j++) {
                if (mezok[i][j] == szin) {
                    db++;
                }
            }
        }
        return db;
    }

    // A Helyes lépés logikájának a megvalósítására szolgáló függvény
    public boolean helyesLepes(int sor, int oszl, int jatekosSzine) {
        // Ha nem üres vagyis foglalt nem rakhatunk oda
        if (mezok[sor][oszl] != URES) {return false;}

        // Ellenfél színének változó és annak megállapítása
        int ellenfelSzine = (jatekosSzine == FEKETE) ? FEHER : FEKETE;

        // Minden irányba megnézzük hogy van-e szomszédos ellenfél korong
        for (int[] irany : IRANYOK) {
            // Új sor- és oszlopváltozó az adott iránynak megfelelően
            int i = sor + irany[0];
            int j = oszl + irany[1];

            // Kezdetben nincs ellenfél korong
            boolean vanEllenfel = false;

            // Lépkedés az adott irányba, amíg ellenfél korong van (feltéve hogy az első is az ellenfelé)
            while (i >= 0 && i < MERET && j >= 0 && j < MERET && mezok[i][j] == ellenfelSzine) {
                i += irany[0];
                j += irany[1];
                vanEllenfel = true;
            }

            // Ha találtunk ellenfél korongot (vanEllenfel) és a sor végén saját korong áll, 
            // akkor a lépés érvényes, mert közrefogás történt.
            if (vanEllenfel && i >= 0 && i < MERET && j >= 0 && j < MERET && mezok[i][j] == jatekosSzine) {
                return true;
            }
        }
        return false;
    }

    // Korong lehelyezése és fordítása
    public void lehelyez(int sor, int oszl, int jatekosSzine) {
        // Feltesszük, hogy a lépés érvényes volt
        mezok[sor][oszl] = jatekosSzine;
        int ellenfelSzine = (jatekosSzine == FEKETE) ? FEHER : FEKETE;

        // Az adott irányokban elvégezzük az átfordításokat
        for (int[] irany : IRANYOK) {
            int i = sor + irany[0];
            int j = oszl + irany[1];
            
            // Megkeressük, van-e saját színű korong a sor végén
            while (i >= 0 && i < MERET && j >= 0 && j < MERET && mezok[i][j] == ellenfelSzine) {
                i += irany[0];
                j += irany[1];
            }

            // Ha saját színű korongot találtunk, akkor közrefogás van
            if (i >= 0 && i < MERET && j >= 0 && j < MERET && mezok[i][j] == jatekosSzine) {
                // Végig lépkedve újból átfordítjuk a korongokat saját színűre
                int forditSor = sor + irany[0];
                int forditOszl = oszl + irany[1];
                while (forditSor != i || forditOszl != j) {
                    mezok[forditSor][forditOszl] = jatekosSzine;
                    forditSor += irany[0];
                    forditOszl += irany[1];
                }
            }
        }
    }
}