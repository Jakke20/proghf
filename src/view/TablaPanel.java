package view;

import javax.swing.JPanel;

import controller.ReversiController;
import model.JatekMotor;
import model.Tabla;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

// TablaPanel osztály, mely a Tábla grafikus megjelenítésére szolgáló JPanel
// Implementálja a PropertyChangeListener interfészt hogy reagáljon a JátékMotor változásaira
public class TablaPanel extends JPanel implements PropertyChangeListener {
    // Referencia a játék logikájára és a kontrollerhez
    private JatekMotor motor;
    private ReversiController controller;

    public TablaPanel(JatekMotor motor) {
        this.motor = motor;
        motor.addPropertyChangeListener(this); // Feliratkozás az állapotváltozásokra
        // Controller hozzáadása, ami kezeli az egérkattintásokat
        this.controller = new ReversiController(motor, this);
        this.addMouseListener(controller);
        this.setBackground(new Color(0, 90, 0)); // Zöld háttér
    }

    public void setMotor(JatekMotor motor) {
        this.motor = motor; // Frissíti a JátékMotort
        this.motor.addPropertyChangeListener(this); // Feliratkozás az új motor változásaira
        // Frissíti a controllert is az új motorral
        this.removeMouseListener(controller);
        this.controller = new ReversiController(motor, this);
        this.addMouseListener(controller);
        // Újrajzolja a panelt
        repaint();
    }

    // Minden frissítésnél újrarajzolja a panelt
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // Meghívja az ősosztály rajzoló metódusát
        Graphics2D g2d = (Graphics2D) g;
        // Szebb rajzolás érdekében (simább körvonalak és vonalak érdekében)
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int meret = Tabla.MERET; // A tábla mérete (8)
        // Egy mező méretének kiszámítása a panel aktuális mérete alapján
        int mezoMeret = Math.min(getWidth(), getHeight()) / meret;
        Tabla tabla = motor.getTabla(); // Lekérjük az aktuális táblaállapotot a Modelből

        // 1. Tábla rács rajzolása
        g2d.setColor(Color.BLACK);
        // Végigiterálunk a rács 0-tól 8-ig terjedő vonalain
        for (int i = 0; i <= meret; i++) {
            // Függőleges vonalak: x pozíció = i * mezoMeret
            g2d.drawLine(i * mezoMeret, 0, i * mezoMeret, meret * mezoMeret);
            // Vízszintes vonalak: y pozíció = i * mezoMeret
            g2d.drawLine(0, i * mezoMeret, meret * mezoMeret, i * mezoMeret);
        }

        // 2. Korongok rajzolása
        for (int i = 0; i < meret; i++) {
            for (int j = 0; j < meret; j++) {
                int szin = tabla.getMezo(i, j); // Lekérjük a mező tartalmát
                // Korong pozíciójának és méretének kiszámítása
                int x = j * mezoMeret + mezoMeret / 10; // X pozíció + kis margó
                int y = i * mezoMeret + mezoMeret / 10; // Y pozíció + kis margó
                int korongMeret = mezoMeret - mezoMeret / 5; // A korong mérete

                if (szin == Tabla.FEKETE) {
                    g2d.setColor(Color.BLACK); // Fekete szín beállítása
                    g2d.fillOval(x, y, korongMeret, korongMeret); // Fekete korong rajzolása
                } else if (szin == Tabla.FEHER) {
                    g2d.setColor(Color.WHITE); // Fehér szín beállítása
                    g2d.fillOval(x, y, korongMeret, korongMeret); // Fehér korong rajzolása
                }
            }
        }
    }
    
    // Visszaadja a mező méretét a Controllernek
    public int getMezoMeret() {
        return Math.min(getWidth(), getHeight()) / Tabla.MERET;
    }

    // Frissítés a Model változásakor
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        // A Model változására a repaint() meghívja a paintComponent() metódust
        repaint(); 
    }
}