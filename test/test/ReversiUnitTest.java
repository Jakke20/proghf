package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import model.JatekMotor;
import model.Jatekos;
import model.Tabla;

//JUnit teszt osztály a Reversi játék Model rétegének (Tabla és JatekMotor) tesztelésére.
public class ReversiUnitTest {
    
    private Tabla tabla;
    private JatekMotor motor;

    //Beállítás minden teszt előtt: Létrehozza az alapértelmezett Tabla és JatekMotor objektumokat.
    @BeforeEach
    void setUp() {
        tabla = new Tabla();
        // A JatekMotor a nev1-et Fekete (Tabla.FEKETE) játékosnak állítja be.
        motor = new JatekMotor("Tamás", "Péter");
    }

    //Teszteli a Tabla konstruktorának helyességét (kezdeti állapot).
    @Test
    void tablaKezdoAllapotTeszt() {
        // Ellenőrizze a méretet (0-7)x(0-7)
        assertEquals(8, Tabla.MERET, "A tábla méretének 8-nak kell lennie.");
        
        // Ellenőrizze a melyik színű korongból mennyi van kezdetben
        assertEquals(2, tabla.szamol(Tabla.FEKETE), "Kezdéskor 2 fekete korongnak kell lennie.");
        assertEquals(2, tabla.szamol(Tabla.FEHER), "Kezdéskor 2 fehér korongnak kell lennie.");
        
        // Ellenőrizze a központi pozíciókat
        assertEquals(Tabla.FEHER, tabla.getMezo(3, 3), "(3,3) mezőnek Fehérnek kell lennie.");
        assertEquals(Tabla.FEHER, tabla.getMezo(4, 4), "(4,4) mezőnek Fehérnek kell lennie.");
        assertEquals(Tabla.FEKETE, tabla.getMezo(3, 4), "(3,4) mezőnek Feketének kell lennie.");
        assertEquals(Tabla.FEKETE, tabla.getMezo(4, 3), "(4,3) mezőnek Feketének kell lennie.");
        
        // Ellenőrizze az üres mezők számát (64-4=60)
        assertEquals(60, tabla.szamol(Tabla.URES), "Kezdéskor 60 üres mezőnek kell lennie.");
    }

    //Teszteli az érvényes kezdő lépéseket a FEKETE játékos számára.
    @Test
    void tablaHelyesLepesKezdetiTeszt() {
        // Fekete (B) érvényes lépései
        assertTrue(tabla.helyesLepes(2, 3, Tabla.FEKETE), "(2,3) érvényes lépésnek kell lennie.");
        assertTrue(tabla.helyesLepes(3, 2, Tabla.FEKETE), "(3,2) érvényes lépésnek kell lennie.");
        
        // Érvénytelen lépések
        assertFalse(tabla.helyesLepes(0, 0, Tabla.FEKETE), "(0,0) érvénytelen lépés, nincs közrefogás.");
        assertFalse(tabla.helyesLepes(3, 3, Tabla.FEKETE), "(3,3) érvénytelen, foglalt mező.");
        assertFalse(tabla.helyesLepes(2, 2, Tabla.FEKETE), "(2,2) érvénytelen, üres, de nincs közrefogás.");
    }

    //Teszteli egy lépés végrehajtását és a korongok helyes átfordítását.
    @Test
    void tablaLehelyezesEsForditasTeszt() {
        // 1. Fekete lép (3,2)-re , ezáltal a (3,3) fehér korongot feketére fordítja.
        tabla.lehelyez(3, 2, Tabla.FEKETE); 
        
        // Ellenőrizze a mezőt
        assertEquals(Tabla.FEKETE, tabla.getMezo(3, 2), "A korongnak feketének kell lennie 3,2-n.");
        
        // Ellenőrizze a fordítást (3,3)
        assertEquals(Tabla.FEKETE, tabla.getMezo(3, 3), "A (3,3) fehér korongnak feketére kellett fordulnia.");
        
        // Ellenőrizze a pontszámokat: 2B -> 4B, 2W -> 1W
        assertEquals(4, tabla.szamol(Tabla.FEKETE), "Fekete pontszámának 4-nek kell lennie.");
        assertEquals(1, tabla.szamol(Tabla.FEHER), "Fehér pontszámának 1-nek kell lennie.");
    }
    
    //Teszteli egy átlós lépés és fordítás végrehajtását.
    @Test
    void tablaAtlosForditasTeszt() {
        // Fekete lép (2,3)-ra először
        assertTrue(tabla.helyesLepes(2, 3, Tabla.FEKETE), "(2,3) érvényes fekete lépés.");
        tabla.lehelyez(2, 3, Tabla.FEKETE);

        // Fehér lép (2,2)-re, ami átlósan fordítja a (3,3) fekete korongot
        assertTrue(tabla.helyesLepes(2, 2, Tabla.FEHER), "(2,2) érvényes fehér lépés.");
        tabla.lehelyez(2, 2, Tabla.FEHER);
        
        // Ellenőrizze a mezőt
        assertEquals(Tabla.FEHER, tabla.getMezo(2, 2), "A korongnak fehérnek kell lennie (2,2)-n.");
        
        // Ellenőrizze a fordítást (3,3)
        assertEquals(Tabla.FEHER, tabla.getMezo(3, 3), "A (3,3) fehér korongra kellett volna fordulnia.");
        
        // Pontszámok: 4B -> 3B, 1W -> 3W
        assertEquals(3, tabla.szamol(Tabla.FEKETE), "Fekete pontszámának 3-nak kell lennie.");
        assertEquals(3, tabla.szamol(Tabla.FEHER), "Fehér pontszámának is 3-nak kell lennie.");
    }

