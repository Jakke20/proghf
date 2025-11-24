package model;

public class Tabla {
    public static final int MERET = 8;
    public static final int URES = 0;
    public static final int FEKETE = 1;
    public static final int FEHER = 2;

    // A 8 irány a lépés és fordítás ellenőrzéséhez: fel, le, balra, jobbra, 4 átló
    private static final int[][] IRANYOK = {
        {-1, 0}, {1, 0}, {0, -1}, {0, 1},
        {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    private int[][] mezok = new int[MERET][MERET];

    public Tabla() {
        // Inicializálás üres mezőkkel
        for (int i = 0; i < MERET; i++) {
            for (int j = 0; j < MERET; j++) {
                mezok[i][j] = URES;
            }
        }
        // Kezdőállás (mint a C++ kódban):
        // 3,3(W), 4,4(W), 3,4(B), 4,3(B)
        mezok[3][3] = FEHER;
        mezok[4][4] = FEHER;
        mezok[3][4] = FEKETE;
        mezok[4][3] = FEKETE;
    }

    // Visszaadja a mező állapotát (URES, FEKETE, FEHER)
    public int getMezo(int sor, int oszl) {
        return mezok[sor][oszl];
    }
    
    // Visszaadja az adott színű korongok számát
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

    // A C++ `helyesLepes` logika megvalósítása
    public boolean helyesLepes(int sor, int oszl, int jatekosSzine) {
        if (sor < 0 || sor >= MERET || oszl < 0 || oszl >= MERET || mezok[sor][oszl] != URES) {
            return false;
        }

        int ellenfelSzine = (jatekosSzine == FEKETE) ? FEHER : FEKETE;

        for (int[] irany : IRANYOK) {
            int i = sor + irany[0];
            int j = oszl + irany[1];
            boolean vanEllenfel = false;

            // 1. Lépkedés az adott irányba, amíg ellenfél korong van
            while (i >= 0 && i < MERET && j >= 0 && j < MERET && mezok[i][j] == ellenfelSzine) {
                i += irany[0];
                j += irany[1];
                vanEllenfel = true;
            }

            // 2. Ha találtunk ellenfél korongot (vanEllenfel) ÉS a sor végén saját korong áll, 
            //    akkor a lépés érvényes, mert közrefogás jött létre.
            if (vanEllenfel && i >= 0 && i < MERET && j >= 0 && j < MERET && mezok[i][j] == jatekosSzine) {
                return true;
            }
        }
        return false;
    }

    // A C++ `lehelyez` logika megvalósítása (Korong lehelyezése és fordítása)
    public void lehelyez(int sor, int oszl, int jatekosSzine) {
        // Feltesszük, hogy a lépés érvényes!
        mezok[sor][oszl] = jatekosSzine;
        int ellenfelSzine = (jatekosSzine == FEKETE) ? FEHER : FEKETE;

        for (int[] irany : IRANYOK) {
            int i = sor + irany[0];
            int j = oszl + irany[1];
            
            // Megkeressük, van-e saját színű korong a sor végén
            while (i >= 0 && i < MERET && j >= 0 && j < MERET && mezok[i][j] == ellenfelSzine) {
                i += irany[0];
                j += irany[1];
            }

            // Ha saját színű korongot találtunk (közrefogás van)
            if (i >= 0 && i < MERET && j >= 0 && j < MERET && mezok[i][j] == jatekosSzine) {
                // Visszafelé lépkedve fordítjuk a korongokat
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