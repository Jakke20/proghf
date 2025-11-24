package view;

import model.JatekMotor;
import model.Tabla;
import controller.ReversiController;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class TablaPanel extends JPanel implements PropertyChangeListener {
    private JatekMotor motor;

    public TablaPanel(JatekMotor motor) {
        this.motor = motor;
        motor.addPropertyChangeListener(this); // Feliratkozás az állapotváltozásokra
        // Controller hozzáadása, ami kezeli az egérkattintásokat
        this.addMouseListener(new ReversiController(motor, this)); 
        this.setBackground(new Color(0, 100, 0)); // Zöld háttér
    }

    // Minden frissítésnél újrarajzolja a panelt
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        // Szebb rajzolás érdekében
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int meret = Tabla.MERET;
        int mezoMeret = Math.min(getWidth(), getHeight()) / meret;
        Tabla tabla = motor.getTabla();

        // 1. Tábla rács rajzolása
        g2d.setColor(Color.BLACK);
        for (int i = 0; i <= meret; i++) {
            g2d.drawLine(i * mezoMeret, 0, i * mezoMeret, meret * mezoMeret); // Függőleges vonalak
            g2d.drawLine(0, i * mezoMeret, meret * mezoMeret, i * mezoMeret); // Vízszintes vonalak
        }

        // 2. Korongok rajzolása
        for (int i = 0; i < meret; i++) {
            for (int j = 0; j < meret; j++) {
                int szin = tabla.getMezo(i, j);
                int x = j * mezoMeret + mezoMeret / 10;
                int y = i * mezoMeret + mezoMeret / 10;
                int korongMeret = mezoMeret - mezoMeret / 5;

                if (szin == Tabla.FEKETE) {
                    g2d.setColor(Color.BLACK);
                    g2d.fillOval(x, y, korongMeret, korongMeret);
                } else if (szin == Tabla.FEHER) {
                    g2d.setColor(Color.WHITE);
                    g2d.fillOval(x, y, korongMeret, korongMeret);
                }
            }
        }
    }
    
    // Visszaadja a mező méretét a Controllernek
    public int getMezoMeret() {
        return Math.min(getWidth(), getHeight()) / Tabla.MERET;
    }

    // Frissítés a Model változásakor (Observer helyett PropertyChangeListener)
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        // A Model (JatekMotor) változott! Kérjük a View frissítését.
        repaint(); 
    }
}