    // 2. JatekMotor Osztály Tesztjei
    //Teszteli, hogy a JatekMotor helyesen indítja-e a játékot.
    @Test
    void motorKezdoAllapotTeszt() {
        assertEquals("Tamás", motor.getJatekos1().getNev(), "Az első játékos neve Tamás.");
        assertEquals(Tabla.FEKETE, motor.getJatekos1().getSzin(), "Az első játékosnak feketének kell lennie.");
        assertEquals(motor.getJatekos1(), motor.getAktJatekos(), "Fekete játékosnak kell kezdenie.");
    }

    //Teszteli a JatekMotor lépésvégrehajtását és a játékosváltást.
    @Test
    void motorLepesEsJatekosValtasTeszt() {
        Jatekos kezdo = motor.getAktJatekos(); // Tamás (Fekete)
        
        // 1. Lépés: Tamás (Fekete) lép (2,3)-ra
        motor.lep(2, 3);
        
        // Ellenőrizze, hogy a lépés megtörtént
        assertEquals(Tabla.FEKETE, motor.getTabla().getMezo(2, 3), "(2,3)-ra a fekete korongnak kellett kerülnie.");
        
        // Ellenőrizze a játékosváltást
        assertEquals(motor.getJatekos2(), motor.getAktJatekos(), "Fehér (Péter) következik.");
        
        // 2. Lépés: Péter (Fehér) lép F4 (2,4)-re
        motor.lep(2, 4); 
        
        // Ellenőrizze, hogy a lépés megtörtént
        assertEquals(Tabla.FEHER, motor.getTabla().getMezo(2, 4), "(2,4)-re a fehér korongnak kellett kerülnie.");
        
        // Ellenőrizze a játékosváltást
        assertEquals(kezdo, motor.getAktJatekos(), "Ismét Fekete (Tamás) következik.");
    }

    //Teszteli a JatekMotor helytelen lépés kezelését.
    @Test
    void motorHelytelenLepesTeszt() {
        Jatekos kezdo = motor.getAktJatekos(); // Tamás (Fekete)
        
        // Érvénytelen lépés (0,0)
        motor.lep(0, 0);
        
        // Ellenőrizze, hogy a játékos NEM váltott
        assertEquals(kezdo, motor.getAktJatekos(), "Érvénytelen lépés után a játékos nem vált.");
        
        // Ellenőrizze, hogy a mező üres maradt
        assertEquals(Tabla.URES, motor.getTabla().getMezo(0, 0), "A mezőnek üresnek kell maradnia.");
        
        // Ellenőrizze, hogy az üzenet hibaüzenetet tartalmaz
        assertTrue(motor.getUzenet().contains("Érvénytelen lépés"), "Az üzenetnek hibát kell jeleznie.");
    }
    
    //Teszteli, hogy a vanHelyesLepes metódus felismeri-e a lépési lehetőségeket.
    @Test
    void motorVanHelyesLepesTeszt() {
        // Kezdeti állapotban mindkét játékos tud lépni
        assertTrue(motor.vanHelyesLepes(Tabla.FEKETE), "Feketének kell, hogy legyen lépése.");
        assertTrue(motor.vanHelyesLepes(Tabla.FEHER), "Fehérnek is kell, hogy legyen lépése.");
        
        // Manuális lépés: Fekete lép (2,3)-ra
        motor.getTabla().lehelyez(2, 3, Tabla.FEKETE);
        
        // Ellenőrizze újra. (Még mindig van lépés)
        assertTrue(motor.vanHelyesLepes(Tabla.FEKETE));
        assertTrue(motor.vanHelyesLepes(Tabla.FEHER));
    }
    
    // 3. Jatekos / Szemely Osztály Tesztjei
    //Teszteli a Jatekos osztály konstruktorát és getterjeit.
    @Test
    void jatekosKonstruktorTeszt() {
        Jatekos jatekos = new Jatekos("Balázs", Tabla.FEHER);
        
        assertEquals("Balázs", jatekos.getNev(), "A névnek Balázsnak kell lennie.");
        assertEquals(Tabla.FEHER, jatekos.getSzin(), "A színnek fehérnek kell lennie.");
        assertEquals("Fehér (W)", jatekos.getSzinNev(), "A kiírt névnek Fehér (W)-nek kell lennie.");
    }
}
