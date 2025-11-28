package controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import model.JatekMotor;
import model.Tabla;
import view.TablaPanel;

// ReversiController osztály az egér kattintások kezelésére 
public class ReversiController extends MouseAdapter {
    private JatekMotor motor;
    private TablaPanel tablaPanel;

    public ReversiController(JatekMotor motor, TablaPanel tablaPanel) {
        this.motor = motor;
        this.tablaPanel = tablaPanel;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        // A táblapanel méretei alapján kiszámítjuk a kattintott mezőt
        int mezoMeret = tablaPanel.getMezoMeret();
        
        int oszl = e.getX() / mezoMeret;
        int sor = e.getY() / mezoMeret;
        
        // Ellenőrzés, hogy a kattintás a táblán belül történt-e
        if (sor >= 0 && sor < Tabla.MERET && oszl >= 0 && oszl < Tabla.MERET) {
            // Átadja a lépést a játékmotornak, amely kezeli a logikát és a View értesítését
            motor.lep(sor, oszl);
        }
    }
}